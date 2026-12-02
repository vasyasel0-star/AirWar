/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.manual;

import net.minecraft.client.Minecraft;

public final class ManualClient {
   private ManualClient() {
   }

   public static void open() {
      Minecraft.getInstance().setScreen(new ManualScreen());
   }
}
