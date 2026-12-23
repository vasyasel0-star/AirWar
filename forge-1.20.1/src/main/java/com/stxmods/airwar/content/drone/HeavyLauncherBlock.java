/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.content.drone;

import net.minecraft.world.level.block.state.BlockBehaviour;

/** Long launch trailer. Works like {@link LauncherBlock}; required for the TU-141. */
public class HeavyLauncherBlock extends LauncherBlock {
    public HeavyLauncherBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }
}
