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
    }

    public DroneType droneType() { return DroneType.byIndex(entityData.get(TYPE)); }
    public void setDroneType(DroneType t) { entityData.set(TYPE, t.ordinal()); }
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

    public void startAuto(ServerPlayer p, BlockPos target) {
        stopPilot();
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
        auto = blockPosition();
        hold = true;
        cruise = getY();
    }

    /** The pilot left on purpose: a drone in the air stays up. */
    public void release(ServerPlayer p) {
        boolean flying = !onGround() && level().noCollision(this, getBoundingBox().move(0, -1, 0));
        stopPilot();
        if (flying) {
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
        double speed = (t.quad ? 16 : t.maxSpeed * 0.8) / 20.0;
        int tx = auto.getX(), tz = auto.getZ();
        double ty = auto.getY();
        if (ty == Orders.GROUND) {
            if (server.hasChunk(tx >> 4, tz >> 4)) {
                auto = new BlockPos(tx, server.getHeight(Heightmap.Types.WORLD_SURFACE, tx, tz) - 1, tz);
            }
            ty = 64;
        }
        double dx = tx + 0.5 - getX(), dz = tz + 0.5 - getZ(), flat = Math.sqrt(dx * dx + dz * dz);
        boolean strike = !hold && t.warhead > 0 && auto.getY() != Orders.GROUND;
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
        move(MoverType.SELF, v);
        if (autoAge > 20 && (horizontalCollision || verticalCollision)) {
            detonate();
            return;
        }
        for (Vec3 at : new Vec3[]{position(), position().add(v.scale(40))}) {
            ChunkPos chunk = new ChunkPos(BlockPos.containing(at));
            server.getChunkSource().addRegionTicket(TICKET, chunk, 2, chunk);
        }
        if (autoAge % 10 == 0) report(true);
    }

    public void startPilot(ServerPlayer p) {
        if (pilot != null && !isPilot(p)) {
            p.displayClientMessage(Component.translatable("msg.airwar.busy"), true);
            return;
        }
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
        if (pilot != null) {
            ServerPlayer p = pilotPlayer();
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
                if (v.length() > 0.4) detonate();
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

    public void detonate() {
        if (isRemoved() || !(level() instanceof ServerLevel server)) return;
        DroneType t = droneType();
        Vec3 v = getDeltaMovement();
        Net.toNear(server, getX(), getY(), getZ(), new Net.Boom(getX(), getY(), getZ(), t.warhead, t.ordinal(),
                (float) v.x, (float) v.y, (float) v.z, !onGround()));
        stopPilot();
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
                held.getOrCreateTag().putUUID(RemoteItem.KEY, getUUID());
                held.getOrCreateTag().putLong("Last", blockPosition().asLong());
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
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putString("Kind", droneType().id);
        tag.putBoolean("Mounted", mounted);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
