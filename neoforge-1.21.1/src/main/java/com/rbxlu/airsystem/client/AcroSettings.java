/*
 * Decompiled with CFR 0.152.
 */
package com.rbxlu.airsystem.client;

import com.rbxlu.airsystem.client.AirSystemClientConfig;
import com.rbxlu.airsystem.client.FreeLook;

final class AcroSettings {
    private AcroSettings() {
    }

    static void apply() {
        FreeLook.loadConfig();
        FreeLook.mouseSensitivity = AirSystemClientConfig.mouseSensitivity(FreeLook.mouseSensitivity);
    }
}

