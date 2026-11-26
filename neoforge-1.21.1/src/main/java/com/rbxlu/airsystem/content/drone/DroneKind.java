/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 */
package com.rbxlu.airsystem.content.drone;

import java.util.Locale;
import net.minecraft.resources.ResourceLocation;

public final class DroneKind
extends Enum<DroneKind> {
    public static final /* enum */ DroneKind SHAHED_131 = new DroneKind("shahed_131", Role.KAMIKAZE, 3.5f, 3.0f, 1.05f, 0.03f, 220, 3, 5.0f, false, 30, EngineSound.PISTON, 11839100);
    public static final /* enum */ DroneKind SHAHED_136 = new DroneKind("shahed_136", Role.KAMIKAZE, 4.2f, 3.0f, 1.2f, 0.028f, 240, 3, 6.5f, true, 35, EngineSound.PISTON, 9341810);
    public static final /* enum */ DroneKind SHAHED_238 = new DroneKind("shahed_238", Role.KAMIKAZE, 4.2f, 3.0f, 2.6f, 0.022f, 300, 3, 7.0f, true, 40, EngineSound.JET, 3948356);
    public static final /* enum */ DroneKind ORLAN_10 = new DroneKind("orlan_10", Role.RECON, 2.0f, 3.1f, 0.95f, 0.045f, 260, 3, 0.0f, false, 0, EngineSound.PISTON, 0xDCDCD2);
    public static final /* enum */ DroneKind ORLAN_30 = new DroneKind("orlan_30", Role.RECON, 2.4f, 3.4f, 1.05f, 0.045f, 300, 3, 0.0f, false, 0, EngineSound.PISTON, 13158590);
    public static final /* enum */ DroneKind ELERON_3 = new DroneKind("eleron_3", Role.RECON, 1.4f, 2.2f, 0.9f, 0.055f, 200, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 7240282);
    public static final /* enum */ DroneKind ZALA_421_16E = new DroneKind("zala_421_16e", Role.RECON, 1.8f, 2.8f, 0.95f, 0.05f, 240, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 14737624);
    public static final /* enum */ DroneKind ZALA_421_08 = new DroneKind("zala_421_08", Role.RECON, 1.0f, 1.6f, 0.85f, 0.065f, 180, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 13816520);
    public static final /* enum */ DroneKind GRANAT_4 = new DroneKind("granat_4", Role.RECON, 2.2f, 3.2f, 1.0f, 0.045f, 280, 3, 0.0f, false, 0, EngineSound.PISTON, 11054230);
    public static final /* enum */ DroneKind LANCET_1 = new DroneKind("lancet_1", Role.KAMIKAZE, 1.1f, 1.0f, 1.3f, 0.06f, 180, 3, 3.0f, false, 18, EngineSound.ELECTRIC, 5135172);
    public static final /* enum */ DroneKind LANCET_3 = new DroneKind("lancet_3", Role.KAMIKAZE, 1.6f, 1.4f, 1.4f, 0.058f, 200, 3, 4.0f, true, 24, EngineSound.ELECTRIC, 4476988);
    public static final /* enum */ DroneKind KUB_BLA = new DroneKind("kub_bla", Role.KAMIKAZE, 1.3f, 1.5f, 1.25f, 0.055f, 180, 3, 3.5f, false, 20, EngineSound.ELECTRIC, 5922642);
    public static final /* enum */ DroneKind ORION = new DroneKind("orion", Role.STRIKE, 5.0f, 8.0f, 1.1f, 0.035f, 300, 4, 0.0f, false, 0, EngineSound.PISTON, 11580580);
    public static final /* enum */ DroneKind S_70 = new DroneKind("s_70", Role.STRIKE, 7.0f, 9.0f, 2.8f, 0.025f, 320, 5, 0.0f, false, 0, EngineSound.JET, 3027512);
    public static final /* enum */ DroneKind LELEKA_100 = new DroneKind("leleka_100", Role.RECON, 1.6f, 2.0f, 0.95f, 0.055f, 220, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 12633268);
    public static final /* enum */ DroneKind SHARK = new DroneKind("shark", Role.RECON, 2.2f, 3.0f, 1.05f, 0.05f, 260, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 0xA6AA9A);
    public static final /* enum */ DroneKind PD_2 = new DroneKind("pd_2", Role.RECON, 2.6f, 3.6f, 1.0f, 0.045f, 280, 3, 0.0f, false, 0, EngineSound.PISTON, 0xD8D8D0);
    public static final /* enum */ DroneKind LIUTYI = new DroneKind("liutyi", Role.KAMIKAZE, 4.4f, 4.2f, 1.3f, 0.03f, 260, 3, 6.0f, true, 34, EngineSound.PISTON, 2764339);
    public static final /* enum */ DroneKind UJ_22 = new DroneKind("uj_22", Role.KAMIKAZE, 3.4f, 4.0f, 1.25f, 0.035f, 240, 3, 5.0f, false, 30, EngineSound.PISTON, 6054228);
    public static final /* enum */ DroneKind RAM_II = new DroneKind("ram_ii", Role.KAMIKAZE, 1.7f, 2.0f, 1.35f, 0.055f, 200, 3, 3.5f, true, 22, EngineSound.ELECTRIC, 7371362);
    public static final /* enum */ DroneKind SHAHED_101 = new DroneKind("shahed_101", Role.KAMIKAZE, 2.6f, 2.4f, 1.0f, 0.038f, 200, 3, 3.5f, false, 22, EngineSound.PISTON, 12629134);
    public static final /* enum */ DroneKind SHAHED_107 = new DroneKind("shahed_107", Role.KAMIKAZE, 2.2f, 2.0f, 0.95f, 0.042f, 190, 3, 3.0f, false, 20, EngineSound.PISTON, 12365962);
    public static final /* enum */ DroneKind SHAHED_129 = new DroneKind("shahed_129", Role.STRIKE, 6.0f, 9.0f, 1.15f, 0.032f, 300, 4, 0.0f, false, 0, EngineSound.PISTON, 13354932);
    public static final /* enum */ DroneKind BAYRAKTAR_TB2 = new DroneKind("bayraktar_tb2", Role.STRIKE, 5.0f, 8.5f, 1.2f, 0.034f, 300, 4, 0.0f, false, 0, EngineSound.PISTON, 15131868);
    public static final /* enum */ DroneKind BOBER = new DroneKind("bober", Role.KAMIKAZE, 2.6f, 3.0f, 1.25f, 0.05f, 220, 3, 4.0f, false, 24, EngineSound.PISTON, 7036741);
    public static final /* enum */ DroneKind FURIA = new DroneKind("furia", Role.RECON, 1.6f, 2.4f, 0.95f, 0.058f, 220, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 9213048);
    public static final /* enum */ DroneKind SUPERCAM_S350 = new DroneKind("supercam_s350", Role.RECON, 1.4f, 2.4f, 0.9f, 0.055f, 240, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 0xD6D6CC);
    public static final /* enum */ DroneKind FPV_7 = new DroneKind("fpv_7", Role.KAMIKAZE, 0.9f, 1.0f, 1.55f, 0.075f, 120, 1, 2.5f, false, 12, EngineSound.ELECTRIC, 4541010);
    public static final /* enum */ DroneKind FPV_10 = new DroneKind("fpv_10", Role.KAMIKAZE, 1.2f, 1.4f, 1.45f, 0.07f, 140, 1, 3.2f, false, 16, EngineSound.ELECTRIC, 5133147);
    public static final /* enum */ DroneKind FPV_SCOUT = new DroneKind("fpv_scout", Role.RECON, 0.8f, 0.9f, 1.3f, 0.08f, 120, 1, 0.0f, false, 0, EngineSound.ELECTRIC, 0x606770);
    public static final /* enum */ DroneKind VAMPIRE = new DroneKind("vampire", Role.STRIKE, 2.2f, 2.6f, 0.8f, 0.06f, 140, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 3817028);
    public static final /* enum */ DroneKind GERAN_2 = new DroneKind("geran_2", Role.KAMIKAZE, 4.2f, 3.0f, 1.25f, 0.028f, 240, 3, 7.5f, true, 40, EngineSound.PISTON, 2040100);
    public static final /* enum */ DroneKind GERAN_3 = new DroneKind("geran_3", Role.KAMIKAZE, 4.2f, 3.0f, 2.7f, 0.022f, 300, 3, 7.5f, true, 40, EngineSound.JET, 1776671);
    public static final /* enum */ DroneKind GARPIYA_A1 = new DroneKind("garpiya_a1", Role.KAMIKAZE, 4.0f, 2.9f, 1.2f, 0.028f, 240, 3, 6.0f, false, 35, EngineSound.PISTON, 5198678);
    public static final /* enum */ DroneKind GERBERA = new DroneKind("gerbera", Role.KAMIKAZE, 3.0f, 2.6f, 1.05f, 0.035f, 220, 3, 1.5f, false, 10, EngineSound.PISTON, 14210506);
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
    private static final /* synthetic */ DroneKind[] $VALUES;
    public static final /* enum */ DroneKind STRIZH = new DroneKind("strizh", Role.KAMIKAZE, 0.9f, 0.85f, 3.4f, 0.07f, 160, 1, 3.5f, false, 16, EngineSound.ELECTRIC, 0x202020);
    public static final /* enum */ DroneKind QUEEN_HORNET = new DroneKind("queen_hornet", Role.STRIKE, 1.2f, 1.4f, 1.45f, 0.07f, 140, 2, 0.0f, false, 16, EngineSound.ELECTRIC, 0x4A4A3A);
    public static final /* enum */ DroneKind CARGO = new DroneKind("cargo_drone", Role.RECON, 1.2f, 1.4f, 1.1f, 0.07f, 140, 3, 0.0f, false, 0, EngineSound.ELECTRIC, 7240568);
    public static final DroneKind PALIANYTSIA = new DroneKind("palianytsia", Role.KAMIKAZE, 2.3f, 2.3f, 2.0f, 0.04f, 240, 4, 5.0f, false, 28, EngineSound.JET, 9081241);

    public static DroneKind[] values() {
        return (DroneKind[])$VALUES.clone();
    }

    public static DroneKind valueOf(String string) {
        return Enum.valueOf(DroneKind.class, string);
    }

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

    public int getCoreHits() {
        return 9 - this.isMultirotor() * 7;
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
        return (switch (this.ordinal()) {
            case 13 -> 6;
            case 12, 22, 23 -> 4;
            case 30 -> 2;
            default -> 0;
        }) * 2;
    }

    public boolean canRecover() {
        return this.role.canRecover();
    }

    public Launch getLaunch() {
        if (droneKind == CARGO) {
            DroneKind droneKind = FPV_SCOUT;
        }
        if (droneKind == STRIZH) {
            return FPV_10.getLaunch();
        }
        if (droneKind.isMultirotor()) {
            return Launch.VERTICAL;
        }
        return switch (droneKind.ordinal()) {
            case 0, 1, 2, 31, 32, 33, 34 -> Launch.ROCKET;
            case 12, 13, 17, 18, 22, 23 -> Launch.RUNWAY;
            default -> Launch.CATAPULT;
        };
    }

    public Recovery getRecovery() {
        if (droneKind == CARGO) {
            DroneKind droneKind = FPV_SCOUT;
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
        return switch (droneKind.ordinal()) {
            case 12, 13, 22, 23 -> Recovery.RUNWAY;
            default -> Recovery.PARACHUTE;
        };
    }

    public float getApproachSpeed() {
        return Math.max(0.35f, this.cruiseSpeed * 0.5f);
    }

    public boolean isMultirotor() {
        if (droneKind == CARGO) {
            DroneKind droneKind = FPV_SCOUT;
        }
        if (droneKind == QUEEN_HORNET) {
            return FPV_10.isMultirotor();
        }
        if (droneKind == STRIZH) {
            return FPV_10.isMultirotor();
        }
        return switch (droneKind.ordinal()) {
            case 16, 27, 28, 29, 30 -> true;
            default -> false;
        };
    }

    public String getTranslationKey() {
        return "entity.airwar." + this.id;
    }

    public ResourceLocation texture() {
        return ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)("textures/entity/drone/" + this.id + ".png"));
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

    private static /* synthetic */ DroneKind[] $values() {
        return new DroneKind[]{SHAHED_131, SHAHED_136, SHAHED_238, ORLAN_10, ORLAN_30, ELERON_3, ZALA_421_16E, ZALA_421_08, GRANAT_4, LANCET_1, LANCET_3, KUB_BLA, ORION, S_70, LELEKA_100, SHARK, PD_2, LIUTYI, UJ_22, RAM_II, SHAHED_101, SHAHED_107, SHAHED_129, BAYRAKTAR_TB2, BOBER, FURIA, SUPERCAM_S350, FPV_7, FPV_10, FPV_SCOUT, VAMPIRE, GERAN_2, GERAN_3, GARPIYA_A1, GERBERA, STRIZH, QUEEN_HORNET, CARGO, PALIANYTSIA};
    }

    static {
        $VALUES = DroneKind.$values();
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

