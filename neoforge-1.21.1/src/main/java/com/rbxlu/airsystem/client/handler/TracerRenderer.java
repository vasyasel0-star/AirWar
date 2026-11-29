/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.handler;

import com.stxmods.airwar.client.handler.TracerFix;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.joml.Matrix4f;

public final class TracerRenderer {
   private static final int LIFETIME = 5;
   private static final List<TracerRenderer.Tracer> TRACERS = new ArrayList<>();

   public static void add(Vec3 var0, Vec3 var1) {
      TRACERS.add(new TracerRenderer.Tracer(var0, var1));
      if (TRACERS.size() > 256) {
         TRACERS.remove(0);
      }
   }

   public static void tick() {
      Iterator var0 = TRACERS.iterator();

      while (var0.hasNext()) {
         if (++((TracerRenderer.Tracer)var0.next()).age > 5) {
            var0.remove();
         }
      }
   }

   public static void render(RenderLevelStageEvent var0) {
      if (!TRACERS.isEmpty() && var0.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS) {
         Minecraft var1 = Minecraft.getInstance();
         Vec3 var2 = var0.getCamera().getPosition();
         PoseStack var3 = var0.getPoseStack();
         BufferSource var4 = var1.renderBuffers().bufferSource();
         VertexConsumer var5 = var4.getBuffer(RenderType.lines());
         var3.pushPose();
         var3.translate(-var2.x, -var2.y, -var2.z);
         Matrix4f var6 = var3.last().pose();

         for (TracerRenderer.Tracer var8 : TRACERS) {
            float var9 = 1.0F - (float)var8.age / 5.0F;
            Vec3 var10 = TracerFix.end(var8.from, var8.to, var8.age).subtract(TracerFix.start(var8.from, var8.to, var8.age)).normalize();
            var5.addVertex(
                  var6,
                  (float)TracerFix.start(var8.from, var8.to, var8.age).x,
                  (float)TracerFix.start(var8.from, var8.to, var8.age).y,
                  (float)TracerFix.start(var8.from, var8.to, var8.age).z
               )
               .setColor(1.0F, 0.85F, 0.35F, var9)
               .setNormal((float)var10.x, (float)var10.y, (float)var10.z);
            var5.addVertex(
                  var6,
                  (float)TracerFix.end(var8.from, var8.to, var8.age).x,
                  (float)TracerFix.end(var8.from, var8.to, var8.age).y,
                  (float)TracerFix.end(var8.from, var8.to, var8.age).z
               )
               .setColor(1.0F, 0.45F, 0.1F, var9 * 0.6F)
               .setNormal((float)var10.x, (float)var10.y, (float)var10.z);
         }

         var3.popPose();
         var4.endBatch(RenderType.lines());
      }
   }

   public static void clear() {
      TRACERS.clear();
   }

   private TracerRenderer() {
   }

   private static final class Tracer {
      private final Vec3 from;
      private final Vec3 to;
      private int age;

      private Tracer(Vec3 var1, Vec3 var2) {
         this.from = var1;
         this.to = var2;
      }
   }
}
