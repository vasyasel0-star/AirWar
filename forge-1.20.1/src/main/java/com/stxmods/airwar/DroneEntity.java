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
    private int lastBulletId;
    private long lastBulletTick;

    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> BROKEN =
            net.minecraft.network.syncher.SynchedEntityData.defineId(DroneEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.INT);
    public static final int RIGHT_WING = 1, LEFT_WING = 2, TAIL = 3;
    private static final int PLANE_HITS = 9, QUAD_HITS = 2;
    private int hits;
    /** Where the last bullet struck, to decide which part comes off. */
    private Vec3 struck;
    /** Client: when the part came off and how the drone was turned then. */
    public int brokeTick;
    public org.joml.Quaternionf brokePose;

    public int broken() { return entityData.get(BROKEN); }

    private static final net.minecraft.network.syncher.EntityDataAccessor<Float> THROTTLE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(DroneEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Float> JAM =
            net.minecraft.network.syncher.SynchedEntityData.defineId(DroneEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.FLOAT);
    /** Jamming at the drone, measured by the server. */
    public float jam() { return entityData.get(JAM); }
    /** Exact fuel on the server; the synced value moves in steps so it is not sent every tick. */
    private float tank = 1f;
    /** A plane left alone keeps flying the way the pilot set it. */
    private boolean cruising;
    private float cruiseSpeed;
    /** Rotation per tick in the plane's own frame, so that loops and turns both carry on. */
    private final org.joml.Quaternionf cruiseStep = new org.joml.Quaternionf();

    private static org.joml.Quaternionf attitude(float yaw, float pitch, float roll) {
        return new org.joml.Quaternionf().rotationYXZ(-yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD, roll * Mth.DEG_TO_RAD);
    }
    public float throttle() { return entityData.get(THROTTLE); }
    void setThrottle(float v) { entityData.set(THROTTLE, Mth.clamp(v, 0f, 1f)); }
    public boolean ownedBy(java.util.UUID id) { return id.equals(owner); }
    /** A free drone or one's own; an empty remote must not grab a stranger's. */
    boolean mayLink(java.util.UUID id) { return owner == null || id.equals(owner); }
    void claim(java.util.UUID id) { owner = id; }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        if (entityData != null) {
            DroneType t = droneType();
            if (t.quad && t != DroneType.BABA_YAGA && t != DroneType.CARGO && t != DroneType.QUEEN_HORNET) {
                return net.minecraft.world.entity.EntityDimensions.fixed(0.45f, 0.28f);
            }
        }
        return super.getDimensions(pose);
    }

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (TYPE.equals(key)) {
            refreshDimensions();
            if (hitPart != null) {
                hitPart.refreshDimensions();
                placeHitPart();
            }
        }
        if (BROKEN.equals(key)) brokeTick = tickCount;
    }

    @Override
    public float maxUpStep() { return droneType().wheeled() ? 1.1f : super.maxUpStep(); }

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> CHUTE =
            net.minecraft.network.syncher.SynchedEntityData.defineId(DroneEntity.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
    /** Client: the local player is looking through this drone. */
    public boolean localView;
    public boolean chute() { return entityData.get(CHUTE); }
    void setChute(boolean v) { entityData.set(CHUTE, v); }
    public boolean auto() { return auto != null; }

    /** Set by the client: physics of the drone flown by the local player. */
    public static Consumer<DroneEntity> localPhysics = d -> {};
    public boolean localPilot;
    public float roll, rollO;

    /** Keeps the chunks around a drone on autopilot loaded; expires by itself. */
    private static final TicketType<ChunkPos> TICKET = TicketType.create("airwar_drone", Comparator.comparingLong(ChunkPos::toLong), 60);

    /** Sitting on a launcher: stays there until started. */
    public boolean mounted;
    private UUID owner;
    private int autoAge;
    /** Cargo drone's hold. */
    private final java.util.List<ItemStack> hold = new java.util.ArrayList<>();
    private UUID pilot;
    private long lastInput, pilotSince;
    private boolean launchPending;
    private int lerpSteps;
    private double lx, ly, lz, lyaw, lpitch;

    private DroneHitPart hitPart;

    /** Drones in loaded chunks: radars and detectors look here instead of searching huge areas. */
    private static final java.util.Set<DroneEntity> LOADED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!level().isClientSide) LOADED.add(this);
    }

    @Override
    public void onRemovedFromWorld() {
        LOADED.remove(this);
        super.onRemovedFromWorld();
    }

    public static java.util.List<DroneEntity> near(Level level, AABB box, java.util.function.Predicate<DroneEntity> test) {
        java.util.List<DroneEntity> out = new java.util.ArrayList<>();
        for (DroneEntity d : LOADED) {
            if (d.level() == level && !d.isRemoved() && box.intersects(d.getBoundingBox()) && test.test(d)) out.add(d);
        }
        return out;
    }

    public DroneEntity(EntityType<?> type, Level level) {
        super(type, level);
        hitPart = new DroneHitPart(this);
    }

    @Override
    public boolean isMultipartEntity() { return true; }

    @Override
    public net.minecraftforge.entity.PartEntity<?>[] getParts() { return new net.minecraftforge.entity.PartEntity<?>[]{hitPart}; }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (hitPart != null) hitPart.setId(id + 1);
    }

    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
        placeHitPart();
    }

    private void placeHitPart() {
        if (hitPart == null) return; // still being constructed
        DroneType t = droneType();
        hitPart.setPos(getX(), getY() + t.hitOffset(), getZ());
        hitPart.setOldPosAndRot();
        // a shooter sees a fast drone slightly in the past: the box reaches back to where it just was
        Vec3 past = level().isClientSide ? null : trail[(int) Math.floorMod(level().getGameTime() - 2, (long) trail.length)];
        if (past != null && past.distanceToSqr(position()) < 25) {
            AABB box = hitPart.getBoundingBox();
            hitPart.setBoundingBox(box.minmax(box.move(past.subtract(position()))));
        }
    }

    /** Far bigger than vanilla's size-based limit, which hides a small quad after some 30 blocks. */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) { return distance < 512.0 * 512.0; }

    @Override
    public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(Math.max(1.5, droneType().hitWidth())); }

    @Override
    protected void defineSynchedData() {
        entityData.define(TYPE, 0);
        entityData.define(ROLL, 0f);
        entityData.define(PILOTED, false);
        entityData.define(AMMO, 0);
        entityData.define(FUEL, 1f);
        entityData.define(CHUTE, false);
        entityData.define(THROTTLE, 0f);
        entityData.define(BROKEN, 0);
        entityData.define(JAM, 0f);
    }

    public DroneType droneType() { return DroneType.byIndex(entityData.get(TYPE)); }
    public void setDroneType(DroneType t) {
        entityData.set(TYPE, t.ordinal());
        refreshDimensions();
        if (hitPart != null) {
            hitPart.refreshDimensions();
            placeHitPart();
        }
        entityData.set(AMMO, t.cargo() ? 0 : t.maxAmmo());
    }
    public int ammo() { return entityData.get(AMMO); }
    public void setAmmo(int n) { entityData.set(AMMO, Mth.clamp(n, 0, droneType().maxAmmo())); }
    public float fuel() { return level().isClientSide ? entityData.get(FUEL) : tank; }
    public void setFuel(float f) {
        tank = Mth.clamp(f, 0f, 1f);
        entityData.set(FUEL, (float) Math.ceil(tank * 200f) / 200f);
    }
    public BlockPos home() { return home; }
    public boolean isPiloted() { return entityData.get(PILOTED); }

    @Override
    protected float getEyeHeight(Pose pose, EntityDimensions dims) { return dims.height < 0.3f ? 0.14f : 0.18f; }

    @Override
    public boolean isPickable() { return isAlive(); }

    @Override
    public void tick() {
        super.tick();
        rollO = roll;
        if (level().isClientSide) {
            clientTick();
            placeHitPart();
        } else {
            serverTick();
            settle();
        }
    }

    /**
     * On the server the "previous position" is kept equal to the current one: TACZ and SuperbWarfare
     * shift a target's box back by several ticks of that difference, and their bullets then miss.
     */
    private void settle() {
        setOldPosAndRot();
        placeHitPart();
    }

    private void clientTick() {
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
        if (mounted) return true;
        // asked many times a tick (and every frame by the renderer): look at the blocks once per tick and place
        long now = level().getGameTime();
        if (now != groundAt || !position().equals(groundPos)) {
            groundAt = now;
            groundPos = position();
            groundIs = !level().noCollision(this, getBoundingBox().expandTowards(0, -0.08, 0));
        }
        return groundIs;
    }

    private long groundAt = Long.MIN_VALUE;
    private Vec3 groundPos;
    private boolean groundIs;

    public double heightAboveGround(double max) {
        var hit = level().clip(new net.minecraft.world.level.ClipContext(position(), position().add(0, -max, 0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? max : getY() - hit.getLocation().y;
    }

    void setAutoRoll(float roll) { entityData.set(ROLL, roll); }

    private void engage(ServerPlayer p, Autopilot next) {
        auto = next;
        cruising = false;
        setThrottle(0.8f);
        coast = null;
        mounted = false;
        setChute(false);
        owner = p.getUUID();
        autoAge = 0;
        entityData.set(PILOTED, true);
    }

    private Autopilot idle() {
        return new Autopilot(this, Mission.defaults(java.util.List.of()), home == null ? blockPosition() : home);
    }

    /** A fixed wing without wheels can only leave the ground from a launcher. */
    private boolean canTakeOff(ServerPlayer p) {
        if (!droneType().needsRail() || mounted || !grounded()) return true;
        return false;
    }

    private void launchSound() {
        DroneType t = droneType();
        level().playSound(null, blockPosition(), (t.quad ? AirWar.SND_ROTOR : t.wheeled() ? AirWar.SND_RUNWAY
                : t.engine == DroneType.Engine.JET ? AirWar.SND_RATO : AirWar.SND_CATAPULT).get(), SoundSource.NEUTRAL, 4f, 1f);
    }

    public void startMission(ServerPlayer p, Mission mission) {
        if (broken() != 0 || downed) return;
        if (com.stxmods.airwar.block.JammerBlock.interferenceAt(level(), position()) >= 1f) {
            p.displayClientMessage(Component.translatable("hud.airwar.jammed"), true);
            return;
        }
        if (mission.points().isEmpty() || !hasFuel(p) || !canTakeOff(p)) return;
        stopPilot();
        boolean fromGround = grounded();
        if (home == null || fromGround && auto == null) home = blockPosition();
        failsafeHome = mission.homeOnLost();
        boolean standing = fromGround && getDeltaMovement().lengthSqr() < 0.04;
        if (standing) {
            launchSound();
            if (droneType().needsRail()) {
                Net.toNear((ServerLevel) level(), getX(), getY(), getZ(), new Net.Launch(getId(), getX(), getY(), getZ(), getYRot()));
                setXRot(-18);
                setPos(getX(), getY() + 1.2, getZ());
            }
        }
        Autopilot a = new Autopilot(this, mission, home);
        if (standing && droneType().wheeled()) a.roll();
        engage(p, a);
    }

    public void returnHome(ServerPlayer p) {
        if (broken() != 0 || downed) return;
        if (grounded() || home == null) return;
        stopPilot();
        Autopilot a = idle();
        a.goHome();
        engage(p, a);
    }

    public void startLanding(ServerPlayer p) {
        if (broken() != 0 || downed) return;
        if (droneType().landing() == DroneType.Landing.NONE) {
            p.displayClientMessage(Component.translatable("msg.airwar.no_landing"), true);
            return;
        }
        if (grounded()) return;
        launchPending = false;
        Autopilot a = idle();
        a.landHere();
        engage(p, a);
        if (pilot != null) Net.toPlayer(p, new Net.Pilot(getId(), true, true)); // keep watching
    }

    public void cancelAuto(ServerPlayer p) {
        if (isAuto()) engage(p, idle());
    }

    /** The pilot left on purpose. A dive goes on as it was, otherwise the drone holds position. */
    public void release(ServerPlayer p) {
        if (auto != null || broken() != 0 || downed) { // was only watching: the flight goes on
            stopPilot();
            entityData.set(PILOTED, true);
            return;
        }
        Vec3 v = getDeltaMovement();
        boolean flying = !grounded();
        boolean diving = flying && v.y < -0.2 && -v.y > v.horizontalDistance() * 0.35;
        stopPilot();
        if (!droneType().quad && flying && !mounted) {
            // no task: the plane keeps the turn, climb and throttle it was left with
            cruising = true;
            cruiseSpeed = (float) v.length() * 20;
            owner = p.getUUID();
            autoAge = 0;
            entityData.set(PILOTED, true);
        } else if (diving) {
            coast = v;
            owner = p.getUUID();
            autoAge = 0;
            entityData.set(PILOTED, true);
        } else if (flying && v.horizontalDistanceSqr() > 0.0225) {
            // a quad that was moving (over 3 m/s) keeps its course
            cruising = true;
            owner = p.getUUID();
            autoAge = 0;
            entityData.set(PILOTED, true);
        } else if (flying) {
            engage(p, idle());
            autoAge = 40;
        }
        if (isPiloted() && level() instanceof ServerLevel server) keepLoaded(server, v);
    }

    /** A quad left alone at speed flies straight and level until it meets something or runs dry. */
    private void cruiseQuad(ServerLevel server) {
        autoAge++;
        Vec3 v = getDeltaMovement();
        v = new Vec3(v.x, v.y * 0.85, v.z);
        setDeltaMovement(v);
        Vec3 from = position();
        move(MoverType.SELF, v);
        if (caughtByNet(from, position())) return;
        if (ranInto(from)) {
            detonate();
            return;
        }
        if (horizontalCollision) {
            if (hardImpact(v, from)) {
                detonate();
                return;
            }
            cruising = false;
            setDeltaMovement(Vec3.ZERO);
            auto = idle(); // stops and hovers in front of the obstacle
            autoAge = 40;
        } else if (verticalCollision && v.y < 0) {
            if (hardImpact(v, from)) detonate();
            else touchDown(server);
            return;
        }
        burn(0.8f);
        if (fuel() <= 0) return;
        keepLoaded(server, v);
        if (autoAge % 10 == 0) report(true);
        if (autoAge % 100 == 0) rememberForOwner(server);
    }

    /** Was the part of the movement that got blocked faster than the detonation speed? */
    boolean hardImpact(Vec3 wanted, Vec3 from) {
        Vec3 got = position().subtract(from);
        if (wanted.subtract(got).length() * 20 > DroneType.CRASH_SPEED) return true;
        // a shallow dive blocks only the small downward part: there the whole speed counts
        boolean ground = wanted.y < 0 && got.y - wanted.y > 1e-4;
        return ground && !chute() && wanted.length() * 20 > droneType().groundLimit();
    }

    /** A living thing or vehicle the drone has just run into. */
    private boolean ranInto(Vec3 from) {
        AABB path = getBoundingBox().expandTowards(from.subtract(position())).inflate(0.2);
        return !level().getEntities(this, path, e -> e.isAlive() && e.isPickable() && !e.isSpectator()
                && !(e instanceof DroneHitPart) && !(e instanceof DroneEntity) && (pilot == null || !e.getUUID().equals(pilot)
                        && !(e instanceof OperatorEntity o && pilot.equals(o.owner())))).isEmpty();
    }

    /** Villagers run from a drone that flies near them. */
    private void scare(ServerLevel server) {
        for (var villager : server.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, getBoundingBox().inflate(20))) {
            var brain = villager.getBrain();
            brain.setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.HURT_BY, damageSources().generic());
            Vec3 away = net.minecraft.world.entity.ai.util.LandRandomPos.getPosAway(villager, 14, 6, position());
            if (away != null) brain.setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET,
                    new net.minecraft.world.entity.ai.memory.WalkTarget(away, 0.8f, 1));
        }
    }

    private void report(boolean active) {
        ServerPlayer p = owner == null ? null : ((ServerLevel) level()).getServer().getPlayerList().getPlayer(owner);
        if (p != null) Net.toPlayer(p, new Net.Status(active, getX(), getZ()));
    }

    private void keepLoaded(ServerLevel server, Vec3 v) {
        boolean watched = server.players().stream().anyMatch(p -> p.distanceToSqr(getX(), p.getY(), getZ()) < 200 * 200);
        if (!watched) { // over 200 blocks from every player: only the chunk it is entering
            ChunkPos next = new ChunkPos(BlockPos.containing(position().add(v.x * 5, 0, v.z * 5)));
            server.getChunkSource().addRegionTicket(TICKET, next, 2, next);
            return;
        }
        // radius 3 ticks a 3x3 square; points up to a second ahead overlap for the fastest planes.
        // Bigger or farther tickets made the server generate so much terrain that it lagged.
        for (int ahead = 0; ahead <= 20; ahead += 10) {
            ChunkPos chunk = new ChunkPos(BlockPos.containing(position().add(v.x * ahead, 0, v.z * ahead)));
            server.getChunkSource().addRegionTicket(TICKET, chunk, 3, chunk);
        }
    }

    void touchDown(ServerLevel server) {
        setDeltaMovement(Vec3.ZERO);
        setXRot(0);
        entityData.set(ROLL, 0f);
        setOnGround(true);
        setChute(false);
        cruising = false;
        setThrottle(0);
        stopPilot();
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
            cruising = false;
            setThrottle(0);
            setChute(false);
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
        if (ammo() <= 0 || level().getGameTime() - lastShot < 8) return;
        lastShot = level().getGameTime();
        entityData.set(AMMO, ammo() - 1);
        ServerPlayer who = by == null ? null : server.getServer().getPlayerList().getPlayer(by);
        if (droneType().cargo()) {
            if (!hold.isEmpty()) {
                net.minecraft.world.entity.item.ItemEntity item = new net.minecraft.world.entity.item.ItemEntity(
                        server, getX(), getY() - 0.4, getZ(), hold.remove(hold.size() - 1));
                item.setDeltaMovement(v.x, -0.05, v.z);
                server.addFreshEntity(item);
            }
            if (who != null) who.displayClientMessage(Component.translatable("msg.airwar.dropped", ammo()), true);
            return;
        }
        GrenadeEntity g = new GrenadeEntity(AirWar.GRENADE.get(), server);
        g.power = droneType().bomb();
        g.setPos(getX(), getY() - 0.3, getZ());
        g.setDeltaMovement(v.x, -0.1, v.z);
        ServerPlayer p = by == null ? null : server.getServer().getPlayerList().getPlayer(by);
        if (p != null) g.setOwner(p);
        server.addFreshEntity(g);
        if (p != null) p.displayClientMessage(Component.translatable("msg.airwar.dropped", ammo()), true);
    }

    /** Drops so that the load lands on the target: throwables lose 1 % speed and gain 0.03 fall per tick. */
    void dropOn(ServerLevel server, Vec3 target) {
        double vx = 0, vy = -0.1, fallen = 0, reach = 0, decay = 1;
        for (int i = 0; i < 400 && getY() - 0.3 - fallen > target.y; i++) {
            fallen -= vy;
            vy = (vy - 0.03) * 0.99;
            reach += decay;
            decay *= 0.99;
        }
        if (reach > 0) vx = 1 / reach;
        drop(server, new Vec3((target.x - getX()) * vx, 0, (target.z - getZ()) * vx), owner);
    }

    /** Rounds fired since the trigger was pressed. */
    private int burst;

    /** Where the drone was in the last few ticks: the shooter sees targets a little in the past. */
    private final Vec3[] trail = new Vec3[8];

    /** How big the drone is for bullets. */
    private double targetRadius() {
        DroneType t = droneType();
        if (t.quad) return t == DroneType.BABA_YAGA ? 1.3 : 0.7;
        return t.wheeled() || t == DroneType.TU_141 ? 1.8 : 1.2;
    }

    /** Squared distance from the muzzle to the hit, or infinity on a miss. */
    private double hitBy(Vec3 from, Vec3 to) {
        double best = Double.MAX_VALUE, r = targetRadius();
        for (int i = -1; i < trail.length; i++) {
            Vec3 at = i < 0 ? position() : trail[i];
            if (at == null) continue;
            var hit = new AABB(at, at).inflate(r, Math.max(0.5, r * 0.5), r).clip(from, to);
            if (hit.isPresent()) best = Math.min(best, from.distanceToSqr(hit.get()));
        }
        return best;
    }

    private void shoot(ServerLevel server, ServerPlayer p, Vec3 dir) {
        // 600 rounds a minute, like a Kalashnikov
        if (ammo() <= 0 || level().getGameTime() - lastShot < 2) return;
        // the first round of a press is the single shot, the following ones continue the burst
        boolean opening = level().getGameTime() - lastShot > 4;
        burst = opening ? 1 : burst + 1;
        lastShot = level().getGameTime();
        entityData.set(AMMO, ammo() - 1);
        dir = dir.add(random.nextGaussian() * 0.006, random.nextGaussian() * 0.006, random.nextGaussian() * 0.006).normalize();
        Vec3 from = position().add(0, 0.15, 0), to = from.add(dir.scale(128));
        var block = server.clip(new net.minecraft.world.level.ClipContext(from, to,
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        if (block.getType() != net.minecraft.world.phys.HitResult.Type.MISS) to = block.getLocation();
        net.minecraft.world.entity.Entity best = null;
        double bestDist = from.distanceToSqr(to);
        for (net.minecraft.world.entity.Entity e : server.getEntities(this, new AABB(from, to).inflate(12),
                e -> e.isAlive() && !e.isSpectator() && (e instanceof LivingEntity || e instanceof DroneEntity)
                        && !e.getUUID().equals(p.getUUID()))) {
            // a pilot flying another drone is invisible and travels with it: hit the drone instead
            if (e instanceof ServerPlayer other && Body.away(other)) continue;
            double dist = e instanceof DroneEntity d ? d.hitBy(from, to)
                    : e.getBoundingBox().inflate(0.3).clip(from, to).map(from::distanceToSqr).orElse(Double.MAX_VALUE);
            if (dist < bestDist) {
                bestDist = dist;
                best = e;
            }
        }
        Vec3 end = from.add(dir.scale(Math.sqrt(bestDist)));
        Net.toNear(server, getX(), getY(), getZ(), new Net.Tracer(from.x, from.y - 0.25, from.z, end.x, end.y, end.z));
        if (best != null) {
            best.invulnerableTime = 0;
            if (best instanceof DroneEntity d) d.struck = end;
            best.hurt(damageSources().generic(), 4f);
            server.sendParticles(ParticleTypes.CRIT, end.x, end.y, end.z, 8, 0.1, 0.1, 0.1, 0.2);
            p.playNotifySound(net.minecraft.sounds.SoundEvents.ARROW_HIT_PLAYER, SoundSource.PLAYERS, 0.6f, 1.2f);
        } else if (block.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
            server.sendParticles(ParticleTypes.SMOKE, end.x, end.y, end.z, 2, 0.05, 0.05, 0.05, 0.01);
        }
        server.playSound(null, blockPosition(), (opening ? AirWar.SND_SHOT_SINGLE : AirWar.SND_SHOT).get(), SoundSource.PLAYERS, 5f, 1f);
    }

    public void startPilot(ServerPlayer p) {
        if (pilot != null && !isPilot(p)) {
            p.displayClientMessage(Component.translatable("msg.airwar.busy"), true);
            return;
        }
        if (com.stxmods.airwar.block.JammerBlock.interferenceAt(level(), position()) >= 1f) {
            p.displayClientMessage(Component.translatable("hud.airwar.jammed"), true);
            return;
        }
        if (!hasFuel(p) || !canTakeOff(p)) return;
        if (Body.away(p)) Body.exit(p); // still attached to another drone
        boolean watch = auto != null || broken() != 0 || downed; // the autopilot (or gravity) flies while the player looks
        if (!watch) {
            if (grounded()) home = blockPosition();
            coast = null;
            cruising = false;
            launchPending = getDeltaMovement().horizontalDistanceSqr() < 0.04;
        }
        pilot = p.getUUID();
        owner = p.getUUID();
        cruiseStep.identity(); // the turn of an earlier flight must not carry over
        Body.enter(p, this);
        pilotSince = lastInput = level().getGameTime();
        entityData.set(PILOTED, true);
        Net.toPlayer(p, new Net.Pilot(getId(), true, watch));
    }

    /** The watching player grabs the sticks. */
    public void takeOver(ServerPlayer p) {
        if (auto == null) return;
        auto = null;
        setChute(false);
        launchPending = false;
        pilotSince = lastInput = level().getGameTime();
        Net.toPlayer(p, new Net.Pilot(getId(), true, false));
    }

    public void stopPilot() {
        ServerPlayer p = pilotPlayer();
        if (p != null) {
            Net.toPlayer(p, new Net.Pilot(getId(), false, false));
            Orders.remember(p, this);
            Body.exit(p, this);
        }
        pilot = null;
        coast = null;
        entityData.set(PILOTED, false);
    }

    /** Same flight law as at the sticks, with the controls frozen. */
    private void cruise(ServerLevel server) {
        DroneType t = droneType();
        if (t.quad) {
            cruiseQuad(server);
            return;
        }
        autoAge++;
        cruiseSpeed += Mth.clamp(throttle() * t.maxSpeed - cruiseSpeed, -0.2f, 0.5f);
        cruiseSpeed = Mth.clamp(cruiseSpeed + Mth.sin(getXRot() * Mth.DEG_TO_RAD) * 0.4f, 0f, t.maxSpeed * 1.15f);
        float wing = Mth.clamp(cruiseSpeed / (t.minSpeed * 0.85f), 0f, 1f);
        org.joml.Quaternionf q = attitude(getYRot(), getXRot(), entityData.get(ROLL)).mul(cruiseStep);
        org.joml.Vector3f e = q.getEulerAnglesYXZ(new org.joml.Vector3f());
        boolean looping = Math.abs(cruiseStep.getEulerAnglesYXZ(new org.joml.Vector3f()).x) > 0.2f * Mth.DEG_TO_RAD;
        righting = rightSelf(q, righting, looping, 70f / 20 * Mth.DEG_TO_RAD);
        if (righting) { // the roll the pilot left in must not fight the recovery
            org.joml.Vector3f step = cruiseStep.getEulerAnglesYXZ(new org.joml.Vector3f());
            cruiseStep.rotationYXZ(step.y, step.x, 0);
            q.getEulerAnglesYXZ(e);
        }
        float pitch = e.x * Mth.RAD_TO_DEG;
        if (wing < 1) pitch = Math.min(75, pitch + (1 - wing) * 2.75f);
        if (getY() > level().getMaxBuildHeight() + 200) pitch = Math.max(pitch, 0);
        setYRot(-e.y * Mth.RAD_TO_DEG);
        setXRot(pitch);
        entityData.set(ROLL, e.z * Mth.RAD_TO_DEG);
        Vec3 v = Vec3.directionFromRotation(pitch, getYRot()).scale(cruiseSpeed / 20)
                .add(0, -(1 - wing * wing) * 0.7, 0);
        Vec3 from = position();
        setDeltaMovement(v);
        move(MoverType.SELF, v);
        if (caughtByNet(from, position())) return;
        if (ranInto(from)) {
            detonate();
            return;
        }
        if (horizontalCollision || verticalCollision) {
            boolean gentle = !horizontalCollision && !hardImpact(v, from);
            if (gentle) touchDown(server);
            else detonate();
            return;
        }
        burn(Math.max(0.1f, throttle()));
        if (!cruising) return; // out of fuel
        keepLoaded(server, v);
        if (autoAge % 10 == 0) report(true);
        if (autoAge % 100 == 0) rememberForOwner(server);
    }

    private void rememberForOwner(ServerLevel server) {
        ServerPlayer p = owner == null ? null : server.getServer().getPlayerList().getPlayer(owner);
        if (p != null) Orders.remember(p, this);
    }

    /** Ticks in the air: two drones just leaving neighbouring launchers must not count as a ram. */
    private int airTime;

    /** Where this drone was a tick ago. */
    private Vec3 before() {
        Vec3 last = trail[(int) Math.floorMod(level().getGameTime() - 1, (long) trail.length)];
        return last == null || last.distanceToSqr(position()) > 100 ? position() : last;
    }

    /** Flying into another drone destroys both. The whole path of the last tick counts, so fast ones cannot slip past. */
    private boolean ram() {
        if (airTime < 40) return false;
        for (DroneEntity other : level().getEntitiesOfClass(DroneEntity.class, getBoundingBox().inflate(12),
                o -> o != this && o.isAlive() && (o.airTime >= 40 || o.grounded()))) {
            Vec3 start = before().subtract(other.before());
            Vec3 step = position().subtract(other.position()).subtract(start);
            double when = step.lengthSqr() < 1e-6 ? 0 : Mth.clamp(-start.dot(step) / step.lengthSqr(), 0, 1);
            double reach = (targetRadius() + other.targetRadius()) * 0.7;
            if (start.add(step.scale(when)).lengthSqr() > reach * reach) continue;
            other.detonate();
            detonate();
            return true;
        }
        return false;
    }

    private void serverTick() {
        if (tickCount % 10 == 0 && !grounded()) scare((ServerLevel) level());
        trail[(int) (level().getGameTime() % trail.length)] = position();
        airTime = grounded() || mounted ? 0 : airTime + 1;
        if (ram()) return;
        if (burst > 1 && level().getGameTime() - lastShot == 3) { // the echo after the last round
            level().playSound(null, blockPosition(), AirWar.SND_SHOT_TAIL.get(), SoundSource.PLAYERS, 5f, 1f);
            burst = 0;
        }
        ServerLevel server = (ServerLevel) level();
        if (tickCount % 2 == 0 || tickCount == 1) { // in steps of 0.05, sent only when it changes
            float now = downed ? 1f : com.stxmods.airwar.block.JammerBlock.interferenceAt(server, position());
            entityData.set(JAM, Math.round(now * 20f) / 20f);
        }
        float jam = jam();
        if (jam >= 1f && !downed) {
            if (!grounded()) goDown();
            else if (pilot != null) {
                ServerPlayer p = pilotPlayer();
                if (p != null) p.displayClientMessage(Component.translatable("hud.airwar.jammed"), true);
                stopPilot();
                return;
            }
        }
        if (pilot != null) {
            ServerPlayer p = pilotPlayer();
            if (p != null && p.isAlive() && !Body.controls(p, this)) {
                release(p);
                return;
            }
            boolean holds = p != null && (p.getMainHandItem().is(AirWar.REMOTE.get()) || p.getOffhandItem().is(AirWar.REMOTE.get()));
            if (p == null || !p.isAlive() || p.level() != level()) {
                stopPilot();
                if (auto != null) entityData.set(PILOTED, true); // the task goes on
            } else if (!holds || level().getGameTime() - lastInput > 200) {
                release(p);
                return;
            } else {
                Body.follow(p, this);
                if (auto == null && !downed && !grounded()) burn(1f);
            }
            if (auto == null && broken() == 0 && !downed) return;
            lastInput = level().getGameTime();
        }
        if (downed) {
            crashDown(server);
            return;
        }
        if (auto != null) {
            autoAge++;
            auto.tick(server);
            if (isRemoved()) return;
            if (auto != null) burn(auto.mission.speed() / 100f);
            keepLoaded(server, getDeltaMovement());
            if (autoAge % 10 == 0 && auto != null) report(true);
            return;
        }
        if (broken() != 0) {
            fall(server);
            return;
        }
        if (cruising) {
            cruise(server);
            return;
        }
        if (coast != null) {
            autoAge++;
            Vec3 from = position();
            setDeltaMovement(coast);
            move(MoverType.SELF, coast);
            if (caughtByNet(from, position())) return;
            if (ranInto(from)) {
                detonate();
                return;
            }
            if (horizontalCollision || verticalCollision) {
                if (hardImpact(coast, from)) detonate();
                else touchDown(server);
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
            v = new Vec3(v.x * 0.996, v.y - (glide ? 0.008 : 0.049), v.z * 0.996);
            setDeltaMovement(v);
            Vec3 from = position();
            move(MoverType.SELF, v);
            if (caughtByNet(from, position())) return;
            if (horizontalCollision || verticalCollision) {
                if (hardImpact(v, from)) detonate();
                else setDeltaMovement(Vec3.ZERO);
            } else {
                keepLoaded(server, v);
            }
        }
    }

    /** State sent by the pilot's client. */
    public void applyPilotState(Net.State s) {
        if (broken() != 0 || downed) return;
        if (auto != null) return;
        lastInput = level().getGameTime();
        Vec3 from = position();
        Vec3 to = new Vec3(s.x(), s.y(), s.z());
        if (!Double.isFinite(to.lengthSqr()) || from.distanceToSqr(to) > 1600) {
            stopPilot();
            return;
        }
        Vec3 v = new Vec3(s.vx(), s.vy(), s.vz());
        // a broken client must not write NaN into the saved drone
        if (!Float.isFinite(s.yaw() + s.pitch() + s.roll()) || !Double.isFinite(v.lengthSqr())) return;
        setPos(to.x, to.y, to.z);
        if (!droneType().quad) {
            org.joml.Quaternionf step = attitude(getYRot(), getXRot(), entityData.get(ROLL)).conjugate()
                    .mul(attitude(s.yaw(), s.pitch(), s.roll()));
            cruiseStep.slerp(step, 0.4f);
        }
        if (Float.isFinite(s.throttle())) setThrottle(s.throttle());
        setYRot(s.yaw());
        setXRot(s.pitch());
        setDeltaMovement(v);
        entityData.set(ROLL, s.roll());
        setOnGround(grounded());
        if (caughtByNet(from, to)) return;
        // flew into an upright net: the client stopped at it and reports a crash
        if (s.crashed() && caughtByNet(from, to.add(to.subtract(from).normalize().scale(0.6)))) return;
        if (launchPending && v.length() > 0.25) {
            launchPending = false;
            mounted = false;
            launchSound();
            if (droneType().needsRail()) Net.toNear((ServerLevel) level(), from.x, from.y, from.z, new Net.Launch(getId(), from.x, from.y, from.z, s.yaw()));
        }
        boolean hit = s.crashed();
        if (!hit && v.length() > 0.35 && level().getGameTime() - pilotSince > 20) {
            AABB path = getBoundingBox().expandTowards(from.subtract(to)).inflate(0.2);
            hit = !level().getEntities(this, path, e -> e.isAlive() && e.isPickable() && !e.isSpectator() && !(e instanceof DroneHitPart) && !(e instanceof DroneEntity)
                    && !e.getUUID().equals(pilot) && !(e instanceof OperatorEntity o && pilot.equals(o.owner()))).isEmpty();
        }
        if (hit) detonate();
        else settle();
    }

    boolean caughtByNet(Vec3 from, Vec3 to) {
        if (from.distanceToSqr(to) < 0.0004) return false;
        int steps = Mth.ceil(from.distanceTo(to) / 0.25);
        for (int i = 0; i <= steps; i++) {
            Vec3 at = from.lerp(to, (double) i / steps);
            // the whole body counts: an upright net stops a wide drone before its centre gets into the block
            AABB body = getBoundingBox().move(at.subtract(position())).inflate(0.15);
            for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(body.minX, body.minY, body.minZ),
                    BlockPos.containing(body.maxX, body.maxY, body.maxZ))) {
                net.minecraft.world.level.block.state.BlockState state = level().getBlockState(pos);
                if (!(state.getBlock() instanceof com.stxmods.airwar.block.DroneNet)) continue;
                var shape = state.getShape(level(), pos);
                if (shape.isEmpty() || !shape.bounds().move(pos).intersects(body)) continue;
                vanish();
                return true;
            }
        }
        return false;
    }

    /** Caught in a net: gone without an explosion. */
    public void vanish() {
        if (isRemoved() || !(level() instanceof ServerLevel server)) return;
        ServerPlayer holder = pilot != null ? pilotPlayer() : owner == null ? null : server.getServer().getPlayerList().getPlayer(owner);
        stopPilot();
        if (holder != null) Orders.forget(holder, this);
        if (isAuto()) report(false);
        for (ItemStack s : hold) spawnAtLocation(s);
        hold.clear();
        discard();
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
        for (ItemStack s : hold) spawnAtLocation(s);
        hold.clear();
        discard();
        if (t.warhead <= 0) {
            for (var victim : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.8))) {
                victim.hurt(damageSources().explosion(this, null), 6f);
            }
        }
        if (t.warhead > 0) {
            server.explode(this, getX(), getY(), getZ(), t.warhead, Level.ExplosionInteraction.TNT);
            com.stxmods.airwar.compat.SbwCompat.damageVehicles(server, position(), t.warhead, this);
            server.playSound(null, getX(), getY(), getZ(), AirWar.SND_BOOM.get(), SoundSource.BLOCKS, 8f, 1f);
        } else {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 20, 0.3, 0.3, 0.3, 0.02);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(AirWar.REMOTE.get()) || held.is(AirWar.DESIGNATOR.get())) {
            if (!level().isClientSide && isPiloted() && !mayLink(player.getUUID())) { // in flight under someone else
                player.displayClientMessage(Component.translatable("msg.airwar.busy"), true);
                return InteractionResult.CONSUME;
            }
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
        // gunpowder rearms: one for a bomb, or for fifty rounds
        if (held.is(net.minecraft.world.item.Items.GUNPOWDER) && !droneType().cargo() && droneType().maxAmmo() > 0
                && !isPiloted() && grounded()) {
            if (!level().isClientSide) {
                if (ammo() < droneType().maxAmmo()) {
                    setAmmo(ammo() + (droneType().shooter() ? 50 : 1));
                    if (!player.isCreative()) held.shrink(1);
                }
                player.displayClientMessage(Component.translatable("msg.airwar.rearmed", ammo(), droneType().maxAmmo()), true);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (droneType().cargo() && !held.isEmpty() && !isPiloted() && grounded()) {
            if (!level().isClientSide) {
                if (hold.size() < droneType().maxAmmo()) {
                    hold.add(held.copy());
                    held.setCount(0);
                    entityData.set(AMMO, hold.size());
                    player.displayClientMessage(Component.translatable("msg.airwar.loaded", hold.size(), droneType().maxAmmo()), true);
                } else {
                    player.displayClientMessage(Component.translatable("msg.airwar.hold_full"), true);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isShiftKeyDown() && held.isEmpty() && !isPiloted()) {
            if (!level().isClientSide) pickUp(player);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    /**
     * A plane left lying on its side (usually after pulling through the vertical) rolls itself upright.
     * Starts past about 50 degrees of bank, or belly up once the pilot stops pitching (so that loops
     * still work). Never while the nose points nearly straight up or down, and
     * runs until the wings are level. Returns whether it is still rolling.
     */
    public static boolean rightSelf(org.joml.Quaternionf q, boolean active, boolean pitching, float maxStep) {
        org.joml.Vector3f up = new org.joml.Quaternionf(q).conjugate().transform(new org.joml.Vector3f(0, 1, 0));
        float side = Math.abs(up.x), nose = Math.abs(up.z);
        boolean bellyUp = up.y < 0 && !pitching;
        if (nose > (active ? 0.92f : 0.8f)) return false;
        if (side < 0.75f && !bellyUp && (!active || up.y < 0)) return false;
        float error = (float) Math.atan2(-up.x, up.y);
        q.rotateZ(Mth.clamp(error, -maxStep, maxStep));
        return Math.abs(error) > 0.03f;
    }

    private boolean righting;

    /** Quadcopters die after two hits; a plane loses a wing or its tail after nine. */
    private void takeHit(Vec3 at) {
        hits++;
        if (droneType().quad) {
            if (hits >= QUAD_HITS) detonate();
        } else if (broken() == 0 && hits >= PLANE_HITS) {
            if (grounded()) detonate();
            else breakOff(at);
        }
    }

    /** The link is jammed dead: the drone falls with what speed it has. The pilot can only watch. */
    private void goDown() {
        downed = true;
        auto = null;
        coast = null;
        cruising = false;
        mounted = false;
        setThrottle(0);
        setChute(false);
        autoAge = 0;
        entityData.set(PILOTED, true);
        ServerPlayer p = pilot != null ? pilotPlayer() : null;
        if (p != null) {
            Net.toPlayer(p, new Net.Pilot(getId(), true, true));
            p.displayClientMessage(Component.translatable("hud.airwar.jammed"), true);
        }
    }

    private void crashDown(ServerLevel server) {
        autoAge++;
        Vec3 v = getDeltaMovement();
        v = new Vec3(v.x * 0.985, Math.max(v.y - 0.04, -1.5), v.z * 0.985);
        setDeltaMovement(v);
        setXRot(Math.min(70f, getXRot() + 2f));
        setYRot(getYRot() + 6f);
        Vec3 from = position();
        move(MoverType.SELF, v);
        if (caughtByNet(from, position())) return;
        if (horizontalCollision || verticalCollision || ranInto(from) || autoAge > 600) {
            detonate();
            return;
        }
        keepLoaded(server, v);
    }

    private boolean downed;

    private void breakOff(Vec3 at) {
        int part = random.nextBoolean() ? RIGHT_WING : LEFT_WING;
        if (at != null) { // the side that was hit, in the drone's own frame
            org.joml.Vector3f local = attitude(getYRot(), getXRot(), entityData.get(ROLL)).conjugate()
                    .transform(at.subtract(position()).toVector3f());
            if (Math.abs(local.x) > targetRadius() * 0.3) part = local.x > 0 ? RIGHT_WING : LEFT_WING;
            else if (local.z < 0) part = TAIL;
        }
        // the velocity sent by the pilot (or set by the autopilot), not the position difference
        Vec3 motion = getDeltaMovement();
        if (cruising && !droneType().quad) motion = Vec3.directionFromRotation(getXRot(), getYRot()).scale(cruiseSpeed / 20);
        // the path actually flown over the last ticks, in case that velocity is stale or was damped by a gun mod
        Vec3 past = trail[(int) Math.floorMod(level().getGameTime() - 4, (long) trail.length)];
        if (past != null && past.distanceToSqr(position()) < 900) {
            Vec3 flown = position().subtract(past).scale(0.25);
            if (flown.lengthSqr() > motion.lengthSqr()) motion = flown;
        }
        // a plane in the air never stops dead: it carries on at least at its slowest flying speed
        double least = droneType().minSpeed / 20.0;
        if (motion.horizontalDistance() < least) {
            Vec3 nose = Vec3.directionFromRotation(0, getYRot()).scale(least);
            motion = new Vec3(nose.x, motion.y, nose.z);
        }
        auto = null;
        coast = null;
        cruising = false;
        mounted = false;
        setChute(false);
        setThrottle(0);
        setDeltaMovement(motion);
        entityData.set(BROKEN, part);
        entityData.set(PILOTED, true);
        autoAge = 0;
        ServerPlayer p = pilotPlayer();
        if (p != null) Net.toPlayer(p, new Net.Pilot(getId(), true, true)); // the operator only watches now
        level().playSound(null, blockPosition(), AirWar.SND_ENGINE_FAIL.get(), SoundSource.NEUTRAL, 6f, 0.8f);
        ((ServerLevel) level()).sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 3, 0.4, 0.3, 0.4, 0);
    }

    /** Out of control: tumbling down until it hits something. Big airframes turn slowly. */
    private void fall(ServerLevel server) {
        DroneType t = droneType();
        boolean heavy = t.wheeled() && t != DroneType.TB_01 && t != DroneType.BOBER && t != DroneType.UJ_22;
        int part = broken();
        autoAge++;
        float build = Math.min(1f, autoAge / 30f);
        float spin = (heavy ? 4f : 13f) * build * (part == LEFT_WING ? -1 : 1) * (part == TAIL ? 0.35f : 1f);
        Vec3 v = getDeltaMovement();
        // momentum carries the wreck on while gravity pulls it into an arc, curving to the hurt side
        v = new Vec3(v.x * 0.992, Math.max(v.y - 0.02, heavy ? -1.2 : -1.4), v.z * 0.992)
                .yRot((part == RIGHT_WING ? -0.6f : part == LEFT_WING ? 0.6f : 0f) * build * Mth.DEG_TO_RAD);
        // the nose follows the path
        float path = (float) Math.toDegrees(Math.atan2(-v.y, Math.max(0.2, v.horizontalDistance())));
        float aim = part == TAIL ? path + Mth.sin(autoAge * (heavy ? 0.12f : 0.35f)) * 35 : path + 10;
        setXRot(getXRot() + (aim - getXRot()) * (heavy ? 0.025f : 0.06f));
        setYRot(getYRot() + spin * 0.15f);
        entityData.set(ROLL, Mth.wrapDegrees(entityData.get(ROLL) + spin));
        setDeltaMovement(v);
        move(MoverType.SELF, v);
        server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 3, 0.2, 0.2, 0.2, 0.01);
        server.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 1, 0.15, 0.1, 0.15, 0.01);
        if (horizontalCollision || verticalCollision || autoAge > 1200) {
            detonate();
            return;
        }
        keepLoaded(server, v);
        if (autoAge % 10 == 0) report(true);
    }

    private void pickUp(Player player) {
        ItemStack stack = new ItemStack(AirWar.DRONES.get(droneType()).get());
        if (fuel() < 0.995f) stack.getOrCreateTag().putFloat("Fuel", fuel());
        if (!droneType().cargo() && ammo() < droneType().maxAmmo()) stack.getOrCreateTag().putInt("Ammo", ammo());
        if (!player.getInventory().add(stack)) player.drop(stack, false);
        for (ItemStack s : hold) if (!player.getInventory().add(s)) player.drop(s, false);
        hold.clear();
        if (player instanceof ServerPlayer sp) Orders.forget(sp, this);
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || level().isClientSide || isRemoved()) return false;
        Entity direct = source.getDirectEntity();
        boolean bullet = direct instanceof net.minecraft.world.entity.projectile.Projectile;
        if (source.getEntity() instanceof Player p && direct == p && !isPiloted()) {
            pickUp(p);
        } else if (bullet ? amount > 0f : amount >= 2f) {
            // gun mods deal one bullet's damage in two portions (normal and armour piercing): count it once
            if (bullet && !source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)) {
                long now = level().getGameTime();
                if (direct.getId() == lastBulletId && now - lastBulletTick <= 1) return true;
                lastBulletId = direct.getId();
                lastBulletTick = now;
            }
            // blasts and crushing blows finish it at once, bullets wear it down
            if (source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION) || amount >= 40f) {
                detonate();
            } else {
                Vec3 at = struck != null ? struck
                        : source.getDirectEntity() != null ? source.getDirectEntity().position() : null;
                struck = null;
                takeHit(at);
            }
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
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
        hits = tag.getInt("Hits");
        entityData.set(BROKEN, tag.getInt("Broken"));
        mounted = tag.getBoolean("Mounted");
        for (DroneType t : DroneType.values()) {
            if (t.id.equals(tag.getString("Kind"))) setDroneType(t);
        }
        if (tag.contains("Fuel")) setFuel(tag.getFloat("Fuel"));
        if (tag.contains("Ammo")) entityData.set(AMMO, tag.getInt("Ammo"));
        net.minecraft.nbt.ListTag stored = tag.getList("Hold", 10);
        hold.clear();
        for (int i = 0; i < stored.size(); i++) hold.add(ItemStack.of(stored.getCompound(i)));
        if (droneType().cargo()) entityData.set(AMMO, hold.size());
        if (tag.contains("Home")) home = BlockPos.of(tag.getLong("Home"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (owner != null) tag.putUUID("Owner", owner);
        tag.putInt("Hits", hits);
        tag.putInt("Broken", broken());
        tag.putString("Kind", droneType().id);
        tag.putBoolean("Mounted", mounted);
        tag.putInt("Ammo", ammo());
        tag.putFloat("Fuel", fuel());
        net.minecraft.nbt.ListTag stored = new net.minecraft.nbt.ListTag();
        for (ItemStack s : hold) stored.add(s.save(new CompoundTag()));
        tag.put("Hold", stored);
        if (home != null) tag.putLong("Home", home.asLong());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
