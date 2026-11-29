/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.CollisionContext
 */
package com.rbxlu.airsystem.content.drone;

import com.rbxlu.airsystem.util.ImpactEffects;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class Munition {
    private static final float POWER = 5.5f;
    private static final int WINDOW_RADIUS = 26;
    private final int netId;
    private Vec3 position;
    private Vec3 velocity;
    private float yaw;
    private float pitch;
    @Nullable
    private final Vec3 aimPoint;
    private int age;

    public Munition(int n, Vec3 vec3, Vec3 vec32, float f, float f2, @Nullable Vec3 vec33) {
        this.netId = n;
        this.position = vec3;
        this.velocity = vec32;
        this.yaw = f;
        this.pitch = f2;
        this.aimPoint = vec33;
    }

    public int netId() {
        return this.netId;
    }

    public Vec3 position() {
        return this.position;
    }

    public float yaw() {
        return this.yaw;
    }

    public float pitch() {
        return this.pitch;
    }

    public boolean tick(ServerLevel serverLevel) {
        Vec3 vec3;
        ++this.age;
        Vec3 vec32 = this.velocity.add(0.0, -0.055, 0.0).multiply(0.995, 0.99, 0.995);
        if (this.aimPoint != null && (vec3 = this.aimPoint.subtract(this.position)).horizontalDistance() > 0.5) {
            vec32 = vec32.add(new Vec3(vec3.x, 0.0, vec3.z).normalize().scale(0.035));
        }
        this.velocity = vec32;
        vec3 = this.position.add(vec32);
        BlockHitResult blockHitResult = serverLevel.clip(new ClipContext(this.position, vec3, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (net.minecraft.world.entity.Entity)null));
        if (blockHitResult.getType() != HitResult.Type.MISS) {
            ImpactEffects.detonateWarhead(serverLevel, blockHitResult.getLocation(), 5.5f, false, 26, null);
            return true;
        }
        this.position = vec3;
        this.yaw = (float)(Mth.atan2((double)vec32.z, (double)vec32.x) * 57.29577951308232) - 90.0f;
        this.pitch = (float)(-Mth.atan2((double)vec32.y, (double)vec32.horizontalDistance()) * 57.29577951308232);
        if (this.age > 600 || this.position.y < (double)(serverLevel.getMinBuildHeight() - 8)) {
            ImpactEffects.detonateWarhead(serverLevel, this.position, 5.5f, false, 26, null);
            return true;
        }
        return false;
    }

    public CompoundTag save() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putDouble("X", this.position.x);
        compoundTag.putDouble("Y", this.position.y);
        compoundTag.putDouble("Z", this.position.z);
        compoundTag.putDouble("VX", this.velocity.x);
        compoundTag.putDouble("VY", this.velocity.y);
        compoundTag.putDouble("VZ", this.velocity.z);
        compoundTag.putFloat("Yaw", this.yaw);
        compoundTag.putFloat("Pitch", this.pitch);
        compoundTag.putInt("Age", this.age);
        if (this.aimPoint != null) {
            compoundTag.putDouble("AimX", this.aimPoint.x);
            compoundTag.putDouble("AimY", this.aimPoint.y);
            compoundTag.putDouble("AimZ", this.aimPoint.z);
        }
        return compoundTag;
    }

    public static Munition load(CompoundTag compoundTag, int n) {
        Vec3 vec3 = compoundTag.contains("AimX") ? new Vec3(compoundTag.getDouble("AimX"), compoundTag.getDouble("AimY"), compoundTag.getDouble("AimZ")) : null;
        Munition munition = new Munition(n, new Vec3(compoundTag.getDouble("X"), compoundTag.getDouble("Y"), compoundTag.getDouble("Z")), new Vec3(compoundTag.getDouble("VX"), compoundTag.getDouble("VY"), compoundTag.getDouble("VZ")), compoundTag.getFloat("Yaw"), compoundTag.getFloat("Pitch"), vec3);
        munition.age = compoundTag.getInt("Age");
        return munition;
    }
}

