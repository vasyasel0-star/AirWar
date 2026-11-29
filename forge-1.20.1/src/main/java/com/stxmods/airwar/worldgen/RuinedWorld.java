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
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.npc.Villager
 *  net.minecraft.world.level.ChunkPos
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.dimension.DimensionType
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraftforge.event.level.ChunkEvent$Load
 */
package com.stxmods.airwar.worldgen;

import com.stxmods.airwar.worldgen.Settlement;
import com.stxmods.airwar.worldgen.SettlementBuilder;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.level.ChunkEvent;

public final class RuinedWorld {
    private static final ResourceKey<DimensionType> RUINED_OVERWORLD = ResourceKey.create((ResourceKey)Registries.DIMENSION_TYPE, (ResourceLocation)new ResourceLocation((String)"airwar", (String)"ruined_overworld"));

    public static boolean isRuined(Level level) {
        return level.dimensionTypeRegistration().is(RUINED_OVERWORLD);
    }

    public static void onChunkLoad(ChunkEvent.Load load) {
        ServerLevel serverLevel;
        LevelAccessor levelAccessor;
        if (!(load.isNewChunk() && (levelAccessor = load.getLevel()) instanceof ServerLevel && RuinedWorld.isRuined((Level)(serverLevel = (ServerLevel)levelAccessor)))) {
            return;
        }
        net.minecraft.world.level.chunk.ChunkAccess chunkAccess = load.getChunk();
        Settlement settlement = Settlement.covering(serverLevel.getSeed(), chunkAccess.getPos());
        if (settlement != null) {
            RuinedWorld.raise(serverLevel, settlement, chunkAccess.getPos());
        }
    }

    private static void raise(ServerLevel serverLevel, Settlement settlement, ChunkPos chunkPos) {
        RandomSource randomSource = settlement.plotRandom(chunkPos);
        if (randomSource.nextFloat() < 0.22f && !settlement.isCentre(chunkPos)) {
            return;
        }
        int n = 7 + randomSource.nextInt(5);
        int n2 = 7 + randomSource.nextInt(5);
        int n3 = settlement.kind() == Settlement.Kind.CITY ? 1 + randomSource.nextInt(3) : 1 + randomSource.nextInt(2);
        BlockPos blockPos = chunkPos.getWorldPosition().offset(2 + randomSource.nextInt(Math.max(1, 13 - n)), 0, 2 + randomSource.nextInt(Math.max(1, 13 - n2)));
        int n4 = serverLevel.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX() + n / 2, blockPos.getZ() + n2 / 2);
        SettlementBuilder.house(serverLevel, blockPos.atY(n4 - 1), n, n2, n3, settlement.ruin(), randomSource);
        if (settlement.intact()) {
            RuinedWorld.populate(serverLevel, blockPos.offset(n / 2, 0, n2 / 2), randomSource);
        }
    }

    private static void populate(ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        int n = 1 + randomSource.nextInt(2);
        for (int i = 0; i < n; ++i) {
            BlockPos blockPos2 = RuinedWorld.surface(serverLevel, blockPos.offset(randomSource.nextInt(7) - 3, 0, randomSource.nextInt(7) - 3));
            Villager villager = (Villager)EntityType.VILLAGER.create((Level)serverLevel);
            if (villager == null) {
                return;
            }
            villager.moveTo((double)blockPos2.getX() + 0.5, (double)blockPos2.getY(), (double)blockPos2.getZ() + 0.5, randomSource.nextFloat() * 360.0f, 0.0f);
            villager.setPersistenceRequired();
            serverLevel.addFreshEntity((Entity)villager);
        }
    }

    private static BlockPos surface(ServerLevel serverLevel, BlockPos blockPos) {
        return new BlockPos(blockPos.getX(), serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()), blockPos.getZ());
    }

    @Nullable
    public static Settlement settlementAt(ServerLevel serverLevel, BlockPos blockPos) {
        return RuinedWorld.isRuined((Level)serverLevel) ? Settlement.covering(serverLevel.getSeed(), new ChunkPos(blockPos)) : null;
    }

    private RuinedWorld() {
    }
}

