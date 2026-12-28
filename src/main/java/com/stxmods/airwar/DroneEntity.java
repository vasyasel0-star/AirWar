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
    private final java.util.List<BlockPos> route = new java.util.ArrayList<>();
    private BlockPos home;
    private boolean landing, returning, comeBack;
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
    /** Autopilot only holds here (circle or hover), never dives. */
    private boolean hold;
    private BlockPos auto;
    private UUID owner;
    private int autoAge;
    private double cruise;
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
    }

    public DroneType droneType() { return DroneType.byIndex(entityData.get(TYPE)); }
    public void setDroneType(DroneType t) {
        entityData.set(TYPE, t.ordinal());
        entityData.set(AMMO, t.maxAmmo());
    }
    public int ammo() { return entityData.get(AMMO); }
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

    public boolean isAuto() { return auto != null; }
    public boolean isManual() { return pilot != null; }

    private void clearPlan() {
        route.clear();
        landing = returning = comeBack = false;
    }

    /** Fly through the points; droppers drop at each one, then everything reusable comes home and lands. */
    public void startRoute(ServerPlayer p, java.util.List<BlockPos> points) {
        if (points.isEmpty()) return;
        if (home == null || auto == null && onGround()) home = blockPosition();
        startAuto(p, points.get(0));
        DroneType t = droneType();
        route.addAll(points.subList(1, points.size()));
        comeBack = !t.oneWay() && (t.dropper() || t.shooter() || points.size() > 1);
    }

    public void startLanding(ServerPlayer p) {
        stopPilot();
        if (onGround()) return;
        clearPlan();
        owner = p.getUUID();
        auto = blockPosition();
        landing = true;
        hold = mounted = false;
        autoAge = 0;
        entityData.set(PILOTED, true);
    }

    public void startAuto(ServerPlayer p, BlockPos target) {
        stopPilot();
        clearPlan();
        hold = false;
        mounted = false;
        auto = target;
        owner = p.getUUID();
        autoAge = 0;
        cruise = Math.min(level().getMaxBuildHeight() - 8, Math.max(getY(), target.getY()) + 40);
        entityData.set(PILOTED, true);
        if (getDeltaMovement().lengthSqr() < 0.04) {
            boolean quad = droneType().quad;
            level().playSound(null, blockPosition(), (quad ? AirWar.SND_ROTOR : AirWar.SND_CATAPULT).get(), SoundSource.NEUTRAL, 2f, 1f);
            if (!quad) {
                setYRot((float) Math.toDegrees(Math.atan2(-(target.getX() - getX()), target.getZ() - getZ())));
                Net.toNear((ServerLevel) level(), getX(), getY(), getZ(), new Net.Launch(getId(), getX(), getY(), getZ(), getYRot()));
                setXRot(-18);
                setPos(getX(), getY() + 1.2, getZ());
            }
        } else {
            autoAge = 40;
        }
    }

    /** Stop flying to the target and circle (or hover) here. */
    public void cancelAuto() {
        if (auto == null) return;
        clearPlan();
        auto = blockPosition();
        hold = true;
        cruise = getY();
    }

    /** The pilot left on purpose: a drone in the air stays up. */
    public void release(ServerPlayer p) {
        boolean flying = !onGround() && level().noCollision(this, getBoundingBox().move(0, -1, 0));
        stopPilot();
        if (flying) {
            clearPlan();
            owner = p.getUUID();
            auto = blockPosition();
            hold = true;
            cruise = getY();
            autoAge = 40;
            entityData.set(PILOTED, true);
        }
    }

    private void report(boolean active) {
        ServerPlayer p = owner == null ? null : ((ServerLevel) level()).getServer().getPlayerList().getPlayer(owner);
        if (p != null) Net.toPlayer(p, new Net.Status(active, getX(), getZ()));
    }

    private void autopilot(ServerLevel server) {
        DroneType t = droneType();
        autoAge++;
        if (landing) {
            land(server);
            return;
        }
        double speed = t.maxSpeed * (t.quad ? 0.75 : 0.8) / 20.0;
        int tx = auto.getX(), tz = auto.getZ();
        double ty = auto.getY();
        if (ty == Orders.GROUND) {
            if (server.hasChunk(tx >> 4, tz >> 4)) {
                auto = new BlockPos(tx, server.getHeight(Heightmap.Types.WORLD_SURFACE, tx, tz) - 1, tz);
            }
            ty = 64;
        }
        double dx = tx + 0.5 - getX(), dz = tz + 0.5 - getZ(), flat = Math.sqrt(dx * dx + dz * dz);
        boolean strike = !hold && t.oneWay() && route.isEmpty() && auto.getY() != Orders.GROUND;
        if (!hold && !strike) {
            double reach = t.quad ? 3 : Math.max(16, speed * 20 / Math.toRadians(t.turnRate));
            // a returning plane has to start its glide early
            if (returning && !t.quad) reach = Math.max(reach, (getY() - ty) * 2.3);
            if (flat < reach) {
                if (returning) {
                    landing = true;
                    return;
                }
                if (t.dropper()) drop(server, Vec3.ZERO, owner);
                if (!route.isEmpty()) {
                    auto = route.remove(0);
                } else if (comeBack && home != null) {
                    returning = true;
                    auto = home;
                } else if (!t.oneWay()) {
                    hold = true;
                    cruise = getY();
                }
                return;
            }
        }
        Vec3 v;
        if (strike && flat <= Math.max(10, getY() - ty)) {
            v = new Vec3(dx, ty + 0.5 - getY(), dz).normalize().scale(speed * 1.2);
        } else if (t.quad && flat < 2) {
            v = Vec3.ZERO;
        } else {
            double want = Math.toDegrees(Math.atan2(-dx, dz));
            if (!t.quad && flat < 40) want -= 90; // circle over the point
            float turn = (t.quad ? 180f : t.turnRate) / 20f;
            float yaw = getYRot() + Mth.clamp((float) Mth.wrapDegrees(want - getYRot()), -turn, turn);
            // climb over hills ahead
            double height = cruise;
            int ax = Mth.floor(getX() - Mth.sin(yaw * Mth.DEG_TO_RAD) * 24), az = Mth.floor(getZ() + Mth.cos(yaw * Mth.DEG_TO_RAD) * 24);
            if (server.hasChunk(ax >> 4, az >> 4)) {
                height = Math.max(height, server.getHeight(Heightmap.Types.WORLD_SURFACE, ax, az) + 12);
            }
            float pitch = Mth.clamp((float) (getY() - height) * 2f, -35, 30);
            double cos = Math.cos(pitch * Mth.DEG_TO_RAD);
            v = new Vec3(-Math.sin(yaw * Mth.DEG_TO_RAD) * cos, -Math.sin(pitch * Mth.DEG_TO_RAD), Math.cos(yaw * Mth.DEG_TO_RAD) * cos).scale(speed);
            if (t.quad && getY() < height - 30) v = new Vec3(0, speed * 0.6, 0); // take off straight up
        }
        if (v.lengthSqr() > 1e-6) {
            float yaw = v.horizontalDistanceSqr() > 1e-6 ? (float) Math.toDegrees(Math.atan2(-v.x, v.z)) : getYRot();
            entityData.set(ROLL, t.quad ? 0f : Mth.clamp(Mth.wrapDegrees(yaw - getYRot()) * 10f, -35, 35));
            setYRot(yaw);
            setXRot((float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
        }
        setDeltaMovement(v);
        Vec3 start = position();
        move(MoverType.SELF, v);
        if (caughtByNet(start, position())) return;
        if (autoAge > 20 && (horizontalCollision || verticalCollision)) {
            detonate();
            return;
        }
        keepLoaded(server, v);
        if (autoAge % 10 == 0) report(true);
    }

    private void keepLoaded(ServerLevel server, Vec3 v) {
        for (Vec3 at : new Vec3[]{position(), position().add(v.scale(40))}) {
            ChunkPos chunk = new ChunkPos(BlockPos.containing(at));
            server.getChunkSource().addRegionTicket(TICKET, chunk, 2, chunk);
        }
    }

    private void land(ServerLevel server) {
        var hit = server.clip(new net.minecraft.world.level.ClipContext(position(), position().add(0, -96, 0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.ANY, this));
        double h = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? 96 : getY() - hit.getLocation().y;
        if (onGround() || h < 0.15) {
            setPos(getX(), getY() - Math.max(0, h), getZ());
            touchDown(server);
            return;
        }
        double dx = auto.getX() + 0.5 - getX(), dz = auto.getZ() + 0.5 - getZ();
        Vec3 v;
        if (droneType().quad) {
            double down = Math.min(h, Mth.clamp(h * 0.08, 0.08, 0.5));
            v = new Vec3(Mth.clamp(dx * 0.1, -0.3, 0.3), -down, Mth.clamp(dz * 0.1, -0.3, 0.3));
        } else {
            if (returning && dx * dx + dz * dz > 64) setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)));
            double fwd = Mth.clamp(h * 0.06 + 0.15, 0.15, 0.8);
            v = new Vec3(-Math.sin(getYRot() * Mth.DEG_TO_RAD) * fwd, -Math.min(h, Mth.clamp(h * 0.06, 0.08, 0.35)),
                    Math.cos(getYRot() * Mth.DEG_TO_RAD) * fwd);
            setXRot(h < 3 ? -5 : 8);
        }
        entityData.set(ROLL, 0f);
        setDeltaMovement(v);
        move(MoverType.SELF, v);
        if (horizontalCollision && v.horizontalDistance() > 0.5) {
            detonate();
            return;
        }
        keepLoaded(server, v);
        if (autoAge % 10 == 0) report(true);
    }

    private void touchDown(ServerLevel server) {
        setDeltaMovement(Vec3.ZERO);
        setXRot(0);
        entityData.set(ROLL, 0f);
        setOnGround(true);
        report(false);
        auto = null;
        clearPlan();
        entityData.set(PILOTED, false);
        server.playSound(null, blockPosition(), AirWar.SND_TOUCHDOWN.get(), SoundSource.NEUTRAL, 1f, 1f);
    }

    /** Left click while piloting. */
    public void fire(ServerPlayer p, Vec3 aim) {
        if (!(level() instanceof ServerLevel server)) return;
        if (droneType().dropper()) drop(server, getDeltaMovement(), p.getUUID());
        else if (droneType().shooter() && aim.lengthSqr() > 0.5 && Double.isFinite(aim.lengthSqr())) shoot(server, p, aim.normalize());
    }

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
        clearPlan();
        if (onGround()) home = blockPosition();
        auto = null;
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
        entityData.set(PILOTED, false);
    }

    private void serverTick() {
        float jam = com.stxmods.airwar.block.JammerBlock.interferenceAt(level(), position());
        if (pilot != null && jam > 0.75f) {
            ServerPlayer p = pilotPlayer();
            if (p != null) p.displayClientMessage(Component.translatable("hud.airwar.jammed"), true);
            stopPilot();
            return;
        }
        if (auto != null && jam > 0.5f) {
            report(false);
            auto = null;
            clearPlan();
            entityData.set(PILOTED, false);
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
            }
            return;
        }
        if (auto != null) {
            autopilot((ServerLevel) level());
            return;
        }
        if (mounted) return;
        // nobody at the sticks: a plane glides down, a quad falls
        Vec3 v = getDeltaMovement();
        if (!onGround() || v.lengthSqr() > 1e-4) {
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
        if (caughtByNet(from, to)) return;
        if (launchPending && v.length() > 0.25) {
            launchPending = false;
            boolean quad = droneType().quad;
            level().playSound(null, blockPosition(), (quad ? AirWar.SND_ROTOR : AirWar.SND_CATAPULT).get(), SoundSource.NEUTRAL, 2f, 1f);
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

    private boolean caughtByNet(Vec3 from, Vec3 to) {
        if (from.distanceToSqr(to) < 0.01) return false;
        int steps = Mth.ceil(from.distanceTo(to) / 0.25);
        for (int i = 0; i <= steps; i++) {
            Vec3 at = from.lerp(to, (double) i / steps);
            BlockPos pos = BlockPos.containing(at);
            if (level().getBlockState(pos).getBlock() instanceof com.stxmods.airwar.block.DroneNetBlock) {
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
                (float) v.x, (float) v.y, (float) v.z, !onGround()));
        ServerPlayer holder = pilot != null ? pilotPlayer() : owner == null ? null : server.getServer().getPlayerList().getPlayer(owner);
        stopPilot();
        if (holder != null) Orders.forget(holder, this);
        if (auto != null) report(false);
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
        if (player.isShiftKeyDown() && held.isEmpty() && !isPiloted()) {
            if (!level().isClientSide) pickUp(player);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private void pickUp(Player player) {
        ItemStack stack = new ItemStack(AirWar.DRONES.get(droneType()).get());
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
    protected void readAdditionalSaveData(CompoundTag tag) {
        mounted = tag.getBoolean("Mounted");
        for (DroneType t : DroneType.values()) {
            if (t.id.equals(tag.getString("Kind"))) setDroneType(t);
        }
        if (tag.contains("Ammo")) entityData.set(AMMO, tag.getInt("Ammo"));
        if (tag.contains("Home")) home = BlockPos.of(tag.getLong("Home"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("Kind", droneType().id);
        tag.putBoolean("Mounted", mounted);
        tag.putInt("Ammo", ammo());
        if (home != null) tag.putLong("Home", home.asLong());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
