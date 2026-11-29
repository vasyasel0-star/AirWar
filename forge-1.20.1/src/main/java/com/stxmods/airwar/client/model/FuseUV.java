/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 */
package com.stxmods.airwar.client.model;

import java.util.HashMap;
import net.minecraft.client.model.geom.builders.CubeListBuilder;

public final class FuseUV {
    static final HashMap<String, int[]> T = new HashMap();

    private FuseUV() {
    }

    public static CubeListBuilder add(CubeListBuilder cubeListBuilder, float f, float f2, float f3, float f4, float f5, float f6) {
        int[] nArray = T.get(Math.round(f4 * 100.0f) + "," + Math.round(f5 * 100.0f) + "," + Math.round(f6 * 100.0f));
        if (nArray != null) {
            cubeListBuilder.texOffs(nArray[0], nArray[1]);
        }
        cubeListBuilder.addBox(f, f2, f3, f4, f5, f6);
        if (nArray != null) {
            cubeListBuilder.texOffs(nArray[2], nArray[3]);
        }
        return cubeListBuilder;
    }

    static {
        T.put("528,528,2640", new int[]{0, 100, 48, 0});
        T.put("563,563,704", new int[]{67, 100, 48, 0});
        T.put("458,458,440", new int[]{96, 100, 48, 0});
        T.put("317,317,352", new int[]{117, 100, 48, 0});
        T.put("158,158,264", new int[]{134, 100, 0, 0});
        T.put("352,352,308", new int[]{146, 100, 0, 0});
        T.put("600,600,3000", new int[]{0, 100, 70, 0});
        T.put("640,640,800", new int[]{75, 100, 70, 0});
        T.put("520,520,500", new int[]{107, 100, 70, 0});
        T.put("360,360,400", new int[]{131, 100, 70, 0});
        T.put("180,180,300", new int[]{150, 100, 0, 0});
        T.put("400,400,350", new int[]{163, 100, 0, 0});
        T.put("660,660,3300", new int[]{0, 100, 70, 0});
        T.put("704,704,880", new int[]{83, 100, 70, 0});
        T.put("572,572,550", new int[]{118, 100, 70, 0});
        T.put("396,396,440", new int[]{144, 100, 70, 0});
        T.put("198,198,330", new int[]{164, 100, 0, 0});
        T.put("484,484,440", new int[]{178, 100, 0, 0});
        T.put("594,594,165", new int[]{200, 100, 0, 0});
        T.put("440,275,1100", new int[]{0, 144, 0, 0});
        T.put("450,450,2250", new int[]{0, 100, 36, 0});
        T.put("480,480,600", new int[]{57, 100, 36, 0});
        T.put("390,390,375", new int[]{82, 100, 36, 0});
        T.put("270,270,300", new int[]{101, 100, 36, 0});
        T.put("135,135,225", new int[]{116, 100, 0, 0});
        T.put("300,300,262", new int[]{127, 100, 0, 0});
        T.put("372,372,1860", new int[]{0, 100, 30, 0});
        T.put("397,397,496", new int[]{48, 100, 30, 0});
        T.put("322,322,310", new int[]{69, 100, 30, 0});
        T.put("223,223,248", new int[]{85, 100, 30, 0});
        T.put("112,112,186", new int[]{98, 100, 0, 0});
        T.put("248,248,217", new int[]{107, 100, 0, 0});
    }
}

