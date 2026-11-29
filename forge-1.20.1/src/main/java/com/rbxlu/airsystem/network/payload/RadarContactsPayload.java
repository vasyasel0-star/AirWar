/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.network.payload;

import com.rbxlu.airsystem.content.radar.RadarContact;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record RadarContactsPayload(BlockPos origin, int range, int stations, List<RadarContact> contacts) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.origin);
        buf.writeVarInt(this.range);
        buf.writeVarInt(this.stations);
        buf.writeVarInt(this.contacts.size());
        for (RadarContact c : this.contacts) {
            c.encode(buf);
        }
    }

    public static RadarContactsPayload decode(FriendlyByteBuf buf) {
        BlockPos origin = buf.readBlockPos();
        int range = buf.readVarInt();
        int stations = buf.readVarInt();
        int count = buf.readVarInt();
        List<RadarContact> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(RadarContact.decode(buf));
        }
        return new RadarContactsPayload(origin, range, stations, list);
    }
}
