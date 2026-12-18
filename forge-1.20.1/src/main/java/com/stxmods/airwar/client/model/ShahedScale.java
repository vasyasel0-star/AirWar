/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.client.model;

public final class ShahedScale {
    private ShahedScale() {
    }

    public static float of(String string) {
        switch (string) {
            case "shahed_107": {
                return 1.0f; // own mesh model, baked at final size (tools/build_mesh.py)
            }
            case "shahed_101": {
                return 0.85f;
            }
            case "shahed_131": {
                return 0.806f;
            }
            case "shahed_136": {
                return 0.915f;
            }
            case "shahed_238": {
                return 1.0f;
            }
            case "orion": {
                return 1.25f;
            }
            case "palianytsia": {
                return 1.53f; // box model is ~2.29 blocks long, drawn 3.5 blocks
            }
            case "vampire": {
                return 1.0f; // own mesh model (meshes/vampire.mesh), baked at final size
            }
        }
        return 1.0f;
    }
}

