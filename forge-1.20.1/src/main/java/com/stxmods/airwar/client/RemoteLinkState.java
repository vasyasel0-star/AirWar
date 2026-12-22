/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

/**
 * Tracks transient screen states for the held 3D Remote Control mini-display:
 * - LINKED ("ПОДКЛЮЧЕНО") right after linking to a drone, then fades to black
 * - LOST ("ПОТЕРЯ СИГНАЛА" + static noise) when a drone crashes/disconnects, then fades out
 */
public final class RemoteLinkState {
    public enum Mode {
        IDLE,
        LINKED,
        LOST
    }

    private static Mode mode = Mode.IDLE;
    private static long startMs = 0L;
    private static long durationMs = 0L;
    private static String label = "";

    private RemoteLinkState() {
    }

    public static void onLinked(String droneName) {
        mode = Mode.LINKED;
        startMs = System.currentTimeMillis();
        durationMs = 2400L;
        label = droneName == null ? "" : droneName;
    }

    public static void onSignalLost() {
        mode = Mode.LOST;
        startMs = System.currentTimeMillis();
        durationMs = 3200L;
        label = "";
    }

    public static Mode mode() {
        if (mode == Mode.IDLE) {
            return Mode.IDLE;
        }
        long elapsed = System.currentTimeMillis() - startMs;
        if (elapsed >= durationMs) {
            mode = Mode.IDLE;
            return Mode.IDLE;
        }
        return mode;
    }

    public static float progress() {
        if (durationMs <= 0L) {
            return 1.0f;
        }
        return Math.min(1.0f, Math.max(0.0f, (float)(System.currentTimeMillis() - startMs) / (float)durationMs));
    }

    public static float fadeAlpha() {
        float p = progress();
        if (p < 0.72f) {
            return 1.0f;
        }
        return Math.max(0.0f, 1.0f - (p - 0.72f) / 0.28f);
    }

    public static String label() {
        return label;
    }
}
