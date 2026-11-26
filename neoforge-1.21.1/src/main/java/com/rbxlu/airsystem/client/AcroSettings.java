package com.rbxlu.airsystem.client;

final class AcroSettings {
   private AcroSettings() {
   }

   static void apply() {
      FreeLook.loadConfig();
      FreeLook.mouseSensitivity = AirSystemClientConfig.mouseSensitivity(FreeLook.mouseSensitivity);
   }
}
