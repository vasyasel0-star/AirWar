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
import com.stxmods.airwar.client.FreeLook;

final class AcroSettings {
    private AcroSettings() {
    }

    static void apply() {
        FreeLook.loadConfig();
        FreeLook.mouseSensitivity = AirSystemClientConfig.mouseSensitivity(FreeLook.mouseSensitivity);
    }
}

