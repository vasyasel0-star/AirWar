/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 */
package com.stxmods.airwar.util;

import com.rbxlu.airsystem.util.AirSystemConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class Salvo {
    public static double spreadFor(double d) {
        return Math.min(AirSystemConfig.groupScatter(), Math.max(4.0, d * 0.02));
    }

    public static BlockPos scatter(RandomSource randomSource, BlockPos blockPos, double d) {
        double d2 = Salvo.spreadFor(d);
        return blockPos.offset(Salvo.offset(randomSource, d2), 0, Salvo.offset(randomSource, d2));
    }

    private static int offset(RandomSource randomSource, double d) {
        return (int)Math.round(Mth.clamp((double)(randomSource.nextGaussian() * d * 0.5), (double)(-d), (double)d));
    }

    private Salvo() {
    }
}

