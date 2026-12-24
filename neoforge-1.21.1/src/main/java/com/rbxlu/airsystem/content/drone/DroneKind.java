/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.content.drone;

import java.util.Locale;
import net.minecraft.resources.ResourceLocation;

public enum DroneKind {
   SHAHED_131("shahed_131", DroneKind.Role.KAMIKAZE, 3.5F, 3.0F, 1.05F, 0.03F, 220, 3, 5.0F, false, 30, DroneKind.EngineSound.PISTON, 11839100),
   SHAHED_136("shahed_136", DroneKind.Role.KAMIKAZE, 4.2F, 3.0F, 1.2F, 0.028F, 240, 3, 6.5F, true, 35, DroneKind.EngineSound.PISTON, 9341810),
   SHAHED_238("shahed_238", DroneKind.Role.KAMIKAZE, 4.2F, 3.0F, 2.6F, 0.022F, 300, 3, 7.0F, true, 40, DroneKind.EngineSound.JET, 3948356),
   ORLAN_10("orlan_10", DroneKind.Role.RECON, 2.0F, 3.1F, 0.95F, 0.045F, 260, 3, 0.0F, false, 0, DroneKind.EngineSound.PISTON, 14474450),
   ORLAN_30("orlan_30", DroneKind.Role.RECON, 2.4F, 3.4F, 1.05F, 0.045F, 300, 3, 0.0F, false, 0, DroneKind.EngineSound.PISTON, 13158590),
   ELERON_3("eleron_3", DroneKind.Role.RECON, 1.4F, 2.2F, 0.9F, 0.055F, 200, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 7240282),
   ZALA_421_16E("zala_421_16e", DroneKind.Role.RECON, 1.8F, 2.8F, 0.95F, 0.05F, 240, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 14737624),
   ZALA_421_08("zala_421_08", DroneKind.Role.RECON, 1.0F, 1.6F, 0.85F, 0.065F, 180, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 13816520),
   GRANAT_4("granat_4", DroneKind.Role.RECON, 2.2F, 3.2F, 1.0F, 0.045F, 280, 3, 0.0F, false, 0, DroneKind.EngineSound.PISTON, 11054230),
   LANCET_1("lancet_1", DroneKind.Role.KAMIKAZE, 1.1F, 1.0F, 1.3F, 0.06F, 180, 3, 3.0F, false, 18, DroneKind.EngineSound.ELECTRIC, 5135172),
   LANCET_3("lancet_3", DroneKind.Role.KAMIKAZE, 1.6F, 1.4F, 1.4F, 0.058F, 200, 3, 4.0F, true, 24, DroneKind.EngineSound.ELECTRIC, 4476988),
   KUB_BLA("kub_bla", DroneKind.Role.KAMIKAZE, 1.3F, 1.5F, 1.25F, 0.055F, 180, 3, 3.5F, false, 20, DroneKind.EngineSound.ELECTRIC, 5922642),
   ORION("orion", DroneKind.Role.STRIKE, 5.3F, 8.5F, 1.1F, 0.035F, 300, 4, 0.0F, false, 0, DroneKind.EngineSound.PISTON, 11580580),
   S_70("s_70", DroneKind.Role.STRIKE, 7.0F, 9.0F, 2.8F, 0.025F, 320, 5, 0.0F, false, 0, DroneKind.EngineSound.JET, 3027512),
   LELEKA_100("leleka_100", DroneKind.Role.RECON, 1.6F, 2.0F, 0.95F, 0.055F, 220, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 12633268),
   SHARK("shark", DroneKind.Role.RECON, 2.2F, 3.0F, 1.05F, 0.05F, 260, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 10922650),
   LIUTYI("liutyi", DroneKind.Role.KAMIKAZE, 4.8f, 8.0f, 1.3F, 0.03F, 260, 3, 6.0F, true, 34, DroneKind.EngineSound.PISTON, 2764339),
   UJ_22("uj_22", DroneKind.Role.KAMIKAZE, 3.4F, 4.0F, 1.25F, 0.035F, 240, 3, 5.0F, false, 30, DroneKind.EngineSound.PISTON, 6054228),
   RAM_II("ram_ii", DroneKind.Role.KAMIKAZE, 1.7F, 2.0F, 1.35F, 0.055F, 200, 3, 3.5F, true, 22, DroneKind.EngineSound.ELECTRIC, 7371362),
   SHAHED_101("shahed_101", DroneKind.Role.KAMIKAZE, 1.9f, 1.7f, 1.0F, 0.038F, 200, 3, 3.5F, false, 22, DroneKind.EngineSound.PISTON, 12629134),
   SHAHED_107("shahed_107", DroneKind.Role.KAMIKAZE, 2.2F, 2.0F, 0.95F, 0.042F, 190, 3, 3.0F, false, 20, DroneKind.EngineSound.PISTON, 12365962),
   SHAHED_129("shahed_129", DroneKind.Role.STRIKE, 6.0F, 9.0F, 1.15F, 0.032F, 300, 4, 0.0F, false, 0, DroneKind.EngineSound.PISTON, 13354932),
   BAYRAKTAR_TB2("bayraktar_tb2", DroneKind.Role.STRIKE, 5.0F, 8.5F, 1.2F, 0.034F, 300, 4, 0.0F, false, 0, DroneKind.EngineSound.PISTON, 15131868),
   BOBER("bober", DroneKind.Role.KAMIKAZE, 2.6F, 3.0F, 1.25F, 0.05F, 220, 3, 4.0F, false, 24, DroneKind.EngineSound.PISTON, 7036741),
   FURIA("furia", DroneKind.Role.RECON, 1.6F, 2.4F, 0.95F, 0.058F, 220, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 9213048),
   SUPERCAM_S350("supercam_s350", DroneKind.Role.RECON, 1.4F, 2.4F, 0.9F, 0.055F, 240, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 14079692),
   FPV_7("fpv_7", DroneKind.Role.KAMIKAZE, 0.9F, 1.0F, 1.55F, 0.075F, 120, 1, 2.5F, false, 12, DroneKind.EngineSound.ELECTRIC, 4541010),
   FPV_10("fpv_10", DroneKind.Role.KAMIKAZE, 1.2F, 1.4F, 1.45F, 0.07F, 140, 1, 3.2F, false, 16, DroneKind.EngineSound.ELECTRIC, 5133147),
   FPV_SCOUT("fpv_scout", DroneKind.Role.RECON, 0.8F, 0.9F, 1.3F, 0.08F, 120, 1, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 6317936),
   VAMPIRE("vampire", DroneKind.Role.STRIKE, 2.2F, 2.6F, 0.8F, 0.06F, 140, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 3817028),
   GERAN_2("geran_2", DroneKind.Role.KAMIKAZE, 4.2F, 3.0F, 1.25F, 0.028F, 240, 3, 7.5F, true, 40, DroneKind.EngineSound.PISTON, 2040100),
   GERAN_3("geran_3", DroneKind.Role.KAMIKAZE, 4.2F, 3.0F, 2.7F, 0.022F, 300, 3, 7.5F, true, 40, DroneKind.EngineSound.JET, 1776671),
   GARPIYA_A1("garpiya_a1", DroneKind.Role.KAMIKAZE, 4.0F, 2.9F, 1.2F, 0.028F, 240, 3, 6.0F, false, 35, DroneKind.EngineSound.PISTON, 5198678),
   GERBERA("gerbera", DroneKind.Role.KAMIKAZE, 3.0F, 2.6F, 1.05F, 0.035F, 220, 3, 1.5F, false, 10, DroneKind.EngineSound.PISTON, 14210506),
   STRIZH("strizh", DroneKind.Role.KAMIKAZE, 0.9F, 0.85F, 3.4F, 0.07F, 160, 1, 3.5F, false, 16, DroneKind.EngineSound.ELECTRIC, 2105376),
   QUEEN_HORNET("queen_hornet", DroneKind.Role.STRIKE, 1.2F, 1.4F, 1.45F, 0.07F, 140, 2, 0.0F, false, 16, DroneKind.EngineSound.ELECTRIC, 4868666),
   CARGO("cargo_drone", DroneKind.Role.RECON, 1.2F, 1.4F, 1.1F, 0.07F, 140, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 7240568),
   PALIANYTSIA("palianytsia", DroneKind.Role.KAMIKAZE, 2.0F, 2.0F, 2.605F, 0.04F, 240, 4, 5.0F, false, 28, DroneKind.EngineSound.JET, 9081241),
   BABA_YAGA("baba_yaga", DroneKind.Role.RECON, 1.6F, 1.8F, 1.5F, 0.07F, 200, 3, 0.0F, false, 0, DroneKind.EngineSound.ELECTRIC, 7240568),
   GERAN_5("geran_5", DroneKind.Role.KAMIKAZE, 3.0F, 2.9F, 2.17F, 0.04F, 240, 4, 5.0F, false, 28, DroneKind.EngineSound.JET, 6316128),
    MOLNIYA("molniya", DroneKind.Role.KAMIKAZE, 2.1f, 2.1f, 1.15f, 0.045f, 180, 3, 3.5f, false, 20, DroneKind.EngineSound.ELECTRIC, 0xAAADAE),
    TU_141("tu_141", DroneKind.Role.RECON, 8.0f, 2.2f, 2.6f, 0.022f, 320, 5, 0.0f, false, 0, DroneKind.EngineSound.JET, 0xC4CACC),
    FP_5("fp_5", Role.KAMIKAZE, 8.0f, 4.0f, 2.6f, 0.022f, 320, 5, 10.0f, true, 50, EngineSound.JET, 0x42454A),
    TB_01("tb_01", Role.KAMIKAZE, 4.4f, 4.2f, 1.3f, 0.03f, 260, 3, 6.0f, true, 34, EngineSound.PISTON, 2764339);
   private final String id;
   private final DroneKind.Role role;
   private final float length;
   private final float wingspan;
   private final float cruiseSpeed;
   private final float turnRate;
   private final int ceiling;
   private final int coreHits;
   private final float warheadPower;
   private final boolean incendiary;
   private final int windowBreakRadius;
   private final DroneKind.EngineSound engineSound;
   private final int tintColor;

   private DroneKind(
      String var3,
      DroneKind.Role var4,
      float var5,
      float var6,
      float var7,
      float var8,
      int var9,
      int var10,
      float var11,
      boolean var12,
      int var13,
      DroneKind.EngineSound var14,
      int var15
   ) {
      this.id = var3;
      this.role = var4;
      this.length = var5;
      this.wingspan = var6;
      this.cruiseSpeed = var7;
      this.turnRate = var8;
      this.ceiling = var9;
      this.coreHits = var10;
      this.warheadPower = var11;
      this.incendiary = var12;
      this.windowBreakRadius = var13;
      this.engineSound = var14;
      this.tintColor = var15;
   }

   public String getId() {
      return this.id;
   }

   public DroneKind.Role getRole() {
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

   public DroneKind.EngineSound getEngineSound() {
      return this.engineSound;
   }

   public int getTintColor() {
      return this.tintColor;
   }

   public boolean hasWarhead() {
      return this.warheadPower > 0.0F;
   }

   public int getMunitions() {
      if (this == QUEEN_HORNET) {
         return 300;
      } else if (this == STRIZH) {
         return FPV_10.getMunitions();
      } else {
         return switch (this) {
            case ORION, SHAHED_129, BAYRAKTAR_TB2 -> 4;
            case S_70 -> 6;
            case VAMPIRE -> 2;
            case BABA_YAGA -> 3;
            default -> 0;
         } * 2;
      }
   }

   public boolean canRecover() {
      return this.role.canRecover() || this == BOBER || this == UJ_22 || this == LIUTYI || this == TB_01;
   }

   public DroneKind.Launch getLaunch() {
      DroneKind target = isCargo(this) ? FPV_SCOUT : this;

      if (target == STRIZH) {
         return FPV_10.getLaunch();
      } else if (target.isMultirotor()) {
         return DroneKind.Launch.VERTICAL;
      } else {
         return switch (target) {
            case SHAHED_131, SHAHED_136, SHAHED_238, GERAN_2, GERAN_3, GARPIYA_A1, GERBERA -> DroneKind.Launch.ROCKET;
            default -> DroneKind.Launch.CATAPULT;
            case ORION, S_70, LIUTYI, TB_01, UJ_22, SHAHED_129, BAYRAKTAR_TB2, BOBER -> DroneKind.Launch.RUNWAY;
         };
      }
   }

   public DroneKind.Recovery getRecovery() {
      DroneKind target = isCargo(this) ? FPV_SCOUT : this;

      if (target == STRIZH) {
         return FPV_10.getRecovery();
      } else if (!target.canRecover()) {
         return DroneKind.Recovery.NONE;
      } else if (target.isMultirotor()) {
         return DroneKind.Recovery.VERTICAL;
      } else {
         return switch (target) {
            case ORION, S_70, LIUTYI, TB_01, SHAHED_129, BAYRAKTAR_TB2, BOBER, UJ_22 -> DroneKind.Recovery.RUNWAY;
            default -> DroneKind.Recovery.PARACHUTE;
         };
      }
   }

   public float getApproachSpeed() {
      return Math.max(0.35F, this.cruiseSpeed * 0.5F);
   }

   public boolean isMultirotor() {
      DroneKind target = isCargo(this) ? FPV_SCOUT : this;

      if (target == QUEEN_HORNET || target == STRIZH) {
         return FPV_10.isMultirotor();
      } else {
         return switch (target) {
            case FPV_7, FPV_10, FPV_SCOUT, VAMPIRE -> true;
            default -> false;
         };
      }
   }

   public String getTranslationKey() {
      return "entity.airwar." + this.id;
   }

   public ResourceLocation texture() {
      return ResourceLocation.fromNamespaceAndPath("airwar", "textures/entity/drone/" + this.id + ".png");
   }

   public static boolean isCargo(DroneKind kind) {

       return kind == CARGO || kind == BABA_YAGA;

   }


   public static DroneKind byId(String var0) {
      for (DroneKind var4 : values()) {
         if (var4.id.equals(var0)) {
            return var4;
         }
      }

      return SHAHED_136;
   }

   public static DroneKind byOrdinal(int var0) {
      DroneKind[] var1 = values();
      return var1[Math.floorMod(var0, var1.length)];
   }

   public String serialize() {
      return this.name().toLowerCase(Locale.ROOT);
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

   public static enum Role {
      RECON,
      KAMIKAZE,
      STRIKE;

      public boolean canRecover() {
         return this != KAMIKAZE;
      }
   }
}
