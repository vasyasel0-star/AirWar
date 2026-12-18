/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

public final class ShahedScale {
   private ShahedScale() {
   }

   public static float of(String var0) {
      switch (var0) {
         case "shahed_107":
            return 1.0F; // own mesh model, baked at final size (tools/build_mesh.py)
         case "shahed_101":
            return 0.85f;
         case "shahed_131":
            return 0.806F;
         case "shahed_136":
            return 0.915F;
         case "shahed_238":
            return 1.0F;
         case "orion": {
             return 1.25f;
         }
         case "palianytsia":
            return 1.53f; // box model is ~2.29 blocks long, drawn 3.5 blocks
         case "vampire":
            return 1.0f; // own mesh model (meshes/vampire.mesh), baked at final size
         default:
            return 1.0F;
      }
   }
}
