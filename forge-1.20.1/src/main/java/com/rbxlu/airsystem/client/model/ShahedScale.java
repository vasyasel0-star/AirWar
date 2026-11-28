/*
 * Decompiled with CFR 0.152.
 */
package com.rbxlu.airsystem.client.model;

public final class ShahedScale {
    private ShahedScale() {
    }

    public static float of(String string) {
        switch (string) {
            case "shahed_107": {
                return 0.57f;
            }
            case "shahed_101": {
                return 0.688f;
            }
            case "shahed_131": {
                return 0.806f;
            }
            case "shahed_136": {
                return 0.915f;
            }
            case "shahed_238": {
                return 0.92f;
            }
            case "vampire": {
                return 1.55f;
            }
        }
        return 1.0f;
    }
}

