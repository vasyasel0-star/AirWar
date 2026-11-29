/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.util;

import java.util.HashMap;
import java.util.Map;

public final class Srg {
    private static final Map<String, String> M = new HashMap<String, String>();
    private static final boolean DEV;

    private Srg() {
    }

    public static String m(String string) {
        if (DEV || string == null) {
            return string;
        }
        String string2 = M.get(string);
        return string2 != null ? string2 : string;
    }

    static {
        boolean bl = false;
        try {
            Class<?> clazz = Class.forName("net.minecraft.client.Minecraft");
            clazz.getMethod("getInstance", new Class[0]);
            bl = true;
        }
        catch (Throwable throwable) {
            bl = false;
        }
        DEV = bl;
        M.put("getInstance", "m_91087_");
        M.put("options", "f_91066_");
        M.put("player", "f_91074_");
        M.put("screen", "f_91080_");
        M.put("gameRenderer", "f_91063_");
        M.put("getCameraType", "m_92176_");
        M.put("setCameraType", "m_92157_");
        M.put("isFirstPerson", "m_90612_");
        M.put("getX", "m_20185_");
        M.put("getY", "m_20186_");
        M.put("getZ", "m_20189_");
        M.put("getXRot", "m_146909_");
        M.put("getYRot", "m_146908_");
        M.put("setXRot", "m_146926_");
        M.put("setYRot", "m_146922_");
        M.put("setPos", "m_6034_");
        M.put("getEyeHeight", "m_20192_");
        M.put("isSpectator", "m_5833_");
        M.put("isDeadOrDying", "m_21224_");
        M.put("getMaxHealth", "m_21233_");
        M.put("setHealth", "m_21153_");
        M.put("displayClientMessage", "m_5661_");
    }
}

