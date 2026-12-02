/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.animal.ProxyEntity
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.airsbw;

import com.stxmods.airwar.util.RC;
import com.stxmods.airwar.content.drone.ProxyEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class AirLockPlace {
    private AirLockPlace() {
    }

    static void place(ProxyEntity bee, Vec3 vec3, Vec3 vec32, AABB aABB) {
        double d = vec3.x;
        double d2 = vec3.y;
        double d3 = vec3.z;
        try {
            double d4;
            double d5;
            double d6;
            double d7 = aABB.getXsize();
            double d8 = aABB.getYsize();
            double d9 = aABB.getZsize();
            double d10 = 0.5 * Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
            double d11 = d10 + 0.57 + 0.2 + 0.4;
            double d12 = Math.sqrt(vec32.x * vec32.x + vec32.y * vec32.y + vec32.z * vec32.z);
            if (d12 > 1.0E-4) {
                d6 = -vec32.x / d12;
                d5 = -vec32.y / d12;
                d4 = -vec32.z / d12;
            } else {
                d6 = 0.0;
                d5 = -1.0;
                d4 = 0.0;
            }
            d = vec3.x + d6 * d11;
            d2 = vec3.y + d5 * d11 - 0.3;
            d3 = vec3.z + d4 * d11;
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            d2 = vec3.y - 4.0;
        }
        bee.setPos(d, d2, d3);
    }
}

