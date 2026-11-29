/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.AirSystemClientConfig;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.stxmods.airwar.content.drone.QuadSpec;

public final class KeyboardAcroClient {
    private KeyboardAcroClient() {
    }

    public static int tag(int n, ClientDroneStore.ClientDrone clientDrone) {
        try {
            if ((n & 0xC0000000) != 0 || (n & 0x300) != 0) {
                return n;
            }
            if ((n & 0x3FF) == 0) {
                return n;
            }
            if (clientDrone == null || QuadSpec.of(clientDrone.kind()) == null) {
                return n;
            }
            int n2 = Math.round(AirSystemClientConfig.keyboardAcro() * 100.0f);
            if (n2 < 10 || n2 > 300 || n2 == 100) {
                return n;
            }
            return n & 0xFFF803FF | n2 << 10;
        }
        catch (Throwable throwable) {
            return n;
        }
    }
}

