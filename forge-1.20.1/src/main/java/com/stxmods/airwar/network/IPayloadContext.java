/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.network;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

public final class IPayloadContext {
    private final NetworkEvent.Context ctx;

    public IPayloadContext(NetworkEvent.Context ctx) {
        this.ctx = ctx;
    }

    public void enqueueWork(Runnable task) {
        this.ctx.enqueueWork(task);
    }

    public Player player() {
        return this.ctx.getSender();
    }
}
