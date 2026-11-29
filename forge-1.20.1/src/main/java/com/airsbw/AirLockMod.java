/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.fml.ModList
 */
package com.airsbw;

import com.airsbw.AirLock;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;

public class AirLockMod {
    public AirLockMod(IEventBus iEventBus) {
        if (ModList.get().isLoaded("airwar")) {
            AirLock.register();
        }
    }
}

