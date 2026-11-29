/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 */
package com.stxmods.airwar.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public final class Shahed238Model {
    static final float FY = -4.0f;
    static final float S = 21.0f;
    static final int DARK_U = 0;
    static final int DARK_V = 0;
    static final int GOLD_U = 100;
    static final int GOLD_V = 0;
    static final int BLACK_U = 0;
    static final int BLACK_V = 12;
    static final int WING_U = 0;
    static final int WING_V = 40;
    static final int FIN_U = 0;
    static final int FIN_V = 110;
    static final float NOSE_END = -22.0f;
    static final float ZA = -9.0f;
    static final float XA = 10.5f;
    static final float NOSE_L = 18.0f;
    static final float NOSE_RW = 5.0f;

    private Shahed238Model() {
    }

    static float sm(float f) {
        f = Math.min(1.0f, Math.max(0.0f, f));
        return f * f * (3.0f - 2.0f * f);
    }

    static float noseR(float f) {
        float f2 = Math.min(1.0f, Math.max(0.0f, (f + 36.0f) / 14.0f));
        double d = 1.0 - Math.pow(1.0 - (double)f2, 2.2);
        return Math.max(0.35f, (float)(3.3 * Math.pow(d, 0.6)));
    }

    static float plan(float f) {
        if (f <= -36.0f) {
            return 0.35f;
        }
        if (f < -18.0f) {
            float f2 = (f + 36.0f) / 18.0f;
            return Math.max(0.35f, (float)(5.0 * Math.pow(f2, 0.85)));
        }
        float f3 = (f + 22.0f) * 21.0f / 26.0f;
        if (f >= -9.0f) {
            return f3;
        }
        float f4 = -18.0f;
        float f5 = -9.0f - f4;
        float f6 = (f - f4) / f5;
        float f7 = 0.2361111f;
        float f8 = 0.8076923f;
        float f9 = 2.0f * f6 * f6 * f6 - 3.0f * f6 * f6 + 1.0f;
        float f10 = f6 * f6 * f6 - 2.0f * f6 * f6 + f6;
        float f11 = -2.0f * f6 * f6 * f6 + 3.0f * f6 * f6;
        float f12 = f6 * f6 * f6 - f6 * f6;
        return f9 * 5.0f + f10 * f5 * f7 + f11 * 10.5f + f12 * f5 * f8;
    }

    static float planLead(float f) {
        float f2;
        for (f2 = -36.0f; f2 < -9.0f && Shahed238Model.plan(f2) < f; f2 += 0.1f) {
        }
        return f2;
    }

    static float halfW(float f) {
        if (f < -22.0f) {
            float f2 = Math.min(1.0f, Math.max(0.0f, (f + 36.0f) / 14.0f));
            return Shahed238Model.noseR(f) * (0.82f + 0.18f * f2);
        }
        if (f < -12.0f) {
            return 3.3f - 0.2f * Shahed238Model.sm((f + 22.0f) / 10.0f);
        }
        if (f < -4.0f) {
            return 3.1f - 0.6f * Shahed238Model.sm((f + 12.0f) / 8.0f);
        }
        return 2.5f - 0.9f * Shahed238Model.sm((f + 4.0f) / 16.0f);
    }

    static float up(float f) {
        if (f < -22.0f) {
            return 0.5f * Shahed238Model.noseR(f);
        }
        if (f < -4.0f) {
            return 1.65f - 0.15f * Shahed238Model.sm((f + 22.0f) / 18.0f);
        }
        return 1.5f - 0.3f * Shahed238Model.sm((f + 4.0f) / 16.0f);
    }

    static float down(float f) {
        if (f < -22.0f) {
            return 0.38f * Shahed238Model.noseR(f);
        }
        return 1.25f - 0.35f * Shahed238Model.sm((f + 22.0f) / 12.0f) - 0.05f * Shahed238Model.sm((f + 10.0f) / 22.0f);
    }

    static void fuselage(CubeListBuilder cubeListBuilder) {
        for (float f = -36.0f; f < 12.0f; f += 0.4f) {
            float f2 = f + 0.2f;
            float f3 = Shahed238Model.halfW(f2);
            float f4 = Shahed238Model.up(f2);
            float f5 = Shahed238Model.down(f2);
            int n = Math.max(3, (int)Math.ceil((f4 + f5) / 0.35f));
            float f6 = (f4 + f5) / (float)n;
            for (int i = 0; i < n; ++i) {
                boolean bl;
                float f7;
                float f8 = (f7 = -f4 + ((float)i + 0.5f) * f6) < 0.0f ? f4 : f5;
                float f9 = f7 / f8;
                float f10 = f3 * (float)Math.sqrt(Math.max(0.0f, 1.0f - f9 * f9));
                if (f10 < 0.05f) continue;
                float f11 = f2 + 0.5f * (f7 / 1.65f);
                boolean bl2 = bl = f11 >= -18.9f && f11 < -17.1f;
                if (bl) {
                    f10 += 0.03f;
                }
                cubeListBuilder.texOffs(bl ? 100 : 0, 0).addBox(-f10, -4.0f + f7 - f6 / 2.0f, f, 2.0f * f10, f6, 0.42f);
            }
        }
    }

    static float yc(float f) {
        return -7.3f + 2.4f * Shahed238Model.sm((f - 4.0f) / 9.0f);
    }

    static float nacR(float f) {
        float f2 = f < 0.0f ? 1.7f + 0.8f * Shahed238Model.sm((f + 4.0f) / 4.0f) : (f < 9.0f ? 2.5f : 2.5f - 0.6f * Shahed238Model.sm((f - 9.0f) / 4.0f));
        return f2 * 0.9f;
    }

    static void nacelle(CubeListBuilder cubeListBuilder) {
        float f;
        float f2;
        float f3;
        for (f3 = -8.0f; f3 < 10.0f; f3 += 0.5f) {
            float f4;
            if (f3 < -3.0f) {
                f2 = -5.6f - 1.7f * Shahed238Model.sm((f3 + 8.0f) / 5.0f);
                f4 = 1.5f + 0.1f * (f3 + 8.0f) / 5.0f;
            } else {
                f2 = Shahed238Model.yc(f3);
                f4 = 1.6f;
            }
            cubeListBuilder.texOffs(0, 0).addBox(-f4, f2, f3, 2.0f * f4, -4.4f - f2, 0.52f);
        }
        for (f3 = -4.0f; f3 < 13.0f; f3 += 0.5f) {
            f2 = Shahed238Model.nacR(f3 + 0.25f);
            boolean bl = f3 < -1.0f;
            boolean bl2 = f3 >= 11.0f;
            float f5 = bl2 ? 1.2f : f2 - 0.45f;
            int n = (int)Math.ceil(2.0f * f2 / 0.5f);
            float f6 = 2.0f * f2 / (float)n;
            for (int i = 0; i < n; ++i) {
                f = -f2 + ((float)i + 0.5f) * f6;
                float f7 = (float)Math.sqrt(Math.max(0.0f, f2 * f2 - f * f));
                if (f7 < 0.05f) continue;
                float f8 = Shahed238Model.yc(f3 + 0.25f) + f - f6 / 2.0f;
                if (bl && f > 0.3f) continue;
                if ((bl || bl2) && Math.abs(f) < f5) {
                    float f9 = (float)Math.sqrt(f5 * f5 - f * f);
                    if (f7 <= f9) continue;
                    cubeListBuilder.texOffs(0, 0).addBox(-f7, f8, f3, f7 - f9, f6, 0.52f);
                    cubeListBuilder.texOffs(0, 0).addBox(f9, f8, f3, f7 - f9, f6, 0.52f);
                    continue;
                }
                cubeListBuilder.texOffs(0, 0).addBox(-f7, f8, f3, 2.0f * f7, f6, 0.52f);
            }
        }
        float[] fArray = new float[]{-1.0f, 11.0f};
        float[] fArray2 = new float[]{1.9f, 1.2f};
        for (int i = 0; i < 2; ++i) {
            float f10 = fArray2[i];
            int n = 8;
            float f11 = 2.0f * f10 / (float)n;
            for (int j = 0; j < n; ++j) {
                float f12 = -f10 + ((float)j + 0.5f) * f11;
                f = (float)Math.sqrt(Math.max(0.0f, f10 * f10 - f12 * f12));
                if (f < 0.05f) continue;
                cubeListBuilder.texOffs(0, 12).addBox(-f, Shahed238Model.yc(fArray[i]) + (i == 1 ? 0.3f : 0.0f) + f12 - f11 / 2.0f, fArray[i], 2.0f * f, f11, 0.4f);
            }
        }
    }

    static void wing(CubeListBuilder cubeListBuilder) {
        float[] fArray = new float[]{4.5f, 8.0f, 11.5f, 15.0f, 18.0f};
        for (int i = -84; i < 84; ++i) {
            float f = ((float)i + 0.5f) * 0.25f;
            float f2 = Math.abs(f);
            float f3 = f2 / 21.0f;
            float f4 = -22.0f + 26.0f * f3;
            float f5 = 11.0f - 1.5f * f3;
            float f6 = 1.5f - 0.9f * f3;
            if (f3 > 0.9f) {
                f6 -= 0.35f * Shahed238Model.sm((f3 - 0.9f) / 0.1f);
            }
            float f7 = -4.0f - f6 / 2.0f;
            if (f2 >= 10.5f) {
                cubeListBuilder.texOffs(0, 40).addBox(f - 0.126f, f7, f4, 0.252f, f6, f5 - f4);
            } else {
                float f8;
                for (float f9 = f8 = Shahed238Model.planLead(f2); f9 < -9.0f; f9 += 0.5f) {
                    float f10 = f9 + 0.25f;
                    float f11 = f6 * (0.3f + 0.7f * Shahed238Model.sm((f10 + 34.0f) / 25.0f));
                    boolean bl = f10 >= -18.9f && f10 < -17.1f;
                    float f12 = Math.min(0.5f, -9.0f - f9);
                    cubeListBuilder.texOffs(bl ? 100 : 0, bl ? 0 : 40).addBox(f - 0.126f, -4.0f - f11 / 2.0f - (bl ? 0.03f : 0.0f), f9, 0.252f, f11 + (bl ? 0.06f : 0.0f), f12 + 0.02f);
                }
                cubeListBuilder.texOffs(0, 40).addBox(f - 0.126f, f7, -9.0f, 0.252f, f6, f5 + 9.0f);
            }
            for (float f11 : fArray) {
                if (!(Math.abs(f2 - f11) < 0.2f)) continue;
                cubeListBuilder.texOffs(100, 0).addBox(f - 0.126f, f7 - 0.03f, f5 - 7.0f, 0.252f, 0.06f, 5.0f);
            }
        }
    }

    static CubeListBuilder winglet() {
        return CubeListBuilder.create().texOffs(0, 110).addBox(-0.3f, -4.5f, 3.7f, 0.6f, 6.0f, 5.8f);
    }

    public static LayerDefinition create() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        CubeListBuilder cubeListBuilder = CubeListBuilder.create();
        Shahed238Model.fuselage(cubeListBuilder);
        Shahed238Model.wing(cubeListBuilder);
        Shahed238Model.nacelle(cubeListBuilder);
        PartDefinition partDefinition2 = partDefinition.addOrReplaceChild("body", cubeListBuilder, PartPose.offset((float)0.0f, (float)-3.0f, (float)0.0f));
        partDefinition2.addOrReplaceChild("wl", Shahed238Model.winglet(), PartPose.offsetAndRotation((float)-21.0f, (float)-4.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)-0.1f));
        partDefinition2.addOrReplaceChild("wr", Shahed238Model.winglet(), PartPose.offsetAndRotation((float)21.0f, (float)-4.0f, (float)0.0f, (float)0.0f, (float)0.0f, (float)0.1f));
        return LayerDefinition.create((MeshDefinition)meshDefinition, (int)512, (int)512);
    }
}

