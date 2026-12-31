package com.stxmods.airwar;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Comparator;

/**
 * While flying, the real player travels invisible with the drone (so the world loads around it)
 * and an OperatorEntity stands where he was.
 */
@EventBusSubscriber(modid = AirWar.ID)
public final class Body {
    private static final String KEY = "airwar_body";
    private static final TicketType<ChunkPos> TICKET = TicketType.create("airwar_body", Comparator.comparingLong(ChunkPos::toLong), 60);

    private static final java.util.Map<java.util.UUID, OperatorEntity> BODIES = new java.util.HashMap<>();

    static boolean away(ServerPlayer p) { return p.getPersistentData().contains(KEY); }

    static boolean isBodyOf(ServerPlayer p, OperatorEntity body) {
        return away(p) && p.getPersistentData().getCompound(KEY).getUUID("clone").equals(body.getUUID());
    }

    static boolean controls(ServerPlayer p, DroneEntity d) {
        return away(p) && p.getPersistentData().getCompound(KEY).getUUID("drone").equals(d.getUUID());
    }

    static void enter(ServerPlayer p, DroneEntity drone) {
        if (away(p)) return;
        p.stopRiding();
        OperatorEntity body = new OperatorEntity(AirWar.OPERATOR.get(), p.level());
        body.moveTo(p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot());
        body.yBodyRot = body.yHeadRot = p.getYRot();
        body.setOwner(p);
        CompoundTag tag = new CompoundTag();
        tag.putDouble("x", p.getX());
        tag.putDouble("y", p.getY());
        tag.putDouble("z", p.getZ());
        tag.putFloat("yaw", p.getYRot());
        tag.putFloat("pitch", p.getXRot());
        tag.putString("dim", p.level().dimension().location().toString());
        tag.putBoolean("invisible", p.isInvisible());
        tag.putBoolean("invulnerable", p.isInvulnerable());
        tag.putUUID("clone", body.getUUID());
        tag.putUUID("drone", drone.getUUID());
        tag.putLong("seen", p.level().getGameTime());
        p.getPersistentData().put(KEY, tag);
        p.level().addFreshEntity(body);
        BODIES.put(p.getUUID(), body);
        p.setInvisible(true);
        p.setInvulnerable(true);
        p.setNoGravity(true);
        p.refreshDimensions();
    }

    static void follow(ServerPlayer p, DroneEntity drone) {
        if (!away(p)) return;
        p.setInvisible(true);
        p.fallDistance = 0;
        p.absMoveTo(drone.getX(), drone.getY(), drone.getZ());
        p.serverLevel().getChunkSource().move(p);
        CompoundTag tag = p.getPersistentData().getCompound(KEY);
        tag.putLong("seen", p.level().getGameTime());
        ChunkPos home = new ChunkPos((int) Math.floor(tag.getDouble("x")) >> 4, (int) Math.floor(tag.getDouble("z")) >> 4);
        p.serverLevel().getChunkSource().addRegionTicket(TICKET, home, 2, home);
    }

    static void exit(ServerPlayer p, DroneEntity d) {
        if (controls(p, d)) exit(p);
    }

    /** The drone stopped reporting (unloaded, removed, another mod): bring the player back. */
    @SubscribeEvent
    public static void watchdog(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !away(p)) return;
        long silent = p.level().getGameTime() - p.getPersistentData().getCompound(KEY).getLong("seen");
        if (silent > 40 || silent < -40) exit(p);
    }

    static void exit(ServerPlayer p) {
        if (!away(p)) return;
        CompoundTag tag = p.getPersistentData().getCompound(KEY);
        ServerLevel level = p.server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("dim"))));
        if (level == null) level = p.serverLevel();
        if (level.getEntity(tag.getUUID("clone")) instanceof OperatorEntity body) body.discard();
        OperatorEntity held = BODIES.remove(p.getUUID());
        if (held != null) {
            held.discard();
            // tell this client directly, without waiting for the entity tracker
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket(held.getId()));
        }
        restore(p, tag);
        p.teleportTo(level, tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"), tag.getFloat("yaw"), tag.getFloat("pitch"));
        p.serverLevel().getChunkSource().move(p);
    }

    private static void restore(ServerPlayer p, CompoundTag tag) {
        p.getPersistentData().remove(KEY);
        p.setInvisible(tag.getBoolean("invisible"));
        p.setInvulnerable(tag.getBoolean("invulnerable"));
        p.setNoGravity(false);
        p.fallDistance = 0;
        p.refreshDimensions();
    }

    /**
     * The invisible pilot sits where the drone is, and his hitbox would catch the bullets of TACZ and
     * SuperbWarfare before the drone does. While away it shrinks to a point.
     */
    @SubscribeEvent
    public static void size(net.neoforged.neoforge.event.entity.EntityEvent.Size e) {
        if (e.getEntity() instanceof ServerPlayer p && away(p)) {
            e.setNewSize(net.minecraft.world.entity.EntityDimensions.fixed(0.01f, 0.01f));
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) exit(p);
    }

    /** After a crash of the game the player comes back to where the body stood. */
    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) exit(p);
    }

    /** /kill and the like while flying: drop the items at the body. */
    @SubscribeEvent
    public static void death(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && away(p)) {
            CompoundTag tag = p.getPersistentData().getCompound(KEY);
            p.absMoveTo(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"));
            restore(p, tag);
        }
    }

    /** The invisible pilot rides inside the drone: shots must pass through him and reach it. */
    @SubscribeEvent
    public static void projectile(net.neoforged.neoforge.event.entity.ProjectileImpactEvent e) {
        if (e.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit
                && hit.getEntity() instanceof ServerPlayer p && away(p)) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void pickup(ItemEntityPickupEvent.Pre e) {
        if (e.getPlayer() instanceof ServerPlayer p && away(p)) e.setCanPickup(net.neoforged.neoforge.common.util.TriState.FALSE);
    }
}
