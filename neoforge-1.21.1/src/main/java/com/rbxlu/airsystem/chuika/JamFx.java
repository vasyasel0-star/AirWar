package com.rbxlu.airsystem.chuika;

import com.rbxlu.airsystem.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

public final class JamFx {
   private JamFx() {
   }

   private static boolean active(Object var0) throws Throwable {
      Field var1 = RC.getDeclaredField(var0.getClass(), "postEffect");
      Field var2 = RC.getDeclaredField(var0.getClass(), "effectActive");
      var1.setAccessible(true);
      var2.setAccessible(true);
      return var1.get(var0) != null && var2.getBoolean(var0);
   }

   public static boolean fx(boolean var0) {
      try {
         Object var1 = RC.getField(Minecraft.class, "gameRenderer").get(Minecraft.getInstance());
         Class var2 = Class.forName("net.minecraft.client.renderer.GameRenderer");
         if (var0) {
            Method var5 = RC.getDeclaredMethod(var2, "loadEffect", new Class[]{ResourceLocation.class});
            var5.setAccessible(true);
            var5.invoke(var1, ResourceLocation.fromNamespaceAndPath("airwar", "shaders/post/thermal.json"));
            if (active(var1)) {
               return true;
            }

            var5.invoke(var1, ResourceLocation.fromNamespaceAndPath("minecraft", "shaders/post/desaturate.json"));
            return active(var1);
         }

         Method var3 = RC.getDeclaredMethod(var2, "shutdownEffect", new Class[0]);
         var3.setAccessible(true);
         var3.invoke(var1);
      } catch (Throwable var4) {
         RC.log(var4);
      }

      return false;
   }
}
