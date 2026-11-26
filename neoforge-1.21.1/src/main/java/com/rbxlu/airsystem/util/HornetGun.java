/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.rbxlu.airsystem.util;

import com.rbxlu.airsystem.content.drone.DroneFlight;
import com.rbxlu.airsystem.network.payload.TracerPayload;
import com.rbxlu.airsystem.util.HornetImpacts;
import java.util.Optional;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public final class HornetGun {
    private static SoundEvent SHOT;

    public static boolean fire(ServerLevel serverLevel, DroneFlight droneFlight, ServerPlayer serverPlayer) {
        if (!droneFlight.kind().name().equals("QUEEN_HORNET")) {
            return false;
        }
        if (!droneFlight.state().isAirborne()) {
            return true;
        }
        if (!droneFlight.spend()) {
            return false;
        }
        Vec3 vec3 = droneFlight.forward();
        double d = 0.012;
        vec3 = new Vec3(vec3.x + (Math.random() - 0.5) * d, vec3.y + (Math.random() - 0.5) * d, vec3.z + (Math.random() - 0.5) * d).normalize();
        Vec3 vec32 = droneFlight.position().add(vec3.scale(0.7));
        Vec3 vec33 = vec32.add(vec3.scale(96.0));
        Vec3 vec34 = vec32;
        Vec3 vec35 = vec33;
        for (int i = 0; i < 8; ++i) {
            BlockHitResult blockHitResult = serverLevel.clip(new ClipContext(vec34, vec33, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)serverPlayer));
            if (blockHitResult.getType() == HitResult.Type.MISS) {
                vec35 = vec33;
                break;
            }
            vec35 = blockHitResult.getLocation();
            if (!HornetImpacts.onBlockHit(serverLevel, blockHitResult, serverPlayer)) break;
            vec34 = vec35.add(vec3.scale(0.05));
            vec35 = vec33;
        }
        double d2 = vec32.distanceTo(vec35);
        Object object = null;
        Vec3 vec36 = vec35;
        AABB aABB = new AABB(vec32, vec35).inflate(1.0);
        for (Object object2 : serverLevel.getEntities((Entity)serverPlayer, aABB, HornetGun::lambda$fire$0)) {
            double d3;
            Optional optional = object2.getBoundingBox().inflate(0.1).clip(vec32, vec35);
            if (!optional.isPresent() || !((d3 = vec32.distanceTo((Vec3)optional.get())) < d2)) continue;
            d2 = d3;
            object = object2;
            vec36 = (Vec3)optional.get();
        }
        if (object != null) {
            vec35 = vec36;
            object.hurt(serverPlayer.damageSources().playerAttack((Player)serverPlayer), 5.0f);
        }
        TracerPayload tracerPayload = new TracerPayload(vec32.x, vec32.y, vec32.z, vec35.x, vec35.y, vec35.z);
        for (Optional optional : serverLevel.players()) {
            if (!(optional.position().distanceTo(vec32) < 128.0)) continue;
            PacketDistributor.sendToPlayer((ServerPlayer)optional, (CustomPacketPayload)tracerPayload, (CustomPacketPayload[])new CustomPacketPayload[0]);
        }
        if (SHOT == null) {
            SHOT = SoundEvent.createVariableRangeEvent((ResourceLocation)ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)"hornet_shot"));
        }
        serverLevel.playSound(null, vec32.x, vec32.y, vec32.z, SHOT, SoundSource.NEUTRAL, 1.3f, 0.95f + (float)Math.random() * 0.12f);
        return true;
    }

    private static boolean lambda$fire$0(Entity entity) {
        return entity instanceof LivingEntity && entity.isAlive();
    }
}

