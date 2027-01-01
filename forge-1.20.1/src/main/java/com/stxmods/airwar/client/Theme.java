package com.stxmods.airwar.client;

import java.awt.Color;

/** Interface colour chosen by the player. Dark backgrounds and red or amber warnings stay as they are. */
public final class Theme {
    private Theme() {
    }

    public static int tint(int argb) {
        int hue = Settings.accent;
        if (hue <= 0) return argb;
        float[] hsb = Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, null);
        boolean warning = hsb[1] > 0.4f && (hsb[0] < 0.19f || hsb[0] > 0.92f);
        if (hsb[2] < 0.45f || warning) return argb;
        int rgb = Color.HSBtoRGB(hue / 360f, Math.max(0.55f, hsb[1]), hsb[2]);
        return argb & 0xFF000000 | rgb & 0xFFFFFF;
    }
}
