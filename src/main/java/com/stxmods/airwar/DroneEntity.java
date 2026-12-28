package com.stxmods.airwar;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.Mth;
import java.util.Comparator;
import java.util.UUID;
import java.util.function.Consumer;

public class DroneEntity extends Entity {
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> ROLL = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> PILOTED = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Integer> AMMO = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> FUEL = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.FLOAT);
    private BlockPos home;
    private Autopilot auto;
    /** Keeps flying like this after the pilot let go in a dive. */
    private Vec3 coast;
    private boolean failsafeHome = true;
    private long lastShot;

    /** Set by the client: physics of the drone flown by the local player. */
    public static Consumer<DroneEntity> localPhysics = d -> {};
    public static Consumer<DroneEntity> soundStarter = d -> {};
    public boolean localPilot;
    public float roll, rollO;

    /** Keeps the chunks around a drone on autopilot loaded; expires by itself. */
    private static final TicketType<ChunkPos> TICKET = TicketType.create("airwar_drone", Comparator.comparingLong(ChunkPos::toLong), 60);

    /** Sitting on a launcher: stays there until started. */
    public boolean mounted;
    private UUID owner;
    private int autoAge;
    private UUID pilot;
    private long lastInput, pilotSince;
    private boolean soundStarted, launchPending;
    private int lerpSteps;
    private double lx, ly, lz, lyaw, lpitch;

    public DroneEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(TYPE, 0);
        entityData.define(ROLL, 0f);
        entityData.define(PILOTED, false);
        entityData.define(AMMO, 0);
        entityData.define(FUEL, 1f);
    }

    public DroneType droneType() { return DroneType.byIndex(entityData.get(TYPE)); }
    public void setDroneType(DroneType t) {
        entityData.set(TYPE, t.ordinal());
        entityData.set(AMMO, t.maxAmmo());
    }
    public int ammo() { return entityData.get(AMMO); }
    public void setAmmo(int n) { entityData.set(AMMO, Mth.clamp(n, 0, droneType().maxAmmo())); }
    public float fuel() { return entityData.get(FUEL); }
    public void setFuel(float f) { entityData.set(FUEL, Mth.clamp(f, 0f, 1f)); }
    public BlockPos home() { return home; }
    public boolean isPiloted() { return entityData.get(PILOTED); }

    @Override
    protected float getEyeHeight(Pose pose, EntityDimensions dims) { return 0.2f; }

    @Override
    public boolean isPickable() { return isAlive(); }

    @Override
    public void tick() {
        super.tick();
        rollO = roll;
        if (level().isClientSide) {
            clientTick();
        } else {
            serverTick();
        }
    }

    private void clientTick() {
        if (!soundStarted) {
            soundStarted = true;
            soundStarter.accept(this);
        }
        if (localPilot) {
            lerpSteps = 0;
            localPhysics.accept(this);
            return;
        }
        roll = entityData.get(ROLL);
        if (lerpSteps > 0) {
            double k = 1.0 / lerpSteps--;
            setPos(getX() + (lx - getX()) * k, getY() + (ly - getY()) * k, getZ() + (lz - getZ()) * k);
            setYRot(getYRot() + (float) (net.minecraft.util.Mth.wrapDegrees(lyaw - getYRot()) * k));
            setXRot(getXRot() + (float) (net.minecraft.util.Mth.wrapDegrees(lpitch - getXRot()) * k));
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        if (localPilot) return;
        lx = x; ly = y; lz = z; lyaw = yaw; lpitch = pitch;
        lerpSteps = Math.max(1, steps);
    }

    @Override
    public void lerpMotion(double x, double y, double z) {
        if (!localPilot) super.lerpMotion(x, y, z);
    }

    private ServerPlayer pilotPlayer() {
        return pilot == null ? null : ((ServerLevel) level()).getServer().getPlayerList().getPlayer(pilot);
    }

    public boolean isPilot(ServerPlayer p) { return p.getUUID().equals(pilot); }

    public boolean isAuto() { return auto != null || coast != null; }
    public boolean isManual() { return pilot != null; }

    /** Really standing on something. The onGround flag goes stale while a client moves the drone. */
    public boolean grounded() {
        return mounted || !level().noCollision(this, getBoundingBox().expandTowards(0, -0.08, 0));
    }

    public double heightAboveGround(double max) {
        var hit = level().clip(new net.minecraft.world.level.ClipContext(position(), position().add(0, -max, 0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? max : getY() - hit.getLocation().y;
    }

    void setAutoRoll(float roll) { entityData.set(ROLL, roll); }

    private void engage(ServerPlayer p, Autopilot next) {
        auto = next;
        coast = null;
        mounted = false;
        owner = p.getUUID();
        autoAge = 0;
        entityData.set(PILOTED, true);
    }

    private Autopilot idle() {
        return new Autopilot(this, Mission.defaults(java.util.List.of()), home == null ? blockPosition() : home);
    }

    public void startMission(ServerPlayer p, Mission mission) {
        if (mission.points().isEmpty() || !hasFuel(p)) return;
        stopPilot();
        boolean fromGround = grounded();
        if (home == null || fromGround && auto == null) home = blockPosition();
        failsafeHome = mission.homeOnLost();
        if (fromGround && getDeltaMovement().lengthSqr() < 0.04) {
            boolean quad = droneType().quad;
            level().playSound(null, blockPosition(), (quad ? AirWar.SND_ROTOR : droneType().engine == DroneType.Engine.JET ? AirWar.SND_RATO : AirWar.SND_CATAPULT).get(), SoundSource.NEUTRAL, 4f, 1f);
            if (!quad) {
                BlockPos first = mission.points().get(0);
                if (!mounted) setYRot((float) Math.toDegrees(Math.atan2(-(first.getX() - getX()), first.getZ() - getZ())));
                Net.toNear((ServerLevel) level(), getX(), getY(), getZ(), new Net.Launch(getId(), getX(), getY(), getZ(), getYRot()));
                setXRot(-18);
                setPos(getX(), getY() + 1.2, getZ());
            }
        }
        engage(p, new Autopilot(this, mission, home));
    }

    public void returnHome(ServerPlayer p) {
        if (grounded() || home == null) return;
        stopPilot();
        Autopilot a = idle();
        a.goHome();
        engage(p, a);
    }

    public void startLanding(ServerPlayer p) {
        stopPilot();
        if (grounded()) return;
        Autopilot a = idle();
        a.landHere();
        engage(p, a);
    }

    public void cancelAuto(ServerPlayer p) {
        if (isAuto()) engage(p, idle());
    }

    /** The pilot left on purpose. A dive goes on as it was, otherwise the drone holds position. */
    public void release(ServerPlayer p) {
        Vec3 v = getDeltaMovement();
        boolean flying = !grounded();
        boolean diving = flying && v.y < -0.2 && -v.y > v.horizontalDistance() * 0.35;
        stopPilot();
        if (diving) {
            coast = v;
            owner = p.getUUID();
            autoAge = 0;
            entityData.set(PILOTED, true);
        } else if (flying) {
            engage(p, idle());
            autoAge = 40;
        }
    }

    private void report(boolean active) {
        ServerPlayer p = owner == null ? null : ((ServerLevel) level()).getServer().getPlayerList().getPlayer(owner);
        if (p != null) Net.toPlayer(p, new Net.Status(active, getX(), getZ()));
    }

    private void keepLoaded(ServerLevel server, Vec3 v) {
        for (Vec3 at : new Vec3[]{position(), position().add(v.scale(40))}) {
            ChunkPos chunk = new ChunkPos(BlockPos.containing(at));
            server.getChunkSource().addRegionTicket(TICKET, chunk, 2, chunk);
        }
    }

    void touchDown(ServerLevel server) {
        setDeltaMovement(Vec3.ZERO);
        setXRot(0);
        entityData.set(ROLL, 0f);
        setOnGround(true);
        report(false);
        auto = null;
        coast = null;
        entityData.set(PILOTED, false);
        server.playSound(null, blockPosition(), (droneType().quad ? AirWar.SND_LAND_ROTOR : AirWar.SND_LAND_RUNWAY).get(), SoundSource.NEUTRAL, 1f, 1f);
    }

    private boolean hasFuel(ServerPlayer p) {
        if (fuel() > 0) return true;
        p.displayClientMessage(Component.translatable("msg.airwar.no_fuel"), true);
        return false;
    }

    /** A full tank lasts 12 minutes on a quad and 25 on a plane at full speed. */
    private void burn(float throttle) {
        float seconds = droneType().quad ? 720f : 1500f;
        float before = fuel();
        setFuel(before - (0.5f + 0.5f * throttle * throttle) / (seconds * 20f));
        ServerPlayer p = pilot != null ? pilotPlayer() : null;
        if (p != null && before > 0.15f && fuel() <= 0.15f) p.displayClientMessage(Component.translatable("msg.airwar.low_fuel"), true);
        if (fuel() <= 0) {
            level().playSound(null, blockPosition(), AirWar.SND_ENGINE_FAIL.get(), SoundSource.NEUTRAL, 3f, 1f);
            stopPilot();
            auto = null;
            coast = null;
            report(false);
        }
    }

    /** Left click while piloting. */
    public void fire(ServerPlayer p, Vec3 aim) {
        if (!(level() instanceof ServerLevel server)) return;
        if (droneType().dropper()) drop(server, getDeltaMovement(), p.getUUID());
        else if (droneType().shooter() && aim.lengthSqr() > 0.5 && Double.isFinite(aim.lengthSqr())) shoot(server, p, aim.normalize());
    }

    void drop(ServerLevel server, Vec3 v) { drop(server, v, owner); }

    private void drop(ServerLevel server, Vec3 v, UUID by) {
        if (ammo() <= 0 || level().getGameTime() - lastShot < 20) return;
        lastShot = level().getGameTime();
        entityData.set(AMMO, ammo() - 1);
        GrenadeEntity g = new GrenadeEntity(AirWar.GRENADE.get(), server);
        g.setPos(getX(), getY() - 0.3, getZ());
        g.setDeltaMovement(v.x, -0.1, v.z);
        ServerPlayer p = by == null ? null : server.getServer().getPlayerList().getPlayer(by);
        if (p != null) g.setOwner(p);
        server.addFreshEntity(g);
        if (p != null) p.displayClientMessage(Component.translatable("msg.airwar.dropped", ammo()), true);
    }

    private void shoot(ServerLevel server, ServerPlayer p, Vec3 dir) {
        if (ammo() <= 0 || level().getGameTime() - lastShot < 3) return;
        lastShot = level().getGameTime();
        entityData.set(AMMO, ammo() - 1);
        Vec3 from = position().add(0, 0.15, 0), to = from.add(dir.scale(64));
        var block = server.clip(new net.minecraft.world.level.ClipContext(from, to,
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        if (block.getType() != net.minecraft.world.phys.HitResult.Type.MISS) to = block.getLocation();
        net.minecraft.world.entity.Entity best = null;
        double bestDist = from.distanceToSqr(to);
        for (net.minecraft.world.entity.Entity e : server.getEntities(this, new AABB(from, to).inflate(1),
                e -> e.isAlive() && !e.isSpectator() && (e instanceof LivingEntity || e instanceof DroneEntity)
                        && !e.getUUID().equals(p.getUUID()) && !(e instanceof OperatorEntity o && p.getUUID().equals(o.owner())))) {
            var at = e.getBoundingBox().inflate(0.3).clip(from, to);
            if (at.isPresent() && from.distanceToSqr(at.get()) < bestDist) {
                bestDist = from.distanceToSqr(at.get());
                best = e;
            }
        }
        double length = Math.sqrt(bestDist);
        for (double s = 1; s < length; s += 2) {
            Vec3 at = from.add(dir.scale(s));
            server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
        if (best != null) {
            best.invulnerableTime = 0;
            best.hurt(damageSources().generic(), 4f);
        }
        server.playSound(null, blockPosition(), AirWar.SND_SHOT.get(), SoundSource.PLAYERS, 2f, 1f);
    }

    public void startPilot(ServerPlayer p) {
        if (pilot != null && !isPilot(p)) {
            p.displayClientMessage(Component.translatable("msg.airwar.busy"), true);
            return;
        }
        if (com.stxmods.airwar.block.JammerBlock.interferenceAt(level(), position()) > 0.75f) {
            p.displayClientMessage(Component.translatable("hud.airwar.jammed"), true);
            return;
        }
        if (!hasFuel(p)) return;
        if (grounded()) home = blockPosition();
        auto = null;
        coast = null;
        coast = null;
        pilot = p.getUUID();
        mounted = false;
        Body.enter(p);
        pilotSince = lastInput = level().getGameTime();
        entityData.set(PILOTED, true);
        launchPending = getDeltaMovement().horizontalDistanceSqr() < 0.04;
        Net.toPlayer(p, new Net.Pilot(getId(), true));
    }

    public void stopPilot() {
        ServerPlayer p = pilotPlayer();
        if (p != null) {
            Net.toPlayer(p, new Net.Pilot(getId(), false));
            Orders.remember(p, this);
            Body.exit(p);
        }
        pilot = null;
        coast = null;
        entityData.set(PILOTED, false);
    }

    private void serverTick() {
        float jam = com.stxmods.airwar.block.JammerBlock.interferenceAt(level(), position());
        ServerLevel server = (ServerLevel) level();
        if (pilot != null && jam > 0.75f) {
            ServerPlayer p = pilotPlayer();
            if (p != null) p.displayClientMessage(Component.translatable("hud.airwar.jammed"), true);
            stopPilot();
            if (p != null && failsafeHome && jam < 0.85f) returnHome(p);
            return;
        }
        if (pilot != null) {
            ServerPlayer p = pilotPlayer();
            if (p != null && p.isAlive() && !Body.away(p)) {
                release(p);
                return;
            }
            boolean holds = p != null && (p.getMainHandItem().is(AirWar.REMOTE.get()) || p.getOffhandItem().is(AirWar.REMOTE.get()));
            if (p == null || !p.isAlive() || p.level() != level() || !holds || level().getGameTime() - lastInput > 200) {
                stopPilot();
            } else {
                Body.follow(p, this);
                if (!grounded()) burn(1f);
            }
            return;
        }
        if (auto != null) {
            autoAge++;
            if (jam > 0.85f) {
                auto = null;
                entityData.set(PILOTED, false);
                report(false);
                return;
            }
            if (jam > 0.5f && auto.mission.homeOnLost()) auto.goHome();
            auto.tick(server);
            if (isRemoved()) return;
            if (auto != null) burn(auto.mission.speed() / 100f);
            keepLoaded(server, getDeltaMovement());
            if (autoAge % 10 == 0 && auto != null) report(true);
            return;
        }
        if (coast != null) {
            autoAge++;
            Vec3 from = position();
            setDeltaMovement(coast);
            move(MoverType.SELF, coast);
            if (caughtByNet(from, position())) return;
            if (horizontalCollision || verticalCollision) {
                detonate();
                return;
            }
            burn(1f);
            keepLoaded(server, getDeltaMovement());
            if (autoAge % 10 == 0) report(true);
            return;
        }
        if (mounted) return;
        // nobody at the sticks: a plane glides down, a quad falls
        Vec3 v = getDeltaMovement();
        if (!grounded() || v.lengthSqr() > 1e-4) {
            boolean glide = !droneType().quad && v.horizontalDistanceSqr() > 0.09;
            v = new Vec3(v.x * 0.99, v.y - (glide ? 0.008 : 0.049), v.z * 0.99);
            setDeltaMovement(v);
            move(MoverType.SELF, v);
            if (horizontalCollision || verticalCollision) {
                if (v.length() > (droneType().oneWay() ? 0.15 : 0.3)) detonate();
                else setDeltaMovement(Vec3.ZERO);
            }
        }
    }

    /** State sent by the pilot's client. */
    public void applyPilotState(Net.State s) {
        lastInput = level().getGameTime();
        Vec3 from = position();
        Vec3 to = new Vec3(s.x(), s.y(), s.z());
        if (!Double.isFinite(to.lengthSqr()) || from.distanceToSqr(to) > 100) {
            stopPilot();
            return;
        }
        Vec3 v = new Vec3(s.vx(), s.vy(), s.vz());
        setPos(to.x, to.y, to.z);
        setYRot(s.yaw());
        setXRot(s.pitch());
        setDeltaMovement(v);
        entityData.set(ROLL, s.roll());
        setOnGround(grounded());
        if (caughtByNet(from, to)) return;
        if (launchPending && v.length() > 0.25) {
            launchPending = false;
            boolean quad = droneType().quad;
            level().playSound(null, blockPosition(), (quad ? AirWar.SND_ROTOR : droneType().engine == DroneType.Engine.JET ? AirWar.SND_RATO : AirWar.SND_CATAPULT).get(), SoundSource.NEUTRAL, 4f, 1f);
            if (!quad) Net.toNear((ServerLevel) level(), from.x, from.y, from.z, new Net.Launch(getId(), from.x, from.y, from.z, s.yaw()));
        }
        boolean hit = s.crashed();
        if (!hit && v.length() > 0.35 && level().getGameTime() - pilotSince > 20) {
            AABB path = getBoundingBox().expandTowards(from.subtract(to)).inflate(0.2);
            hit = !level().getEntitiesOfClass(LivingEntity.class, path, e -> e.isAlive() && !e.isSpectator()
                    && !e.getUUID().equals(pilot) && !(e instanceof OperatorEntity o && pilot.equals(o.owner()))).isEmpty();
        }
        if (hit) detonate();
    }

    boolean caughtByNet(Vec3 from, Vec3 to) {
        if (from.distanceToSqr(to) < 0.01) return false;
        int steps = Mth.ceil(from.distanceTo(to) / 0.25);
        for (int i = 0; i <= steps; i++) {
            Vec3 at = from.lerp(to, (double) i / steps);
            BlockPos pos = BlockPos.containing(at);
            if (level().getBlockState(pos).getBlock() instanceof com.stxmods.airwar.block.DroneNet) {
                setPos(at.x, at.y, at.z);
                level().destroyBlock(pos, false);
                detonate();
                return true;
            }
        }
        return false;
    }

    public void detonate() {
        if (isRemoved() || !(level() instanceof ServerLevel server)) return;
        DroneType t = droneType();
        Vec3 v = getDeltaMovement();
        Net.toNear(server, getX(), getY(), getZ(), new Net.Boom(getX(), getY(), getZ(), t.warhead, t.ordinal(),
                (float) v.x, (float) v.y, (float) v.z, !grounded()));
        ServerPlayer holder = pilot != null ? pilotPlayer() : owner == null ? null : server.getServer().getPlayerList().getPlayer(owner);
        stopPilot();
        if (holder != null) Orders.forget(holder, this);
        if (isAuto()) report(false);
        discard();
        if (t.warhead > 0) {
            server.explode(this, getX(), getY(), getZ(), t.warhead, Level.ExplosionInteraction.TNT);
            server.playSound(null, getX(), getY(), getZ(), AirWar.SND_BOOM.get(), SoundSource.BLOCKS, 8f, 1f);
        } else {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 20, 0.3, 0.3, 0.3, 0.02);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(AirWar.REMOTE.get()) || held.is(AirWar.DESIGNATOR.get())) {
            if (!level().isClientSide) {
                Orders.link(held, this);
                player.displayClientMessage(Component.translatable("msg.airwar.linked",
                        Component.translatable("item.airwar." + droneType().id)), true);
                level().playSound(null, blockPosition(), AirWar.SND_LINK.get(), SoundSource.PLAYERS, 1f, 1f);
            } else if (held.is(AirWar.REMOTE.get())) {
                com.stxmods.airwar.client.RemoteLinkState.onLinked(
                        Component.translatable("item.airwar." + droneType().id).getString());
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (held.is(AirWar.FUEL.get())) {
            if (!level().isClientSide && fuel() < 0.99f) {
                setFuel(1f);
                if (!player.isCreative()) held.shrink(1);
                level().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 1f, 0.8f);
                player.displayClientMessage(Component.translatable("msg.airwar.refueled"), true);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isShiftKeyDown() && held.isEmpty() && !isPiloted()) {
            if (!level().isClientSide) pickUp(player);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private void pickUp(Player player) {
        ItemStack stack = new ItemStack(AirWar.DRONES.get(droneType()).get());
        if (fuel() < 0.995f) stack.getOrCreateTag().putFloat("Fuel", fuel());
        if (ammo() < droneType().maxAmmo()) stack.getOrCreateTag().putInt("Ammo", ammo());
        if (!player.getInventory().add(stack)) player.drop(stack, false);
        if (player instanceof ServerPlayer sp) Orders.forget(sp, this);
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || level().isClientSide || isRemoved()) return false;
        if (source.getEntity() instanceof Player p && source.getDirectEntity() == p && !isPiloted()) {
            pickUp(p);
        } else if (amount >= 2f) {
            detonate();
        }
        return true;
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!level().isClientSide && pilot != null) stopPilot();
        super.remove(reason);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        mounted = tag.getBoolean("Mounted");
        for (DroneType t : DroneType.values()) {
            if (t.id.equals(tag.getString("Kind"))) setDroneType(t);
        }
        if (tag.contains("Fuel")) setFuel(tag.getFloat("Fuel"));
        if (tag.contains("Ammo")) entityData.set(AMMO, tag.getInt("Ammo"));
        if (tag.contains("Home")) home = BlockPos.of(tag.getLong("Home"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("Kind", droneType().id);
        tag.putBoolean("Mounted", mounted);
        tag.putInt("Ammo", ammo());
        tag.putFloat("Fuel", fuel());
        if (home != null) tag.putLong("Home", home.asLong());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
