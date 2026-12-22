/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.ui;

import net.minecraft.client.Minecraft;

/** Picks the Russian or English text by the game language. */
public final class L {
   private L() {
   }

   public static String t(String ru, String en) {
      return Minecraft.getInstance().getLanguageManager().getSelected().startsWith("ru") ? ru : en;
   }
}
