/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.neoforged.bus.api.IEventBus
 *  net.neoforged.fml.ModList
 */
package com.airsbw;

import com.airsbw.AirLock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

public class AirLockMod {
    public AirLockMod(IEventBus iEventBus) {
        if (ModList.get().isLoaded("airwar")) {
            AirLock.register();
        }
    }
}

