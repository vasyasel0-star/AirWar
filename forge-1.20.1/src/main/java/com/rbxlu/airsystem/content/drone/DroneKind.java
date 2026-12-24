/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 */
package com.rbxlu.airsystem.content.drone;

import java.util.Locale;
import net.minecraft.resources.ResourceLocation;

public enum DroneKind {
    SHAHED_131("shahed_131", Role.KAMIKAZE, 3.5f, 3.0f, 1.05f, 0.03f, 220, 3, 5.0f, false, 30, EngineSound.PISTON, 11839100),
    SHAHED_136("shahed_136", Role.KAMIKAZE, 4.2f, 3.0f, 1.2f, 0.028f, 240, 3, 6.5f, true, 35, EngineSound.PISTON, 9341810),
    SHAHED_238("shahed_238", Role.KAMIKAZE, 4.2f, 3.0f, 2.6f, 0.022f, 300, 3, 7.0f, true, 40, EngineSound.JET, 3948356),
    ORLAN_10("orlan_10", Role.RECON, 2.0f, 3.1f, 0.95f, 0.045f, 260, 3, 0.0f, false, 0, EngineSound.PISTON, 0xDCDCD2),
    ORLAN_30("orlan_30", Role.RECON, 2.4f, 3.4f, 1.05f, 0.045f, 300, 3, 0.0f, false, 0, EngineSound.PISTON, 13158590),
    ELERON_3("eleron_3", Role.RECON, 1.4f, 2.2f, 0.9f, 0.055f, 200, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 7240282),
    ZALA_421_16E("zala_421_16e", Role.RECON, 1.8f, 2.8f, 0.95f, 0.05f, 240, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 14737624),
    ZALA_421_08("zala_421_08", Role.RECON, 1.0f, 1.6f, 0.85f, 0.065f, 180, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 13816520),
    GRANAT_4("granat_4", Role.RECON, 2.2f, 3.2f, 1.0f, 0.045f, 280, 3, 0.0f, false, 0, EngineSound.PISTON, 11054230),
    LANCET_1("lancet_1", Role.KAMIKAZE, 1.1f, 1.0f, 1.3f, 0.06f, 180, 3, 3.0f, false, 18, EngineSound.ELECTRIC, 5135172),
    LANCET_3("lancet_3", Role.KAMIKAZE, 1.6f, 1.4f, 1.4f, 0.058f, 200, 3, 4.0f, true, 24, EngineSound.ELECTRIC, 4476988),
    KUB_BLA("kub_bla", Role.KAMIKAZE, 1.3f, 1.5f, 1.25f, 0.055f, 180, 3, 3.5f, false, 20, EngineSound.ELECTRIC, 5922642),
    ORION("orion", Role.STRIKE, 5.3f, 8.5f, 1.1f, 0.035f, 300, 4, 0.0f, false, 0, EngineSound.PISTON, 11580580),
    S_70("s_70", Role.STRIKE, 7.0f, 9.0f, 2.8f, 0.025f, 320, 5, 0.0f, false, 0, EngineSound.JET, 3027512),
    LELEKA_100("leleka_100", Role.RECON, 1.6f, 2.0f, 0.95f, 0.055f, 220, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 12633268),
    SHARK("shark", Role.RECON, 2.2f, 3.0f, 1.05f, 0.05f, 260, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 0xA6AA9A),
    LIUTYI("liutyi", Role.KAMIKAZE, 4.8f, 8.0f, 1.3f, 0.03f, 260, 3, 6.0f, true, 34, EngineSound.PISTON, 2764339),
    UJ_22("uj_22", Role.KAMIKAZE, 3.4f, 4.0f, 1.25f, 0.035f, 240, 3, 5.0f, false, 30, EngineSound.PISTON, 6054228),
    RAM_II("ram_ii", Role.KAMIKAZE, 1.7f, 2.0f, 1.35f, 0.055f, 200, 3, 3.5f, true, 22, EngineSound.ELECTRIC, 7371362),
    SHAHED_101("shahed_101", Role.KAMIKAZE, 1.9f, 1.7f, 1.0f, 0.038f, 200, 3, 3.5f, false, 22, EngineSound.PISTON, 12629134),
    SHAHED_107("shahed_107", Role.KAMIKAZE, 2.2f, 2.0f, 0.95f, 0.042f, 190, 3, 3.0f, false, 20, EngineSound.PISTON, 12365962),
    SHAHED_129("shahed_129", Role.STRIKE, 6.0f, 9.0f, 1.15f, 0.032f, 300, 4, 0.0f, false, 0, EngineSound.PISTON, 13354932),
    BAYRAKTAR_TB2("bayraktar_tb2", Role.STRIKE, 5.0f, 8.5f, 1.2f, 0.034f, 300, 4, 0.0f, false, 0, EngineSound.PISTON, 15131868),
    BOBER("bober", Role.KAMIKAZE, 2.6f, 3.0f, 1.25f, 0.05f, 220, 3, 4.0f, false, 24, EngineSound.PISTON, 7036741),
    FURIA("furia", Role.RECON, 1.6f, 2.4f, 0.95f, 0.058f, 220, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 9213048),
    SUPERCAM_S350("supercam_s350", Role.RECON, 1.4f, 2.4f, 0.9f, 0.055f, 240, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 0xD6D6CC),
    FPV_7("fpv_7", Role.KAMIKAZE, 0.9f, 1.0f, 1.55f, 0.075f, 120, 1, 2.5f, false, 12, EngineSound.ELECTRIC, 4541010),
    FPV_10("fpv_10", Role.KAMIKAZE, 1.2f, 1.4f, 1.45f, 0.07f, 140, 1, 3.2f, false, 16, EngineSound.ELECTRIC, 5133147),
    FPV_SCOUT("fpv_scout", Role.RECON, 0.8f, 0.9f, 1.3f, 0.08f, 120, 1, 0.0f, false, 0, EngineSound.ELECTRIC, 0x606770),
    VAMPIRE("vampire", Role.STRIKE, 2.2f, 2.6f, 0.8f, 0.06f, 140, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 3817028),
    GERAN_2("geran_2", Role.KAMIKAZE, 4.2f, 3.0f, 1.25f, 0.028f, 240, 3, 7.5f, true, 40, EngineSound.PISTON, 2040100),
    GERAN_3("geran_3", Role.KAMIKAZE, 4.2f, 3.0f, 2.7f, 0.022f, 300, 3, 7.5f, true, 40, EngineSound.JET, 1776671),
    GARPIYA_A1("garpiya_a1", Role.KAMIKAZE, 4.0f, 2.9f, 1.2f, 0.028f, 240, 3, 6.0f, false, 35, EngineSound.PISTON, 5198678),
    GERBERA("gerbera", Role.KAMIKAZE, 3.0f, 2.6f, 1.05f, 0.035f, 220, 3, 1.5f, false, 10, EngineSound.PISTON, 14210506),
    STRIZH("strizh", Role.KAMIKAZE, 0.9f, 0.85f, 3.4f, 0.07f, 160, 1, 3.5f, false, 16, EngineSound.ELECTRIC, 0x202020),
    QUEEN_HORNET("queen_hornet", Role.STRIKE, 1.2f, 1.4f, 1.45f, 0.07f, 140, 2, 0.0f, false, 16, EngineSound.ELECTRIC, 0x4A4A3A),
    CARGO("cargo_drone", Role.RECON, 1.2f, 1.4f, 1.1f, 0.07f, 140, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 7240568),
    PALIANYTSIA("palianytsia", Role.KAMIKAZE, 2.0f, 2.0f, 2.605f, 0.04f, 240, 4, 5.0f, false, 28, EngineSound.JET, 9081241),
    BABA_YAGA("baba_yaga", Role.RECON, 1.6f, 1.8f, 1.5f, 0.07f, 200, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 7240568),
    GERAN_5("geran_5", Role.KAMIKAZE, 3.0f, 2.9f, 2.17f, 0.04f, 240, 4, 5.0f, false, 28, EngineSound.JET, 6316128),
    MOLNIYA("molniya", Role.KAMIKAZE, 2.1f, 2.1f, 1.15f, 0.045f, 180, 3, 3.5f, false, 20, EngineSound.ELECTRIC, 0xAAADAE),
    TU_141("tu_141", Role.RECON, 8.0f, 2.2f, 2.6f, 0.022f, 320, 5, 0.0f, false, 0, EngineSound.JET, 0xC4CACC),
    FP_5("fp_5", Role.KAMIKAZE, 8.0f, 4.0f, 2.6f, 0.022f, 320, 5, 10.0f, true, 50, EngineSound.JET, 0x42454A),
    TB_01("tb_01", Role.KAMIKAZE, 4.4f, 4.2f, 1.3f, 0.03f, 260, 3, 6.0f, true, 34, EngineSound.PISTON, 2764339);
    private final String id;
    private final Role role;
    private final float length;
    private final float wingspan;
    private final float cruiseSpeed;
    private final float turnRate;
    private final int ceiling;
    private final int coreHits;
    private final float warheadPower;
    private final boolean incendiary;
    private final int windowBreakRadius;
    private final EngineSound engineSound;
    private final int tintColor;

    private DroneKind(String string2, Role role, float f, float f2, float f3, float f4, int n2, int n3, float f5, boolean bl, int n4, EngineSound engineSound, int n5) {
        this.id = string2;
        this.role = role;
        this.length = f;
        this.wingspan = f2;
        this.cruiseSpeed = f3;
        this.turnRate = f4;
        this.ceiling = n2;
        this.coreHits = n3;
        this.warheadPower = f5;
        this.incendiary = bl;
        this.windowBreakRadius = n4;
        this.engineSound = engineSound;
        this.tintColor = n5;
    }

    public String getId() {
        return this.id;
    }

    public Role getRole() {
        return this.role;
    }

    public float getLength() {
        return this.length;
    }

    public float getWingspan() {
        return this.wingspan;
    }

    public float getCruiseSpeed() {
        return this.cruiseSpeed;
    }

    public float getTurnRate() {
        return this.turnRate;
    }

    public int getCeiling() {
        return this.ceiling;
    }

    /** large UAVs: 15 hits to shoot down and a slow, heavy fall animation */
    public boolean isHeavy() {
        return this == ORION || this == SHAHED_129 || this == S_70 || this == BAYRAKTAR_TB2 || this == LIUTYI || this == TB_01 || this == TU_141 || this == FP_5;
    }

    public int getCoreHits() {
        return this.isMultirotor() ? 2 : (this.isHeavy() ? 15 : 9);
    }

    public float getWarheadPower() {
        return this.warheadPower;
    }

    public boolean isIncendiary() {
        return this.incendiary;
    }

    public int getWindowBreakRadius() {
        return this.windowBreakRadius;
    }

    public EngineSound getEngineSound() {
        return this.engineSound;
    }

    public int getTintColor() {
        return this.tintColor;
    }

    public boolean hasWarhead() {
        return this.warheadPower > 0.0f;
    }

    public int getMunitions() {
        if (this == QUEEN_HORNET) {
            return 300;
        }
        if (this == STRIZH) {
            return FPV_10.getMunitions();
        }
        return (switch (this) {
            case S_70 -> 6;
            case ORION, SHAHED_129, BAYRAKTAR_TB2 -> 4;
            case VAMPIRE -> 2;
            case BABA_YAGA -> 3;
            default -> 0;
        }) * 2;
    }

    public boolean canRecover() {
        return this.role.canRecover() || this == BOBER || this == UJ_22 || this == LIUTYI || this == TB_01;
    }

    public Launch getLaunch() {
        DroneKind droneKind = this;
        if (isCargo(droneKind)) {
            droneKind = FPV_SCOUT;
        }
        if (droneKind == STRIZH) {
            return FPV_10.getLaunch();
        }
        if (droneKind.isMultirotor()) {
            return Launch.VERTICAL;
        }
        return switch (droneKind) {
            case SHAHED_131, SHAHED_136, SHAHED_238, GERAN_2, GERAN_3, GARPIYA_A1, GERBERA -> Launch.ROCKET;
            case ORION, S_70, LIUTYI, TB_01, UJ_22, SHAHED_129, BAYRAKTAR_TB2, BOBER -> Launch.RUNWAY;
            default -> Launch.CATAPULT;
        };
    }

    public Recovery getRecovery() {
        DroneKind droneKind = this;
        if (isCargo(droneKind)) {
            droneKind = FPV_SCOUT;
        }
        if (droneKind == STRIZH) {
            return FPV_10.getRecovery();
        }
        if (!droneKind.canRecover()) {
            return Recovery.NONE;
        }
        if (droneKind.isMultirotor()) {
            return Recovery.VERTICAL;
        }
        return switch (droneKind) {
            case ORION, S_70, LIUTYI, TB_01, SHAHED_129, BAYRAKTAR_TB2, BOBER, UJ_22 -> Recovery.RUNWAY;
            default -> Recovery.PARACHUTE;
        };
    }

    public float getApproachSpeed() {
        return Math.max(0.35f, this.cruiseSpeed * 0.5f);
    }

    public boolean isMultirotor() {
        DroneKind droneKind = this;
        if (isCargo(droneKind)) {
            droneKind = FPV_SCOUT;
        }
        if (droneKind == QUEEN_HORNET) {
            return FPV_10.isMultirotor();
        }
        if (droneKind == STRIZH) {
            return FPV_10.isMultirotor();
        }
        return switch (droneKind) {
            case FPV_7, FPV_10, FPV_SCOUT, VAMPIRE -> true;
            default -> false;
        };
    }

    public String getTranslationKey() {
        return "entity.airwar." + this.id;
    }

    public ResourceLocation texture() {
        return new ResourceLocation((String)"airwar", (String)("textures/entity/drone/" + this.id + ".png"));
    }

    public static boolean isCargo(DroneKind kind) {

        return kind == CARGO || kind == BABA_YAGA;

    }


    public static DroneKind byId(String string) {
        for (DroneKind droneKind : DroneKind.values()) {
            if (!droneKind.id.equals(string)) continue;
            return droneKind;
        }
        return SHAHED_136;
    }

    public static DroneKind byOrdinal(int n) {
        DroneKind[] droneKindArray = DroneKind.values();
        return droneKindArray[Math.floorMod(n, droneKindArray.length)];
    }

    public String serialize() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public static enum Role {
        RECON,
        KAMIKAZE,
        STRIKE;


        public boolean canRecover() {
            return this != KAMIKAZE;
        }
    }

    public static enum EngineSound {
        PISTON,
        JET,
        ELECTRIC;

    }

    public static enum Launch {
        ROCKET,
        CATAPULT,
        RUNWAY,
        VERTICAL;

    }

    public static enum Recovery {
        NONE,
        PARACHUTE,
        RUNWAY,
        VERTICAL;

    }
}

