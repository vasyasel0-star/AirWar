/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

final class AcroSettings {
   private AcroSettings() {
   }

   static void apply() {
      FreeLook.loadConfig();
      FreeLook.mouseSensitivity = AirSystemClientConfig.mouseSensitivity(FreeLook.mouseSensitivity);
   }
}
