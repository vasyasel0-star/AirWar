/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.rbxlu.airsystem.client.model;

import com.stxmods.airwar.client.model.BabaYagaModel;
import com.stxmods.airwar.client.model.CargoModel;
import com.stxmods.airwar.client.model.CustomUavModels;
import com.stxmods.airwar.client.model.FpvModels;
import com.stxmods.airwar.client.model.FuseUV;
import com.stxmods.airwar.client.model.GarpiyaModel;
import com.stxmods.airwar.client.model.GeranModels;
import com.stxmods.airwar.client.model.HqModels;
import com.stxmods.airwar.client.model.LiutyiMesh;
import com.stxmods.airwar.client.model.NewUavModels;
import com.stxmods.airwar.client.model.PalianytsiaModel;
import com.stxmods.airwar.client.model.PlaneModels;
import com.stxmods.airwar.client.model.QueenHornetModel;
import com.stxmods.airwar.client.model.ScoutModel;
import com.stxmods.airwar.client.model.Shahed238Model;
import com.stxmods.airwar.client.model.SmoothFin;
import com.stxmods.airwar.client.model.StrizhModel;
import com.stxmods.airwar.client.model.VampireModel;
import com.stxmods.airwar.client.model.WheelSwap;

import com.rbxlu.airsystem.content.drone.DroneKind;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.joml.Vector3f;

public final class DroneLayers {
   public static LayerDefinition createShahed131() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         FuseUV.add(
            SmoothFin.add(
                  SmoothFin.add(
                        FuseUV.add(
                              FuseUV.add(
                                    FuseUV.add(
                                          FuseUV.add(
                                                FuseUV.add(CubeListBuilder.create().texOffs(48, 0), -2.64F, -5.8F, -14.08F, 5.28F, 5.28F, 26.4F).texOffs(48, 0),
                                                -2.816F,
                                                -5.976F,
                                                -21.12F,
                                                5.632F,
                                                5.632F,
                                                7.04F
                                             )
                                             .texOffs(48, 0),
                                          -2.288F,
                                          -5.448F,
                                          -25.52F,
                                          4.576F,
                                          4.576F,
                                          4.4F
                                       )
                                       .texOffs(48, 0),
                                    -1.584F,
                                    -4.744F,
                                    -29.04F,
                                    3.168F,
                                    3.168F,
                                    3.52F
                                 )
                                 .texOffs(0, 0),
                              -0.792F,
                              -3.9520001F,
                              -31.68F,
                              1.584F,
                              1.584F,
                              2.64F
                           )
                           .texOffs(48, 0)
                           .addBox(2.64F, -3.6F, -11.44F, 0.44F, 1.32F, 23.76F)
                           .texOffs(48, 0)
                           .addBox(-3.08F, -3.6F, -11.44F, 0.44F, 1.32F, 23.76F)
                           .texOffs(48, 0)
                           .addBox(3.08F, -3.6F, -10.7525F, 0.44F, 1.32F, 23.045F)
                           .texOffs(48, 0)
                           .addBox(-3.52F, -3.6F, -10.7525F, 0.44F, 1.32F, 23.045F)
                           .texOffs(48, 0)
                           .addBox(3.52F, -3.6F, -10.065F, 0.44F, 1.32F, 22.33F)
                           .texOffs(48, 0)
                           .addBox(-3.96F, -3.6F, -10.065F, 0.44F, 1.32F, 22.33F)
                           .texOffs(48, 0)
                           .addBox(3.96F, -3.6F, -9.3775F, 0.44F, 1.32F, 21.615F)
                           .texOffs(48, 0)
                           .addBox(-4.4F, -3.6F, -9.3775F, 0.44F, 1.32F, 21.615F)
                           .texOffs(48, 0)
                           .addBox(4.4F, -3.6F, -8.69F, 0.44F, 1.32F, 20.9F)
                           .texOffs(48, 0)
                           .addBox(-4.84F, -3.6F, -8.69F, 0.44F, 1.32F, 20.9F)
                           .texOffs(48, 0)
                           .addBox(4.84F, -3.6F, -8.0025F, 0.44F, 1.32F, 20.185F)
                           .texOffs(48, 0)
                           .addBox(-5.28F, -3.6F, -8.0025F, 0.44F, 1.32F, 20.185F)
                           .texOffs(48, 0)
                           .addBox(5.28F, -3.6F, -7.315F, 0.44F, 1.32F, 19.47F)
                           .texOffs(48, 0)
                           .addBox(-5.72F, -3.6F, -7.315F, 0.44F, 1.32F, 19.47F)
                           .texOffs(48, 0)
                           .addBox(5.72F, -3.6F, -6.6275F, 0.44F, 1.32F, 18.755F)
                           .texOffs(48, 0)
                           .addBox(-6.16F, -3.6F, -6.6275F, 0.44F, 1.32F, 18.755F)
                           .texOffs(48, 0)
                           .addBox(6.16F, -3.6F, -5.94F, 0.44F, 1.32F, 18.04F)
                           .texOffs(48, 0)
                           .addBox(-6.6F, -3.6F, -5.94F, 0.44F, 1.32F, 18.04F)
                           .texOffs(48, 0)
                           .addBox(6.6F, -3.6F, -5.2525F, 0.44F, 1.32F, 17.325F)
                           .texOffs(48, 0)
                           .addBox(-7.04F, -3.6F, -5.2525F, 0.44F, 1.32F, 17.325F)
                           .texOffs(48, 0)
                           .addBox(7.04F, -3.6F, -4.565F, 0.44F, 1.32F, 16.61F)
                           .texOffs(48, 0)
                           .addBox(-7.48F, -3.6F, -4.565F, 0.44F, 1.32F, 16.61F)
                           .texOffs(48, 0)
                           .addBox(7.48F, -3.6F, -3.8775F, 0.44F, 1.32F, 15.895F)
                           .texOffs(48, 0)
                           .addBox(-7.92F, -3.6F, -3.8775F, 0.44F, 1.32F, 15.895F)
                           .texOffs(48, 0)
                           .addBox(7.92F, -3.6F, -3.19F, 0.44F, 1.32F, 15.18F)
                           .texOffs(48, 0)
                           .addBox(-8.36F, -3.6F, -3.19F, 0.44F, 1.32F, 15.18F)
                           .texOffs(48, 0)
                           .addBox(8.36F, -3.6F, -2.5025F, 0.44F, 1.32F, 14.465F)
                           .texOffs(48, 0)
                           .addBox(-8.8F, -3.6F, -2.5025F, 0.44F, 1.32F, 14.465F)
                           .texOffs(48, 0)
                           .addBox(8.8F, -3.6F, -1.815F, 0.44F, 1.32F, 13.75F)
                           .texOffs(48, 0)
                           .addBox(-9.24F, -3.6F, -1.815F, 0.44F, 1.32F, 13.75F)
                           .texOffs(48, 0)
                           .addBox(9.24F, -3.6F, -1.1275F, 0.44F, 1.32F, 13.035F)
                           .texOffs(48, 0)
                           .addBox(-9.68F, -3.6F, -1.1275F, 0.44F, 1.32F, 13.035F)
                           .texOffs(48, 0)
                           .addBox(9.68F, -3.6F, -0.44F, 0.44F, 1.32F, 12.32F)
                           .texOffs(48, 0)
                           .addBox(-10.12F, -3.6F, -0.44F, 0.44F, 1.32F, 12.32F)
                           .texOffs(48, 0)
                           .addBox(10.12F, -3.6F, 0.2475F, 0.44F, 1.32F, 11.605F)
                           .texOffs(48, 0)
                           .addBox(-10.56F, -3.6F, 0.2475F, 0.44F, 1.32F, 11.605F)
                           .texOffs(48, 0)
                           .addBox(10.56F, -3.6F, 0.935F, 0.44F, 1.32F, 10.89F)
                           .texOffs(48, 0)
                           .addBox(-11.0F, -3.6F, 0.935F, 0.44F, 1.32F, 10.89F)
                           .texOffs(48, 0)
                           .addBox(11.0F, -3.6F, 1.6225F, 0.44F, 1.32F, 10.175F)
                           .texOffs(48, 0)
                           .addBox(-11.44F, -3.6F, 1.6225F, 0.44F, 1.32F, 10.175F)
                           .texOffs(48, 0)
                           .addBox(11.44F, -3.6F, 2.31F, 0.44F, 1.32F, 9.46F)
                           .texOffs(48, 0)
                           .addBox(-11.88F, -3.6F, 2.31F, 0.44F, 1.32F, 9.46F)
                           .texOffs(48, 0)
                           .addBox(11.88F, -3.6F, 2.9975F, 0.44F, 1.32F, 8.745F)
                           .texOffs(48, 0)
                           .addBox(-12.32F, -3.6F, 2.9975F, 0.44F, 1.32F, 8.745F)
                           .texOffs(48, 0)
                           .addBox(12.32F, -3.6F, 3.685F, 0.44F, 1.32F, 8.03F)
                           .texOffs(48, 0)
                           .addBox(-12.76F, -3.6F, 3.685F, 0.44F, 1.32F, 8.03F)
                           .texOffs(48, 0)
                           .addBox(12.76F, -3.6F, 4.3725F, 0.44F, 1.32F, 7.315F)
                           .texOffs(48, 0)
                           .addBox(-13.2F, -3.6F, 4.3725F, 0.44F, 1.32F, 7.315F)
                           .texOffs(48, 0)
                           .addBox(13.2F, -3.6F, 5.06F, 0.44F, 1.32F, 6.6F)
                           .texOffs(48, 0)
                           .addBox(-13.64F, -3.6F, 5.06F, 0.44F, 1.32F, 6.6F)
                           .texOffs(48, 0)
                           .addBox(13.64F, -3.6F, 5.7475F, 0.44F, 1.32F, 5.885F)
                           .texOffs(48, 0)
                           .addBox(-14.08F, -3.6F, 5.7475F, 0.44F, 1.32F, 5.885F)
                           .texOffs(48, 0)
                           .addBox(14.08F, -3.6F, 6.435F, 0.44F, 1.32F, 5.17F)
                           .texOffs(48, 0)
                           .addBox(-14.52F, -3.6F, 6.435F, 0.44F, 1.32F, 5.17F)
                           .texOffs(48, 0)
                           .addBox(14.52F, -3.6F, 7.1225F, 0.44F, 1.32F, 4.455F)
                           .texOffs(48, 0)
                           .addBox(-14.96F, -3.6F, 7.1225F, 0.44F, 1.32F, 4.455F)
                           .texOffs(48, 0)
                           .addBox(14.96F, -3.6F, 7.81F, 0.44F, 1.32F, 3.74F)
                           .texOffs(48, 0)
                           .addBox(-15.4F, -3.6F, 7.81F, 0.44F, 1.32F, 3.74F)
                           .texOffs(48, 0)
                           .addBox(15.4F, -3.6F, 8.4975F, 0.44F, 1.32F, 3.025F)
                           .texOffs(48, 0)
                           .addBox(-15.84F, -3.6F, 8.4975F, 0.44F, 1.32F, 3.025F)
                           .texOffs(48, 0)
                           .addBox(15.84F, -3.6F, 9.185F, 0.44F, 1.32F, 2.31F)
                           .texOffs(48, 0)
                           .addBox(-16.28F, -3.6F, 9.185F, 0.44F, 1.32F, 2.31F)
                           .texOffs(48, 0)
                           .addBox(16.28F, -3.6F, 9.8725F, 0.44F, 1.32F, 1.595F)
                           .texOffs(48, 0)
                           .addBox(-16.72F, -3.6F, 9.8725F, 0.44F, 1.32F, 1.595F)
                           .texOffs(0, 0),
                        16.192F,
                        -7.23F,
                        6.71F,
                        1.232F,
                        7.26F,
                        5.61F
                     )
                     .texOffs(0, 0),
                  -17.424F,
                  -7.23F,
                  6.71F,
                  1.232F,
                  7.26F,
                  5.61F
               )
               .texOffs(0, 0),
            -1.76F,
            -4.92F,
            12.32F,
            3.52F,
            3.52F,
            3.08F
         ),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(75, 138).addBox(-1.0F, -3.0F, 0.0F, 1.0F, 3.0F, 7.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(208, 138).addBox(-1.0F, -5.0F, 1.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(92, 138).addBox(-1.0F, -3.0F, 0.0F, 1.0F, 3.0F, 7.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(223, 138).addBox(-1.0F, -5.0F, 1.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(20, 159)
            .addBox(-4.0F, -1.0F, 0.0F, 8.0F, 2.0F, 1.0F)
            .texOffs(39, 159)
            .addBox(-8.0F, 0.0F, 0.0F, 16.0F, 1.0F, 1.0F)
            .texOffs(178, 151)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, -3.16F, 16.28F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createShahed136() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         FuseUV.add(
            SmoothFin.add(
                  SmoothFin.add(
                        FuseUV.add(
                              FuseUV.add(
                                    FuseUV.add(
                                          FuseUV.add(
                                                FuseUV.add(CubeListBuilder.create().texOffs(70, 0), -3.0F, -7.0F, -16.0F, 6.0F, 6.0F, 30.0F).texOffs(70, 0),
                                                -3.2F,
                                                -7.2F,
                                                -24.0F,
                                                6.4F,
                                                6.4F,
                                                8.0F
                                             )
                                             .texOffs(70, 0),
                                          -2.6F,
                                          -6.6000004F,
                                          -29.0F,
                                          5.2F,
                                          5.2F,
                                          5.0F
                                       )
                                       .texOffs(70, 0),
                                    -1.8F,
                                    -5.8F,
                                    -33.0F,
                                    3.6F,
                                    3.6F,
                                    4.0F
                                 )
                                 .texOffs(0, 0),
                              -0.9F,
                              -4.9F,
                              -36.0F,
                              1.8F,
                              1.8F,
                              3.0F
                           )
                           .texOffs(70, 0)
                           .addBox(3.0F, -4.5F, -13.0F, 0.5F, 1.5F, 27.0F)
                           .texOffs(70, 0)
                           .addBox(-3.5F, -4.5F, -13.0F, 0.5F, 1.5F, 27.0F)
                           .texOffs(70, 0)
                           .addBox(3.5F, -4.5F, -12.2188F, 0.5F, 1.5F, 26.1875F)
                           .texOffs(70, 0)
                           .addBox(-4.0F, -4.5F, -12.2188F, 0.5F, 1.5F, 26.1875F)
                           .texOffs(70, 0)
                           .addBox(4.0F, -4.5F, -11.4375F, 0.5F, 1.5F, 25.375F)
                           .texOffs(70, 0)
                           .addBox(-4.5F, -4.5F, -11.4375F, 0.5F, 1.5F, 25.375F)
                           .texOffs(70, 0)
                           .addBox(4.5F, -4.5F, -10.6562F, 0.5F, 1.5F, 24.5625F)
                           .texOffs(70, 0)
                           .addBox(-5.0F, -4.5F, -10.6562F, 0.5F, 1.5F, 24.5625F)
                           .texOffs(70, 0)
                           .addBox(5.0F, -4.5F, -9.875F, 0.5F, 1.5F, 23.75F)
                           .texOffs(70, 0)
                           .addBox(-5.5F, -4.5F, -9.875F, 0.5F, 1.5F, 23.75F)
                           .texOffs(70, 0)
                           .addBox(5.5F, -4.5F, -9.0938F, 0.5F, 1.5F, 22.9375F)
                           .texOffs(70, 0)
                           .addBox(-6.0F, -4.5F, -9.0938F, 0.5F, 1.5F, 22.9375F)
                           .texOffs(70, 0)
                           .addBox(6.0F, -4.5F, -8.3125F, 0.5F, 1.5F, 22.125F)
                           .texOffs(70, 0)
                           .addBox(-6.5F, -4.5F, -8.3125F, 0.5F, 1.5F, 22.125F)
                           .texOffs(70, 0)
                           .addBox(6.5F, -4.5F, -7.5312F, 0.5F, 1.5F, 21.3125F)
                           .texOffs(70, 0)
                           .addBox(-7.0F, -4.5F, -7.5312F, 0.5F, 1.5F, 21.3125F)
                           .texOffs(70, 0)
                           .addBox(7.0F, -4.5F, -6.75F, 0.5F, 1.5F, 20.5F)
                           .texOffs(70, 0)
                           .addBox(-7.5F, -4.5F, -6.75F, 0.5F, 1.5F, 20.5F)
                           .texOffs(70, 0)
                           .addBox(7.5F, -4.5F, -5.9688F, 0.5F, 1.5F, 19.6875F)
                           .texOffs(70, 0)
                           .addBox(-8.0F, -4.5F, -5.9688F, 0.5F, 1.5F, 19.6875F)
                           .texOffs(70, 0)
                           .addBox(8.0F, -4.5F, -5.1875F, 0.5F, 1.5F, 18.875F)
                           .texOffs(70, 0)
                           .addBox(-8.5F, -4.5F, -5.1875F, 0.5F, 1.5F, 18.875F)
                           .texOffs(70, 0)
                           .addBox(8.5F, -4.5F, -4.4062F, 0.5F, 1.5F, 18.0625F)
                           .texOffs(70, 0)
                           .addBox(-9.0F, -4.5F, -4.4062F, 0.5F, 1.5F, 18.0625F)
                           .texOffs(70, 0)
                           .addBox(9.0F, -4.5F, -3.625F, 0.5F, 1.5F, 17.25F)
                           .texOffs(70, 0)
                           .addBox(-9.5F, -4.5F, -3.625F, 0.5F, 1.5F, 17.25F)
                           .texOffs(70, 0)
                           .addBox(9.5F, -4.5F, -2.8438F, 0.5F, 1.5F, 16.4375F)
                           .texOffs(70, 0)
                           .addBox(-10.0F, -4.5F, -2.8438F, 0.5F, 1.5F, 16.4375F)
                           .texOffs(70, 0)
                           .addBox(10.0F, -4.5F, -2.0625F, 0.5F, 1.5F, 15.625F)
                           .texOffs(70, 0)
                           .addBox(-10.5F, -4.5F, -2.0625F, 0.5F, 1.5F, 15.625F)
                           .texOffs(70, 0)
                           .addBox(10.5F, -4.5F, -1.2812F, 0.5F, 1.5F, 14.8125F)
                           .texOffs(70, 0)
                           .addBox(-11.0F, -4.5F, -1.2812F, 0.5F, 1.5F, 14.8125F)
                           .texOffs(70, 0)
                           .addBox(11.0F, -4.5F, -0.5F, 0.5F, 1.5F, 14.0F)
                           .texOffs(70, 0)
                           .addBox(-11.5F, -4.5F, -0.5F, 0.5F, 1.5F, 14.0F)
                           .texOffs(70, 0)
                           .addBox(11.5F, -4.5F, 0.2812F, 0.5F, 1.5F, 13.1875F)
                           .texOffs(70, 0)
                           .addBox(-12.0F, -4.5F, 0.2812F, 0.5F, 1.5F, 13.1875F)
                           .texOffs(70, 0)
                           .addBox(12.0F, -4.5F, 1.0625F, 0.5F, 1.5F, 12.375F)
                           .texOffs(70, 0)
                           .addBox(-12.5F, -4.5F, 1.0625F, 0.5F, 1.5F, 12.375F)
                           .texOffs(70, 0)
                           .addBox(12.5F, -4.5F, 1.8438F, 0.5F, 1.5F, 11.5625F)
                           .texOffs(70, 0)
                           .addBox(-13.0F, -4.5F, 1.8438F, 0.5F, 1.5F, 11.5625F)
                           .texOffs(70, 0)
                           .addBox(13.0F, -4.5F, 2.625F, 0.5F, 1.5F, 10.75F)
                           .texOffs(70, 0)
                           .addBox(-13.5F, -4.5F, 2.625F, 0.5F, 1.5F, 10.75F)
                           .texOffs(70, 0)
                           .addBox(13.5F, -4.5F, 3.4062F, 0.5F, 1.5F, 9.9375F)
                           .texOffs(70, 0)
                           .addBox(-14.0F, -4.5F, 3.4062F, 0.5F, 1.5F, 9.9375F)
                           .texOffs(70, 0)
                           .addBox(14.0F, -4.5F, 4.1875F, 0.5F, 1.5F, 9.125F)
                           .texOffs(70, 0)
                           .addBox(-14.5F, -4.5F, 4.1875F, 0.5F, 1.5F, 9.125F)
                           .texOffs(70, 0)
                           .addBox(14.5F, -4.5F, 4.9688F, 0.5F, 1.5F, 8.3125F)
                           .texOffs(70, 0)
                           .addBox(-15.0F, -4.5F, 4.9688F, 0.5F, 1.5F, 8.3125F)
                           .texOffs(70, 0)
                           .addBox(15.0F, -4.5F, 5.75F, 0.5F, 1.5F, 7.5F)
                           .texOffs(70, 0)
                           .addBox(-15.5F, -4.5F, 5.75F, 0.5F, 1.5F, 7.5F)
                           .texOffs(70, 0)
                           .addBox(15.5F, -4.5F, 6.5312F, 0.5F, 1.5F, 6.6875F)
                           .texOffs(70, 0)
                           .addBox(-16.0F, -4.5F, 6.5312F, 0.5F, 1.5F, 6.6875F)
                           .texOffs(70, 0)
                           .addBox(16.0F, -4.5F, 7.3125F, 0.5F, 1.5F, 5.875F)
                           .texOffs(70, 0)
                           .addBox(-16.5F, -4.5F, 7.3125F, 0.5F, 1.5F, 5.875F)
                           .texOffs(70, 0)
                           .addBox(16.5F, -4.5F, 8.0938F, 0.5F, 1.5F, 5.0625F)
                           .texOffs(70, 0)
                           .addBox(-17.0F, -4.5F, 8.0938F, 0.5F, 1.5F, 5.0625F)
                           .texOffs(70, 0)
                           .addBox(17.0F, -4.5F, 8.875F, 0.5F, 1.5F, 4.25F)
                           .texOffs(70, 0)
                           .addBox(-17.5F, -4.5F, 8.875F, 0.5F, 1.5F, 4.25F)
                           .texOffs(70, 0)
                           .addBox(17.5F, -4.5F, 9.6562F, 0.5F, 1.5F, 3.4375F)
                           .texOffs(70, 0)
                           .addBox(-18.0F, -4.5F, 9.6562F, 0.5F, 1.5F, 3.4375F)
                           .texOffs(70, 0)
                           .addBox(18.0F, -4.5F, 10.4375F, 0.5F, 1.5F, 2.625F)
                           .texOffs(70, 0)
                           .addBox(-18.5F, -4.5F, 10.4375F, 0.5F, 1.5F, 2.625F)
                           .texOffs(70, 0)
                           .addBox(18.5F, -4.5F, 11.2188F, 0.5F, 1.5F, 1.8125F)
                           .texOffs(70, 0)
                           .addBox(-19.0F, -4.5F, 11.2188F, 0.5F, 1.5F, 1.8125F)
                           .texOffs(0, 0),
                        18.2F,
                        -6.6F,
                        9.9F,
                        1.0F,
                        5.2F,
                        4.1F
                     )
                     .texOffs(0, 0),
                  -19.2F,
                  -6.6F,
                  9.9F,
                  1.0F,
                  5.2F,
                  4.1F
               )
               .texOffs(0, 0),
            -2.0F,
            -6.0F,
            14.0F,
            4.0F,
            4.0F,
            3.5F
         ),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(155, 164).addBox(-1.0F, -3.0F, 0.0F, 1.0F, 3.0F, 8.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(126, 180).addBox(-1.0F, -5.0F, 1.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(174, 164).addBox(-1.0F, -3.0F, 0.0F, 1.0F, 3.0F, 8.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(141, 180).addBox(-1.0F, -5.0F, 1.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(168, 190)
            .addBox(-4.0F, -1.0F, 0.0F, 8.0F, 2.0F, 1.0F)
            .texOffs(187, 190)
            .addBox(-8.0F, 0.0F, 0.0F, 16.0F, 1.0F, 1.0F)
            .texOffs(99, 190)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, -4.0F, 18.5F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createShahed238() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         FuseUV.add(
            FuseUV.add(
                  FuseUV.add(
                        SmoothFin.add(
                              SmoothFin.add(
                                    FuseUV.add(
                                          FuseUV.add(
                                                FuseUV.add(
                                                      FuseUV.add(
                                                            FuseUV.add(CubeListBuilder.create().texOffs(70, 0), -3.3F, -8.0F, -17.6F, 6.6F, 6.6F, 33.0F)
                                                               .texOffs(70, 0),
                                                            -3.52F,
                                                            -8.22F,
                                                            -26.4F,
                                                            7.04F,
                                                            7.04F,
                                                            8.8F
                                                         )
                                                         .texOffs(70, 0),
                                                      -2.86F,
                                                      -7.5600004F,
                                                      -31.9F,
                                                      5.72F,
                                                      5.72F,
                                                      5.5F
                                                   )
                                                   .texOffs(70, 0),
                                                -1.98F,
                                                -6.6800003F,
                                                -36.3F,
                                                3.96F,
                                                3.96F,
                                                4.4F
                                             )
                                             .texOffs(0, 0),
                                          -0.99F,
                                          -5.6899996F,
                                          -39.6F,
                                          1.98F,
                                          1.98F,
                                          3.3F
                                       )
                                       .texOffs(70, 0)
                                       .addBox(3.3F, -5.25F, -14.3F, 0.55F, 1.65F, 29.7F)
                                       .texOffs(70, 0)
                                       .addBox(-3.85F, -5.25F, -14.3F, 0.55F, 1.65F, 29.7F)
                                       .texOffs(70, 0)
                                       .addBox(3.85F, -5.25F, -13.4406F, 0.55F, 1.65F, 28.8063F)
                                       .texOffs(70, 0)
                                       .addBox(-4.4F, -5.25F, -13.4406F, 0.55F, 1.65F, 28.8063F)
                                       .texOffs(70, 0)
                                       .addBox(4.4F, -5.25F, -12.5813F, 0.55F, 1.65F, 27.9125F)
                                       .texOffs(70, 0)
                                       .addBox(-4.95F, -5.25F, -12.5813F, 0.55F, 1.65F, 27.9125F)
                                       .texOffs(70, 0)
                                       .addBox(4.95F, -5.25F, -11.7219F, 0.55F, 1.65F, 27.0188F)
                                       .texOffs(70, 0)
                                       .addBox(-5.5F, -5.25F, -11.7219F, 0.55F, 1.65F, 27.0188F)
                                       .texOffs(70, 0)
                                       .addBox(5.5F, -5.25F, -10.8625F, 0.55F, 1.65F, 26.125F)
                                       .texOffs(70, 0)
                                       .addBox(-6.05F, -5.25F, -10.8625F, 0.55F, 1.65F, 26.125F)
                                       .texOffs(70, 0)
                                       .addBox(6.05F, -5.25F, -10.0031F, 0.55F, 1.65F, 25.2313F)
                                       .texOffs(70, 0)
                                       .addBox(-6.6F, -5.25F, -10.0031F, 0.55F, 1.65F, 25.2313F)
                                       .texOffs(70, 0)
                                       .addBox(6.6F, -5.25F, -9.1438F, 0.55F, 1.65F, 24.3375F)
                                       .texOffs(70, 0)
                                       .addBox(-7.15F, -5.25F, -9.1438F, 0.55F, 1.65F, 24.3375F)
                                       .texOffs(70, 0)
                                       .addBox(7.15F, -5.25F, -8.2844F, 0.55F, 1.65F, 23.4438F)
                                       .texOffs(70, 0)
                                       .addBox(-7.7F, -5.25F, -8.2844F, 0.55F, 1.65F, 23.4438F)
                                       .texOffs(70, 0)
                                       .addBox(7.7F, -5.25F, -7.425F, 0.55F, 1.65F, 22.55F)
                                       .texOffs(70, 0)
                                       .addBox(-8.25F, -5.25F, -7.425F, 0.55F, 1.65F, 22.55F)
                                       .texOffs(70, 0)
                                       .addBox(8.25F, -5.25F, -6.5656F, 0.55F, 1.65F, 21.6562F)
                                       .texOffs(70, 0)
                                       .addBox(-8.8F, -5.25F, -6.5656F, 0.55F, 1.65F, 21.6562F)
                                       .texOffs(70, 0)
                                       .addBox(8.8F, -5.25F, -5.7063F, 0.55F, 1.65F, 20.7625F)
                                       .texOffs(70, 0)
                                       .addBox(-9.35F, -5.25F, -5.7063F, 0.55F, 1.65F, 20.7625F)
                                       .texOffs(70, 0)
                                       .addBox(9.35F, -5.25F, -4.8469F, 0.55F, 1.65F, 19.8688F)
                                       .texOffs(70, 0)
                                       .addBox(-9.9F, -5.25F, -4.8469F, 0.55F, 1.65F, 19.8688F)
                                       .texOffs(70, 0)
                                       .addBox(9.9F, -5.25F, -3.9875F, 0.55F, 1.65F, 18.975F)
                                       .texOffs(70, 0)
                                       .addBox(-10.45F, -5.25F, -3.9875F, 0.55F, 1.65F, 18.975F)
                                       .texOffs(70, 0)
                                       .addBox(10.45F, -5.25F, -3.1281F, 0.55F, 1.65F, 18.0813F)
                                       .texOffs(70, 0)
                                       .addBox(-11.0F, -5.25F, -3.1281F, 0.55F, 1.65F, 18.0813F)
                                       .texOffs(70, 0)
                                       .addBox(11.0F, -5.25F, -2.2688F, 0.55F, 1.65F, 17.1875F)
                                       .texOffs(70, 0)
                                       .addBox(-11.55F, -5.25F, -2.2688F, 0.55F, 1.65F, 17.1875F)
                                       .texOffs(70, 0)
                                       .addBox(11.55F, -5.25F, -1.4094F, 0.55F, 1.65F, 16.2938F)
                                       .texOffs(70, 0)
                                       .addBox(-12.1F, -5.25F, -1.4094F, 0.55F, 1.65F, 16.2938F)
                                       .texOffs(70, 0)
                                       .addBox(12.1F, -5.25F, -0.55F, 0.55F, 1.65F, 15.4F)
                                       .texOffs(70, 0)
                                       .addBox(-12.65F, -5.25F, -0.55F, 0.55F, 1.65F, 15.4F)
                                       .texOffs(70, 0)
                                       .addBox(12.65F, -5.25F, 0.3094F, 0.55F, 1.65F, 14.5063F)
                                       .texOffs(70, 0)
                                       .addBox(-13.2F, -5.25F, 0.3094F, 0.55F, 1.65F, 14.5063F)
                                       .texOffs(70, 0)
                                       .addBox(13.2F, -5.25F, 1.1688F, 0.55F, 1.65F, 13.6125F)
                                       .texOffs(70, 0)
                                       .addBox(-13.75F, -5.25F, 1.1688F, 0.55F, 1.65F, 13.6125F)
                                       .texOffs(70, 0)
                                       .addBox(13.75F, -5.25F, 2.0281F, 0.55F, 1.65F, 12.7188F)
                                       .texOffs(70, 0)
                                       .addBox(-14.3F, -5.25F, 2.0281F, 0.55F, 1.65F, 12.7188F)
                                       .texOffs(70, 0)
                                       .addBox(14.3F, -5.25F, 2.8875F, 0.55F, 1.65F, 11.825F)
                                       .texOffs(70, 0)
                                       .addBox(-14.85F, -5.25F, 2.8875F, 0.55F, 1.65F, 11.825F)
                                       .texOffs(70, 0)
                                       .addBox(14.85F, -5.25F, 3.7469F, 0.55F, 1.65F, 10.9313F)
                                       .texOffs(70, 0)
                                       .addBox(-15.4F, -5.25F, 3.7469F, 0.55F, 1.65F, 10.9313F)
                                       .texOffs(70, 0)
                                       .addBox(15.4F, -5.25F, 4.6063F, 0.55F, 1.65F, 10.0375F)
                                       .texOffs(70, 0)
                                       .addBox(-15.95F, -5.25F, 4.6063F, 0.55F, 1.65F, 10.0375F)
                                       .texOffs(70, 0)
                                       .addBox(15.95F, -5.25F, 5.4656F, 0.55F, 1.65F, 9.1438F)
                                       .texOffs(70, 0)
                                       .addBox(-16.5F, -5.25F, 5.4656F, 0.55F, 1.65F, 9.1438F)
                                       .texOffs(70, 0)
                                       .addBox(16.5F, -5.25F, 6.325F, 0.55F, 1.65F, 8.25F)
                                       .texOffs(70, 0)
                                       .addBox(-17.05F, -5.25F, 6.325F, 0.55F, 1.65F, 8.25F)
                                       .texOffs(70, 0)
                                       .addBox(17.05F, -5.25F, 7.1844F, 0.55F, 1.65F, 7.3563F)
                                       .texOffs(70, 0)
                                       .addBox(-17.6F, -5.25F, 7.1844F, 0.55F, 1.65F, 7.3563F)
                                       .texOffs(70, 0)
                                       .addBox(17.6F, -5.25F, 8.0438F, 0.55F, 1.65F, 6.4625F)
                                       .texOffs(70, 0)
                                       .addBox(-18.15F, -5.25F, 8.0438F, 0.55F, 1.65F, 6.4625F)
                                       .texOffs(70, 0)
                                       .addBox(18.15F, -5.25F, 8.9031F, 0.55F, 1.65F, 5.5688F)
                                       .texOffs(70, 0)
                                       .addBox(-18.7F, -5.25F, 8.9031F, 0.55F, 1.65F, 5.5688F)
                                       .texOffs(70, 0)
                                       .addBox(18.7F, -5.25F, 9.7625F, 0.55F, 1.65F, 4.675F)
                                       .texOffs(70, 0)
                                       .addBox(-19.25F, -5.25F, 9.7625F, 0.55F, 1.65F, 4.675F)
                                       .texOffs(70, 0)
                                       .addBox(19.25F, -5.25F, 10.6219F, 0.55F, 1.65F, 3.7813F)
                                       .texOffs(70, 0)
                                       .addBox(-19.8F, -5.25F, 10.6219F, 0.55F, 1.65F, 3.7813F)
                                       .texOffs(70, 0)
                                       .addBox(19.8F, -5.25F, 11.4813F, 0.55F, 1.65F, 2.8875F)
                                       .texOffs(70, 0)
                                       .addBox(-20.35F, -5.25F, 11.4813F, 0.55F, 1.65F, 2.8875F)
                                       .texOffs(70, 0)
                                       .addBox(20.35F, -5.25F, 12.3406F, 0.55F, 1.65F, 1.9938F)
                                       .texOffs(70, 0)
                                       .addBox(-20.9F, -5.25F, 12.3406F, 0.55F, 1.65F, 1.9938F)
                                       .texOffs(0, 0),
                                    20.24F,
                                    -9.788F,
                                    8.388F,
                                    1.54F,
                                    9.075F,
                                    7.012F
                                 )
                                 .texOffs(0, 0),
                              -21.78F,
                              -9.788F,
                              8.388F,
                              1.54F,
                              9.075F,
                              7.012F
                           )
                           .texOffs(0, 0),
                        -2.42F,
                        -7.12F,
                        15.4F,
                        4.84F,
                        4.84F,
                        4.4F
                     )
                     .texOffs(0, 0),
                  -2.97F,
                  -7.67F,
                  19.8F,
                  5.94F,
                  5.94F,
                  1.65F
               )
               .texOffs(0, 0),
            -2.2F,
            -10.75F,
            0.0F,
            4.4F,
            2.75F,
            11.0F
         ),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(190, 168).addBox(-1.0F, -3.0F, 0.0F, 1.0F, 3.0F, 8.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(149, 185).addBox(-1.0F, -5.0F, 1.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(209, 168).addBox(-1.0F, -3.0F, 0.0F, 1.0F, 3.0F, 8.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(164, 185).addBox(-1.0F, -5.0F, 1.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createOrlan10() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(17, 32)
            .addBox(-1.5F, -4.1F, -14.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(60, 0)
            .addBox(-2.5F, -5.2F, -11.0F, 5.0F, 5.0F, 4.0F)
            .texOffs(79, 0)
            .addBox(-2.5F, -5.2F, -7.0F, 5.0F, 5.0F, 4.0F)
            .texOffs(0, 14)
            .addBox(-2.0F, -5.2F, -3.0F, 4.0F, 5.0F, 3.0F)
            .texOffs(23, 23)
            .addBox(-1.5F, -4.1F, 0.0F, 3.0F, 3.0F, 4.0F)
            .texOffs(81, 40)
            .addBox(-1.0F, -4.0F, -16.0F, 2.0F, 2.0F, 1.0F)
            .texOffs(63, 40)
            .addBox(-1.5F, -4.0F, -15.0F, 3.0F, 3.0F, 1.0F)
            .texOffs(15, 14)
            .addBox(2.0F, -6.0F, -5.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(40, 14)
            .addBox(8.0F, -6.0F, -5.0F, 5.0F, 2.0F, 6.0F)
            .texOffs(38, 23)
            .addBox(13.0F, -7.0F, -5.0F, 6.0F, 2.0F, 5.0F)
            .texOffs(30, 32)
            .addBox(19.0F, -7.0F, -4.0F, 6.0F, 2.0F, 4.0F)
            .texOffs(63, 14)
            .addBox(-8.0F, -6.0F, -5.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(88, 14)
            .addBox(-13.0F, -6.0F, -5.0F, 5.0F, 2.0F, 6.0F)
            .texOffs(61, 23)
            .addBox(-19.0F, -7.0F, -5.0F, 6.0F, 2.0F, 5.0F)
            .texOffs(51, 32)
            .addBox(-25.0F, -7.0F, -4.0F, 6.0F, 2.0F, 4.0F)
            .texOffs(27, 0)
            .addBox(-3.1F, -5.0F, -8.0F, 6.0F, 2.0F, 10.0F)
            .texOffs(98, 0)
            .addBox(-1.0F, -6.0F, -5.0F, 2.0F, 1.0F, 8.0F)
            .texOffs(17, 40)
            .addBox(-2.0F, -4.0F, -6.0F, 1.0F, 2.0F, 3.0F)
            .texOffs(84, 23)
            .addBox(-2.5F, -2.0F, -11.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(72, 32)
            .addBox(-1.5F, 0.0F, -10.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(116, 40)
            .addBox(-0.5F, 1.0F, -11.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(121, 40)
            .addBox(-0.5F, 1.0F, -11.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(85, 32)
            .addBox(-0.5F, -4.0F, -19.0F, 1.0F, 1.0F, 5.0F)
            .texOffs(0, 0)
            .addBox(-1.0F, -5.0F, 2.0F, 2.0F, 2.0F, 11.0F)
            .texOffs(0, 23)
            .addBox(-2.1F, 1.0F, -8.3F, 4.0F, 1.0F, 7.0F)
            .texOffs(88, 40)
            .addBox(0.4F, 0.0F, -5.3F, 1.0F, 2.0F, 1.0F)
            .texOffs(93, 40)
            .addBox(-1.4F, 0.0F, -5.3F, 1.0F, 2.0F, 1.0F)
            .texOffs(0, 47)
            .addBox(24.0F, -7.0F, -3.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(5, 47)
            .addBox(-25.0F, -7.0F, -3.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(98, 40)
            .addBox(-0.8F, -5.0F, -14.0F, 2.0F, 2.0F, 1.0F)
            .texOffs(72, 40)
            .addBox(-2.0F, -3.0F, -13.0F, 2.0F, 2.0F, 2.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(105, 23).addBox(0.0F, -2.2F, 0.1F, 3.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(-0.0F, -2.8F, 10.9F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(98, 32).addBox(3.0F, -2.2F, 1.1F, 4.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-0.0F, -2.8F, 10.9F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(26, 40).addBox(7.0F, -2.2F, 2.1F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-0.0F, -2.8F, 10.9F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(0, 32).addBox(-3.0F, -2.2F, 0.1F, 3.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(-0.0F, -2.8F, 10.9F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r4",
         CubeListBuilder.create().texOffs(0, 40).addBox(-7.0F, -2.2F, 1.1F, 4.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-0.0F, -2.8F, 10.9F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r5",
         CubeListBuilder.create().texOffs(39, 40).addBox(-10.0F, -2.2F, 2.1F, 3.0F, 2.0F, 3.0F),
         PartPose.offsetAndRotation(-0.0F, -2.8F, 10.9F, -0.0F, -0.0F, 0.6981F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(105, 40)
            .addBox(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 1.0F)
            .texOffs(10, 47)
            .addBox(-5.0F, 0.0F, 0.0F, 10.0F, 1.0F, 1.0F)
            .texOffs(52, 40)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -3.0F, -17.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createOrlan30() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(54, 27)
            .addBox(-1.5F, -5.1F, -17.0F, 3.0F, 4.0F, 4.0F)
            .texOffs(68, 0)
            .addBox(-3.0F, -6.8F, -13.0F, 6.0F, 7.0F, 5.0F)
            .texOffs(91, 0)
            .addBox(-3.0F, -6.8F, -8.0F, 6.0F, 7.0F, 4.0F)
            .texOffs(0, 15)
            .addBox(-2.5F, -6.2F, -4.0F, 5.0F, 6.0F, 5.0F)
            .texOffs(69, 27)
            .addBox(-1.5F, -5.1F, 1.0F, 3.0F, 4.0F, 4.0F)
            .texOffs(120, 46)
            .addBox(-1.0F, -5.0F, -20.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(100, 46)
            .addBox(-1.5F, -6.0F, -18.0F, 3.0F, 4.0F, 1.0F)
            .texOffs(46, 15)
            .addBox(3.0F, -7.0F, -6.0F, 6.0F, 2.0F, 7.0F)
            .texOffs(73, 15)
            .addBox(9.0F, -7.0F, -6.0F, 6.0F, 2.0F, 7.0F)
            .texOffs(0, 46)
            .addBox(15.0F, -7.0F, -6.0F, 6.0F, 2.0F, 4.0F)
            .texOffs(9, 53)
            .addBox(15.0F, -6.0F, -2.0F, 6.0F, 1.0F, 2.0F)
            .texOffs(42, 37)
            .addBox(21.0F, -8.0F, -5.0F, 6.0F, 2.0F, 5.0F)
            .texOffs(100, 15)
            .addBox(-9.0F, -7.0F, -6.0F, 6.0F, 2.0F, 7.0F)
            .texOffs(0, 27)
            .addBox(-15.0F, -7.0F, -6.0F, 6.0F, 2.0F, 7.0F)
            .texOffs(21, 46)
            .addBox(-21.0F, -7.0F, -6.0F, 6.0F, 2.0F, 4.0F)
            .texOffs(26, 53)
            .addBox(-21.0F, -6.0F, -2.0F, 6.0F, 1.0F, 2.0F)
            .texOffs(65, 37)
            .addBox(-27.0F, -8.0F, -5.0F, 6.0F, 2.0F, 5.0F)
            .texOffs(0, 0)
            .addBox(-3.5F, -5.8F, -9.0F, 7.0F, 2.0F, 12.0F)
            .texOffs(21, 15)
            .addBox(-0.8F, -8.0F, -6.0F, 2.0F, 1.0F, 10.0F)
            .texOffs(42, 46)
            .addBox(-3.0F, -4.0F, -8.0F, 1.0F, 2.0F, 4.0F)
            .texOffs(84, 27)
            .addBox(-3.0F, -2.0F, -13.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(109, 27)
            .addBox(-2.0F, 0.0F, -12.0F, 4.0F, 4.0F, 4.0F)
            .texOffs(43, 53)
            .addBox(-0.0F, 1.0F, -13.0F, 1.0F, 2.0F, 1.0F)
            .texOffs(82, 53)
            .addBox(-1.0F, 2.0F, -13.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(53, 46)
            .addBox(-0.5F, -5.0F, -23.0F, 1.0F, 1.0F, 5.0F)
            .texOffs(39, 0)
            .addBox(-1.0F, -5.0F, 3.0F, 2.0F, 2.0F, 12.0F)
            .texOffs(27, 27)
            .addBox(-2.7F, 1.0F, -10.0F, 5.0F, 1.0F, 8.0F)
            .texOffs(48, 53)
            .addBox(0.8F, 0.0F, -6.3F, 1.0F, 2.0F, 1.0F)
            .texOffs(53, 53)
            .addBox(-1.8F, 0.0F, -6.3F, 1.0F, 2.0F, 1.0F)
            .texOffs(87, 53)
            .addBox(26.0F, -8.0F, -4.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(92, 53)
            .addBox(-27.0F, -8.0F, -4.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(58, 53)
            .addBox(-1.6F, -6.0F, -17.0F, 3.0F, 2.0F, 1.0F)
            .texOffs(0, 53)
            .addBox(-3.0F, -4.0F, -16.0F, 2.0F, 2.0F, 2.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(0, 37).addBox(0.0F, -1.6F, -0.1F, 4.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-0.0F, -3.4F, 13.1F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(88, 37).addBox(4.0F, -1.6F, 0.9F, 3.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(-0.0F, -3.4F, 13.1F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(66, 46).addBox(7.0F, -1.6F, 1.9F, 4.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-0.0F, -3.4F, 13.1F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(21, 37).addBox(-4.0F, -1.6F, -0.1F, 4.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-0.0F, -3.4F, 13.1F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r4",
         CubeListBuilder.create().texOffs(105, 37).addBox(-7.0F, -1.6F, 0.9F, 3.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(-0.0F, -3.4F, 13.1F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r5",
         CubeListBuilder.create().texOffs(83, 46).addBox(-11.0F, -1.6F, 1.9F, 4.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-0.0F, -3.4F, 13.1F, -0.0F, -0.0F, 0.6981F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(67, 53)
            .addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F)
            .texOffs(97, 53)
            .addBox(-6.0F, 0.0F, 0.0F, 12.0F, 1.0F, 1.0F)
            .texOffs(109, 46)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -4.0F, -20.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createEleron3() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(2.0F, -3.0F, -7.0F, 3.0F, 2.0F, 16.0F)
            .texOffs(0, 19)
            .addBox(5.0F, -3.0F, -6.0F, 2.0F, 2.0F, 14.0F)
            .texOffs(66, 19)
            .addBox(7.0F, -3.0F, -4.0F, 3.0F, 2.0F, 9.0F)
            .texOffs(100, 55)
            .addBox(7.0F, -2.0F, 5.0F, 3.0F, 1.0F, 3.0F)
            .texOffs(0, 36)
            .addBox(10.0F, -3.0F, -3.0F, 2.0F, 2.0F, 8.0F)
            .texOffs(113, 55)
            .addBox(10.0F, -2.0F, 5.0F, 2.0F, 1.0F, 3.0F)
            .texOffs(42, 36)
            .addBox(12.0F, -2.0F, -1.0F, 3.0F, 1.0F, 7.0F)
            .texOffs(62, 62)
            .addBox(12.0F, -2.0F, 6.0F, 3.0F, 1.0F, 2.0F)
            .texOffs(40, 47)
            .addBox(15.0F, -2.0F, 1.0F, 3.0F, 1.0F, 5.0F)
            .texOffs(73, 62)
            .addBox(15.0F, -2.0F, 6.0F, 3.0F, 1.0F, 2.0F)
            .texOffs(39, 0)
            .addBox(-5.0F, -3.0F, -7.0F, 3.0F, 2.0F, 16.0F)
            .texOffs(33, 19)
            .addBox(-7.0F, -3.0F, -6.0F, 2.0F, 2.0F, 14.0F)
            .texOffs(91, 19)
            .addBox(-10.0F, -3.0F, -4.0F, 3.0F, 2.0F, 9.0F)
            .texOffs(0, 62)
            .addBox(-10.0F, -2.0F, 5.0F, 3.0F, 1.0F, 3.0F)
            .texOffs(21, 36)
            .addBox(-12.0F, -3.0F, -3.0F, 2.0F, 2.0F, 8.0F)
            .texOffs(13, 62)
            .addBox(-12.0F, -2.0F, 5.0F, 2.0F, 1.0F, 3.0F)
            .texOffs(63, 36)
            .addBox(-15.0F, -2.0F, -1.0F, 3.0F, 1.0F, 7.0F)
            .texOffs(84, 62)
            .addBox(-15.0F, -2.0F, 6.0F, 3.0F, 1.0F, 2.0F)
            .texOffs(57, 47)
            .addBox(-18.0F, -2.0F, 1.0F, 3.0F, 1.0F, 5.0F)
            .texOffs(95, 62)
            .addBox(-18.0F, -2.0F, 6.0F, 3.0F, 1.0F, 2.0F)
            .texOffs(106, 62)
            .addBox(-2.5F, -3.0F, -9.0F, 5.0F, 2.0F, 1.0F)
            .texOffs(0, 67)
            .addBox(-3.0F, -3.0F, -8.0F, 6.0F, 2.0F, 1.0F)
            .texOffs(78, 0)
            .addBox(-3.0F, -3.0F, -8.0F, 6.0F, 2.0F, 16.0F)
            .texOffs(74, 47)
            .addBox(-1.5F, -4.7F, -8.0F, 3.0F, 2.0F, 4.0F)
            .texOffs(0, 47)
            .addBox(-2.5F, -5.2F, -4.0F, 5.0F, 3.0F, 4.0F)
            .texOffs(89, 47)
            .addBox(-2.5F, -5.2F, 0.0F, 5.0F, 3.0F, 3.0F)
            .texOffs(106, 47)
            .addBox(-1.5F, -4.7F, 3.0F, 3.0F, 2.0F, 4.0F)
            .texOffs(43, 67)
            .addBox(-0.5F, -4.0F, -9.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(15, 67)
            .addBox(-1.0F, -4.0F, -8.0F, 2.0F, 2.0F, 1.0F)
            .texOffs(24, 62)
            .addBox(-1.5F, -5.0F, -7.0F, 3.0F, 3.0F, 1.0F)
            .texOffs(30, 55)
            .addBox(-3.0F, -5.0F, 0.0F, 1.0F, 2.0F, 3.0F)
            .texOffs(19, 47)
            .addBox(-2.5F, -3.0F, -5.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(0, 55)
            .addBox(-1.5F, -1.0F, -4.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(48, 67)
            .addBox(-0.5F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(53, 67)
            .addBox(-0.5F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(39, 55)
            .addBox(-0.5F, -3.0F, -11.0F, 1.0F, 1.0F, 4.0F)
            .texOffs(50, 55)
            .addBox(-2.2F, 0.0F, -2.2F, 4.0F, 1.0F, 4.0F)
            .texOffs(22, 67)
            .addBox(0.3F, -1.0F, -0.7F, 1.0F, 2.0F, 1.0F)
            .texOffs(27, 67)
            .addBox(-1.3F, -1.0F, -0.7F, 1.0F, 2.0F, 1.0F)
            .texOffs(58, 67)
            .addBox(17.0F, -3.0F, 4.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(63, 67)
            .addBox(-18.0F, -3.0F, 4.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(13, 55)
            .addBox(-2.0F, -5.0F, 4.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(33, 62)
            .addBox(1.0F, -5.0F, 5.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(42, 62)
            .addBox(-2.0F, -5.0F, 5.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(51, 62)
            .addBox(-1.0F, -3.0F, 5.0F, 2.0F, 1.0F, 3.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(84, 36).addBox(-0.6F, -2.0F, 0.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(16.6F, -1.0F, 1.0F, -0.0F, -0.0F, 0.2443F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(67, 55).addBox(-0.6F, -3.0F, 1.0F, 1.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(16.6F, -1.0F, 1.0F, -0.0F, -0.0F, 0.2443F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(99, 36).addBox(-1.4F, -2.0F, 0.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-16.6F, -1.0F, 1.0F, -0.0F, -0.0F, -0.2443F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(78, 55).addBox(-1.4F, -3.0F, 1.0F, 1.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(-16.6F, -1.0F, 1.0F, -0.0F, -0.0F, -0.2443F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(32, 67)
            .addBox(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 1.0F)
            .texOffs(68, 67)
            .addBox(-4.0F, 0.0F, 0.0F, 8.0F, 1.0F, 1.0F)
            .texOffs(89, 55)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -4.0F, 9.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createZala42116e() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.5F, -4.5F, -3.0F, 5.0F, 4.0F, 12.0F)
            .texOffs(34, 0)
            .addBox(-3.0F, -4.5F, -9.0F, 6.0F, 5.0F, 7.0F)
            .texOffs(36, 16)
            .addBox(-3.5F, -5.0F, -7.0F, 7.0F, 6.0F, 1.0F)
            .texOffs(52, 16)
            .addBox(-2.0F, -4.0F, -11.0F, 4.0F, 4.0F, 2.0F)
            .texOffs(48, 24)
            .addBox(-1.5F, -3.5F, -12.0F, 3.0F, 3.0F, 1.0F)
            .texOffs(0, 16)
            .addBox(-1.0F, -6.5F, 4.0F, 2.0F, 2.0F, 6.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "wing_r0",
         CubeListBuilder.create().texOffs(60, 0).addBox(0.0F, 0.0F, 0.0F, 9.0F, 1.0F, 8.0F),
         PartPose.offsetAndRotation(2.0F, -3.0F, -2.0F, 0.0F, -0.28F, 0.0F)
      );
      PartDefinition var4 = var3.addOrReplaceChild(
         "wing_r1",
         CubeListBuilder.create().texOffs(64, 16).addBox(0.0F, -0.02F, 0.0F, 14.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, -0.22F, 0.0F)
      );
      PartDefinition var5 = var4.addOrReplaceChild(
         "winglet_r", CubeListBuilder.create().texOffs(16, 16).addBox(13.0F, -4.0F, 0.5F, 1.0F, 4.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition var6 = var2.addOrReplaceChild(
         "wing_l0",
         CubeListBuilder.create().texOffs(94, 0).addBox(-9.0F, 0.0F, 0.0F, 9.0F, 1.0F, 8.0F),
         PartPose.offsetAndRotation(-2.0F, -3.0F, -2.0F, 0.0F, 0.28F, 0.0F)
      );
      PartDefinition var7 = var6.addOrReplaceChild(
         "wing_l1",
         CubeListBuilder.create().texOffs(0, 24).addBox(-14.0F, -0.02F, 0.0F, 14.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.22F, 0.0F)
      );
      PartDefinition var8 = var7.addOrReplaceChild(
         "winglet_l", CubeListBuilder.create().texOffs(26, 16).addBox(-14.0F, -4.0F, 0.5F, 1.0F, 4.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition var9 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(38, 24)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F)
            .texOffs(70, 24)
            .addBox(-5.0F, -0.5F, 0.0F, 10.0F, 1.0F, 1.0F)
            .texOffs(56, 24)
            .addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F),
         PartPose.offset(0.0F, -6.0F, 10.5F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createZala42108() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, -7.0F, 10.0F, 4.0F, 13.0F).texOffs(66, 17).addBox(-3.0F, -4.5F, -9.5F, 6.0F, 3.0F, 3.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "wing_r",
         CubeListBuilder.create().texOffs(46, 0).addBox(0.0F, 0.0F, 0.0F, 10.0F, 2.0F, 11.0F),
         PartPose.offsetAndRotation(4.0F, -4.0F, -6.0F, 0.0F, -0.2F, 0.0F)
      );
      PartDefinition var4 = var3.addOrReplaceChild(
         "winglet_r", CubeListBuilder.create().texOffs(42, 17).addBox(9.0F, 2.0F, 6.0F, 1.0F, 3.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition var5 = var2.addOrReplaceChild(
         "wing_l",
         CubeListBuilder.create().texOffs(0, 17).addBox(-10.0F, 0.0F, 0.0F, 10.0F, 2.0F, 11.0F),
         PartPose.offsetAndRotation(-4.0F, -4.0F, -6.0F, 0.0F, 0.2F, 0.0F)
      );
      PartDefinition var6 = var5.addOrReplaceChild(
         "winglet_l", CubeListBuilder.create().texOffs(54, 17).addBox(-10.0F, 2.0F, 6.0F, 1.0F, 3.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition var7 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(84, 17)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F)
            .texOffs(0, 30)
            .addBox(-5.5F, -0.5F, 0.0F, 11.0F, 1.0F, 1.0F)
            .texOffs(94, 17)
            .addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F),
         PartPose.offset(0.0F, -3.0F, -10.6F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createGranat4() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(46, 21)
            .addBox(-2.0F, -5.5F, -16.0F, 4.0F, 4.0F, 5.0F)
            .texOffs(82, 0)
            .addBox(-3.5F, -7.2F, -11.0F, 7.0F, 7.0F, 5.0F)
            .texOffs(0, 21)
            .addBox(-3.5F, -7.2F, -6.0F, 7.0F, 7.0F, 5.0F)
            .texOffs(25, 21)
            .addBox(-2.0F, -6.1F, -1.0F, 4.0F, 5.0F, 6.0F)
            .texOffs(20, 60)
            .addBox(-1.0F, -5.0F, -18.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(55, 53)
            .addBox(-2.0F, -6.0F, -16.0F, 4.0F, 4.0F, 1.0F)
            .texOffs(23, 34)
            .addBox(-3.0F, -2.0F, -11.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(48, 34)
            .addBox(-2.0F, 0.0F, -10.0F, 4.0F, 4.0F, 4.0F)
            .texOffs(45, 60)
            .addBox(-0.0F, 1.0F, -11.0F, 1.0F, 2.0F, 1.0F)
            .texOffs(109, 60)
            .addBox(-1.0F, 2.0F, -11.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(0, 53)
            .addBox(-0.5F, -5.0F, -21.0F, 1.0F, 1.0F, 5.0F)
            .texOffs(65, 21)
            .addBox(3.0F, -8.0F, -6.0F, 6.0F, 2.0F, 7.0F)
            .texOffs(65, 34)
            .addBox(9.0F, -8.0F, -5.0F, 5.0F, 2.0F, 6.0F)
            .texOffs(13, 53)
            .addBox(14.0F, -8.0F, -5.0F, 6.0F, 2.0F, 4.0F)
            .texOffs(50, 60)
            .addBox(14.0F, -7.0F, -1.0F, 6.0F, 1.0F, 2.0F)
            .texOffs(81, 44)
            .addBox(20.0F, -8.0F, -4.0F, 6.0F, 2.0F, 5.0F)
            .texOffs(92, 21)
            .addBox(-9.0F, -8.0F, -6.0F, 6.0F, 2.0F, 7.0F)
            .texOffs(88, 34)
            .addBox(-14.0F, -8.0F, -5.0F, 5.0F, 2.0F, 6.0F)
            .texOffs(34, 53)
            .addBox(-20.0F, -8.0F, -5.0F, 6.0F, 2.0F, 4.0F)
            .texOffs(67, 60)
            .addBox(-20.0F, -7.0F, -1.0F, 6.0F, 1.0F, 2.0F)
            .texOffs(104, 44)
            .addBox(-26.0F, -8.0F, -4.0F, 6.0F, 2.0F, 5.0F)
            .texOffs(0, 0)
            .addBox(9.7F, -7.3F, -4.0F, 2.0F, 2.0F, 18.0F)
            .texOffs(111, 34)
            .addBox(10.0F, -9.0F, 9.0F, 2.0F, 4.0F, 4.0F)
            .texOffs(0, 44)
            .addBox(10.0F, -14.0F, 11.0F, 2.0F, 5.0F, 3.0F)
            .texOffs(41, 0)
            .addBox(-11.7F, -7.3F, -4.0F, 2.0F, 2.0F, 18.0F)
            .texOffs(11, 44)
            .addBox(-12.0F, -9.0F, 9.0F, 2.0F, 4.0F, 4.0F)
            .texOffs(24, 44)
            .addBox(-12.0F, -14.0F, 11.0F, 2.0F, 5.0F, 3.0F)
            .texOffs(66, 53)
            .addBox(-11.3F, -11.0F, 10.0F, 22.0F, 1.0F, 4.0F)
            .texOffs(0, 34)
            .addBox(-1.6F, -8.0F, -8.0F, 3.0F, 1.0F, 8.0F)
            .texOffs(35, 44)
            .addBox(-3.2F, 1.0F, -8.4F, 6.0F, 1.0F, 7.0F)
            .texOffs(84, 60)
            .addBox(1.3F, 0.0F, -5.4F, 1.0F, 2.0F, 1.0F)
            .texOffs(89, 60)
            .addBox(-2.3F, 0.0F, -5.4F, 1.0F, 2.0F, 1.0F)
            .texOffs(29, 60)
            .addBox(-0.5F, -10.4F, -2.1F, 1.0F, 3.0F, 1.0F)
            .texOffs(114, 60)
            .addBox(25.0F, -8.0F, -2.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(119, 60)
            .addBox(-26.0F, -8.0F, -2.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(62, 44)
            .addBox(-2.5F, -6.0F, 1.0F, 5.0F, 4.0F, 4.0F)
            .texOffs(119, 53)
            .addBox(1.5F, -5.0F, 2.0F, 1.0F, 2.0F, 3.0F)
            .texOffs(0, 60)
            .addBox(-2.5F, -5.0F, 2.0F, 1.0F, 2.0F, 3.0F)
            .texOffs(34, 60)
            .addBox(-1.0F, -2.0F, 2.0F, 2.0F, 1.0F, 3.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(94, 60)
            .addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F)
            .texOffs(0, 66)
            .addBox(-7.0F, 0.0F, 0.0F, 14.0F, 1.0F, 1.0F)
            .texOffs(9, 60)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -4.0F, 6.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createLancet1() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-1.5F, -3.0F, -5.0F, 3.0F, 3.0F, 11.0F)
            .texOffs(28, 0)
            .addBox(-1.0F, -2.5F, -8.0F, 2.0F, 2.0F, 3.0F)
            .texOffs(52, 14)
            .addBox(-1.0F, -2.0F, -9.0F, 2.0F, 1.0F, 1.0F)
            .texOffs(110, 0)
            .addBox(-1.0F, -2.5F, 6.0F, 2.0F, 2.0F, 2.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "wm0",
         CubeListBuilder.create().texOffs(38, 0).addBox(-7.0F, -0.5F, -2.0F, 14.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -1.5F, -1.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var4 = var2.addOrReplaceChild(
         "wm1",
         CubeListBuilder.create().texOffs(74, 0).addBox(-7.0F, -0.5F, -2.0F, 14.0F, 1.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -1.5F, -1.0F, 0.0F, 0.0F, -0.7854F)
      );
      PartDefinition var5 = var2.addOrReplaceChild(
         "wt0",
         CubeListBuilder.create().texOffs(0, 14).addBox(-4.0F, -0.5F, -1.5F, 8.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -1.5F, 5.5F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var6 = var2.addOrReplaceChild(
         "wt1",
         CubeListBuilder.create().texOffs(22, 14).addBox(-4.0F, -0.5F, -1.5F, 8.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -1.5F, 5.5F, 0.0F, 0.0F, -0.7854F)
      );
      PartDefinition var7 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create().texOffs(44, 14).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F).texOffs(58, 14).addBox(-4.0F, -0.5F, 0.0F, 8.0F, 1.0F, 1.0F),
         PartPose.offset(0.0F, -1.5F, 8.5F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createLancet3() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -4.0F, -9.0F, 4.0F, 4.0F, 19.0F)
            .texOffs(46, 0)
            .addBox(-1.5F, -3.5F, -12.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(60, 23)
            .addBox(-1.0F, -3.0F, -14.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(120, 23)
            .addBox(-1.0F, -2.5F, -15.0F, 2.0F, 1.0F, 1.0F)
            .texOffs(58, 0)
            .addBox(-1.5F, -3.5F, 10.0F, 3.0F, 3.0F, 3.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "wm0",
         CubeListBuilder.create().texOffs(70, 0).addBox(-10.0F, -0.5F, -2.5F, 20.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var4 = var2.addOrReplaceChild(
         "wm1",
         CubeListBuilder.create().texOffs(0, 23).addBox(-10.0F, -0.5F, -2.5F, 20.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, 0.0F, 0.0F, -0.7854F)
      );
      PartDefinition var5 = var2.addOrReplaceChild(
         "wt0",
         CubeListBuilder.create().texOffs(68, 23).addBox(-5.0F, -0.5F, -1.5F, 10.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 9.0F, 0.0F, 0.0F, 0.7854F)
      );
      PartDefinition var6 = var2.addOrReplaceChild(
         "wt1",
         CubeListBuilder.create().texOffs(94, 23).addBox(-5.0F, -0.5F, -1.5F, 10.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(0.0F, -2.0F, 9.0F, 0.0F, 0.0F, -0.7854F)
      );
      PartDefinition var7 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create().texOffs(50, 23).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F).texOffs(0, 29).addBox(-5.0F, -0.5F, 0.0F, 10.0F, 1.0F, 1.0F),
         PartPose.offset(0.0F, -2.0F, 13.5F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createKubBla() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(2.0F, -4.0F, -6.0F, 1.0F, 3.0F, 16.0F)
            .texOffs(0, 20)
            .addBox(3.0F, -4.0F, -4.0F, 2.0F, 3.0F, 11.0F)
            .texOffs(115, 35)
            .addBox(3.0F, -3.0F, 7.0F, 2.0F, 2.0F, 3.0F)
            .texOffs(54, 20)
            .addBox(5.0F, -3.0F, -2.0F, 1.0F, 2.0F, 9.0F)
            .texOffs(101, 46)
            .addBox(5.0F, -2.0F, 7.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(96, 20)
            .addBox(6.0F, -3.0F, 0.0F, 2.0F, 2.0F, 8.0F)
            .texOffs(53, 52)
            .addBox(6.0F, -2.0F, 8.0F, 2.0F, 1.0F, 2.0F)
            .texOffs(21, 35)
            .addBox(8.0F, -3.0F, 2.0F, 1.0F, 2.0F, 6.0F)
            .texOffs(62, 52)
            .addBox(8.0F, -2.0F, 8.0F, 1.0F, 1.0F, 2.0F)
            .texOffs(0, 46)
            .addBox(9.0F, -2.0F, 4.0F, 2.0F, 1.0F, 4.0F)
            .texOffs(69, 52)
            .addBox(9.0F, -2.0F, 8.0F, 2.0F, 1.0F, 2.0F)
            .texOffs(13, 46)
            .addBox(11.0F, -2.0F, 5.0F, 1.0F, 1.0F, 4.0F)
            .texOffs(35, 0)
            .addBox(-3.0F, -4.0F, -6.0F, 1.0F, 3.0F, 16.0F)
            .texOffs(27, 20)
            .addBox(-5.0F, -4.0F, -4.0F, 2.0F, 3.0F, 11.0F)
            .texOffs(24, 46)
            .addBox(-5.0F, -3.0F, 7.0F, 2.0F, 2.0F, 3.0F)
            .texOffs(75, 20)
            .addBox(-6.0F, -3.0F, -2.0F, 1.0F, 2.0F, 9.0F)
            .texOffs(110, 46)
            .addBox(-6.0F, -2.0F, 7.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(0, 35)
            .addBox(-8.0F, -3.0F, 0.0F, 2.0F, 2.0F, 8.0F)
            .texOffs(78, 52)
            .addBox(-8.0F, -2.0F, 8.0F, 2.0F, 1.0F, 2.0F)
            .texOffs(36, 35)
            .addBox(-9.0F, -3.0F, 2.0F, 1.0F, 2.0F, 6.0F)
            .texOffs(87, 52)
            .addBox(-9.0F, -2.0F, 8.0F, 1.0F, 1.0F, 2.0F)
            .texOffs(35, 46)
            .addBox(-11.0F, -2.0F, 4.0F, 2.0F, 1.0F, 4.0F)
            .texOffs(94, 52)
            .addBox(-11.0F, -2.0F, 8.0F, 2.0F, 1.0F, 2.0F)
            .texOffs(48, 46)
            .addBox(-12.0F, -2.0F, 5.0F, 1.0F, 1.0F, 4.0F)
            .texOffs(59, 46)
            .addBox(-1.0F, -4.0F, -10.0F, 2.0F, 3.0F, 2.0F)
            .texOffs(0, 52)
            .addBox(-2.0F, -4.0F, -8.0F, 4.0F, 3.0F, 1.0F)
            .texOffs(11, 52)
            .addBox(-2.5F, -4.0F, -7.0F, 5.0F, 3.0F, 1.0F)
            .texOffs(70, 0)
            .addBox(-3.0F, -4.0F, -6.0F, 6.0F, 3.0F, 15.0F)
            .texOffs(68, 46)
            .addBox(-1.0F, -5.4F, -6.0F, 2.0F, 2.0F, 3.0F)
            .texOffs(51, 35)
            .addBox(-2.0F, -6.0F, -3.0F, 4.0F, 3.0F, 4.0F)
            .texOffs(85, 35)
            .addBox(-2.0F, -6.0F, 1.0F, 4.0F, 3.0F, 3.0F)
            .texOffs(100, 35)
            .addBox(-1.5F, -5.4F, 4.0F, 3.0F, 2.0F, 4.0F)
            .texOffs(103, 52)
            .addBox(-0.5F, -4.0F, -10.0F, 1.0F, 1.0F, 2.0F)
            .texOffs(110, 52)
            .addBox(-1.0F, -5.0F, -8.0F, 2.0F, 2.0F, 1.0F)
            .texOffs(117, 52)
            .addBox(-1.5F, -5.0F, -7.0F, 3.0F, 2.0F, 1.0F)
            .texOffs(79, 46)
            .addBox(-0.5F, -4.0F, -12.0F, 1.0F, 1.0F, 4.0F)
            .texOffs(0, 57)
            .addBox(-1.0F, -4.0F, -10.0F, 2.0F, 1.0F, 2.0F)
            .texOffs(68, 35)
            .addBox(-1.5F, -6.0F, 5.0F, 3.0F, 2.0F, 5.0F)
            .texOffs(24, 52)
            .addBox(0.5F, -6.0F, 6.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(33, 52)
            .addBox(-1.5F, -6.0F, 6.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(42, 52)
            .addBox(-1.0F, -4.0F, 7.0F, 2.0F, 1.0F, 3.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(9, 57)
            .addBox(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 1.0F)
            .texOffs(20, 57)
            .addBox(-4.0F, 0.0F, 0.0F, 8.0F, 1.0F, 1.0F)
            .texOffs(90, 46)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -5.0F, 10.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createOrion() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(122, 30)
            .addBox(-3.5F, -10.0F, -36.0F, 7.0F, 7.0F, 14.0F)
            .texOffs(0, 0)
            .addBox(-6.0F, -13.8F, -22.0F, 12.0F, 14.0F, 15.0F)
            .texOffs(55, 0)
            .addBox(-6.0F, -13.8F, -7.0F, 12.0F, 14.0F, 14.0F)
            .texOffs(108, 0)
            .addBox(-5.5F, -13.3F, 7.0F, 11.0F, 13.0F, 15.0F)
            .texOffs(161, 0)
            .addBox(-3.5F, -10.5F, 22.0F, 7.0F, 8.0F, 14.0F)
            .texOffs(214, 86)
            .addBox(-2.0F, -9.0F, -41.0F, 4.0F, 4.0F, 3.0F)
            .texOffs(43, 71)
            .addBox(-3.5F, -11.0F, -38.0F, 7.0F, 8.0F, 4.0F)
            .texOffs(165, 30)
            .addBox(5.0F, -12.0F, -1.0F, 15.0F, 2.0F, 15.0F)
            .texOffs(61, 53)
            .addBox(20.0F, -13.0F, 0.0F, 15.0F, 2.0F, 14.0F)
            .texOffs(159, 71)
            .addBox(35.0F, -13.0F, 1.0F, 14.0F, 2.0F, 9.0F)
            .texOffs(0, 97)
            .addBox(35.0F, -12.0F, 10.0F, 14.0F, 1.0F, 4.0F)
            .texOffs(0, 86)
            .addBox(49.0F, -14.0F, 2.0F, 15.0F, 2.0F, 8.0F)
            .texOffs(90, 97)
            .addBox(49.0F, -13.0F, 10.0F, 15.0F, 1.0F, 3.0F)
            .texOffs(0, 53)
            .addBox(-20.0F, -12.0F, -1.0F, 15.0F, 2.0F, 15.0F)
            .texOffs(120, 53)
            .addBox(-35.0F, -13.0F, 0.0F, 15.0F, 2.0F, 14.0F)
            .texOffs(206, 71)
            .addBox(-49.0F, -13.0F, 1.0F, 14.0F, 2.0F, 9.0F)
            .texOffs(37, 97)
            .addBox(-49.0F, -12.0F, 10.0F, 14.0F, 1.0F, 4.0F)
            .texOffs(47, 86)
            .addBox(-64.0F, -14.0F, 2.0F, 15.0F, 2.0F, 8.0F)
            .texOffs(127, 97)
            .addBox(-64.0F, -13.0F, 10.0F, 15.0F, 1.0F, 3.0F)
            .texOffs(0, 30)
            .addBox(-6.8F, -11.1F, -4.0F, 14.0F, 2.0F, 20.0F)
            .texOffs(69, 30)
            .addBox(-2.6F, -15.0F, 0.0F, 5.0F, 1.0F, 21.0F)
            .texOffs(66, 71)
            .addBox(-6.0F, -9.0F, -3.0F, 1.0F, 4.0F, 8.0F)
            .texOffs(185, 86)
            .addBox(-3.5F, -3.0F, -12.0F, 7.0F, 2.0F, 7.0F)
            .texOffs(94, 86)
            .addBox(-2.5F, -1.0F, -11.0F, 5.0F, 5.0F, 5.0F)
            .texOffs(164, 97)
            .addBox(-0.5F, 0.0F, -12.0F, 2.0F, 3.0F, 1.0F)
            .texOffs(240, 97)
            .addBox(-1.5F, 2.0F, -12.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(229, 86)
            .addBox(-0.5F, -8.0F, -45.0F, 1.0F, 1.0F, 6.0F)
            .texOffs(179, 53)
            .addBox(13.0F, -11.0F, 2.0F, 1.0F, 14.0F, 1.0F)
            .texOffs(171, 97)
            .addBox(12.5F, 2.0F, 1.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(184, 53)
            .addBox(-14.0F, -11.0F, 2.0F, 1.0F, 14.0F, 1.0F)
            .texOffs(180, 97)
            .addBox(-14.5F, 2.0F, 1.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(74, 97)
            .addBox(-1.0F, -1.0F, -14.0F, 1.0F, 4.0F, 1.0F)
            .texOffs(189, 97)
            .addBox(-1.5F, 2.0F, -14.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(245, 97)
            .addBox(63.0F, -13.0F, 6.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(250, 97)
            .addBox(-64.0F, -13.0F, 6.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(198, 97)
            .addBox(-3.0F, -12.0F, 21.0F, 6.0F, 2.0F, 1.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(189, 53).addBox(0.0F, -1.9F, 0.0F, 9.0F, 2.0F, 12.0F),
         PartPose.offsetAndRotation(-0.0F, -7.1F, 24.0F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(85, 71).addBox(9.0F, -1.9F, 3.0F, 8.0F, 2.0F, 10.0F),
         PartPose.offsetAndRotation(-0.0F, -7.1F, 24.0F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(115, 86).addBox(17.0F, -1.9F, 6.0F, 9.0F, 2.0F, 8.0F),
         PartPose.offsetAndRotation(-0.0F, -7.1F, 24.0F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(0, 71).addBox(-9.0F, -1.9F, 0.0F, 9.0F, 2.0F, 12.0F),
         PartPose.offsetAndRotation(-0.0F, -7.1F, 24.0F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r4",
         CubeListBuilder.create().texOffs(122, 71).addBox(-17.0F, -1.9F, 3.0F, 8.0F, 2.0F, 10.0F),
         PartPose.offsetAndRotation(-0.0F, -7.1F, 24.0F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r5",
         CubeListBuilder.create().texOffs(150, 86).addBox(-26.0F, -1.9F, 6.0F, 9.0F, 2.0F, 8.0F),
         PartPose.offsetAndRotation(-0.0F, -7.1F, 24.0F, -0.0F, -0.0F, 0.6981F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(213, 97)
            .addBox(-6.0F, -1.0F, 0.0F, 12.0F, 2.0F, 1.0F)
            .texOffs(0, 103)
            .addBox(-14.0F, 0.0F, 0.0F, 28.0F, 1.0F, 1.0F)
            .texOffs(79, 97)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -7.0F, 37.0F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createS70() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(101, 1)
            .addBox(-72.0F, -3.5F, 52.5F, 2.0F, 2.0F, 3.0F)
            .texOffs(101, 2)
            .addBox(-70.0F, -3.5F, 49.5F, 2.0F, 2.0F, 5.0F)
            .texOffs(101, 3)
            .addBox(-68.0F, -3.5F, 46.5F, 2.0F, 2.0F, 7.0F)
            .texOffs(102, 4)
            .addBox(-66.0F, -3.5F, 44.5F, 2.0F, 2.0F, 8.0F)
            .texOffs(103, 6)
            .addBox(-64.0F, -3.5F, 41.5F, 2.0F, 2.0F, 9.0F)
            .texOffs(103, 7)
            .addBox(-62.0F, -3.5F, 38.5F, 2.0F, 2.0F, 11.0F)
            .texOffs(103, 8)
            .addBox(-60.0F, -3.5F, 35.5F, 2.0F, 2.0F, 13.0F)
            .texOffs(103, 9)
            .addBox(-58.0F, -3.5F, 32.5F, 2.0F, 2.0F, 15.0F)
            .texOffs(104, 11)
            .addBox(-56.0F, -3.5F, 29.5F, 2.0F, 2.0F, 16.0F)
            .texOffs(104, 12)
            .addBox(-54.0F, -3.5F, 26.5F, 2.0F, 2.0F, 18.0F)
            .texOffs(105, 13)
            .addBox(-52.0F, -3.5F, 24.5F, 2.0F, 2.0F, 19.0F)
            .texOffs(105, 14)
            .addBox(-50.0F, -3.5F, 21.5F, 2.0F, 2.0F, 21.0F)
            .texOffs(106, 16)
            .addBox(-48.0F, -3.5F, 18.5F, 2.0F, 2.0F, 22.0F)
            .texOffs(106, 17)
            .addBox(-46.0F, -3.5F, 15.5F, 2.0F, 2.0F, 24.0F)
            .texOffs(106, 18)
            .addBox(-44.0F, -3.5F, 12.5F, 2.0F, 2.0F, 26.0F)
            .texOffs(106, 19)
            .addBox(-42.0F, -3.5F, 9.5F, 2.0F, 2.0F, 28.0F)
            .texOffs(107, 21)
            .addBox(-40.0F, -3.5F, 6.5F, 2.0F, 2.0F, 29.0F)
            .texOffs(108, 22)
            .addBox(-38.0F, -3.5F, 4.5F, 2.0F, 2.0F, 30.0F)
            .texOffs(108, 23)
            .addBox(-36.0F, -3.5F, 1.5F, 2.0F, 2.0F, 32.0F)
            .texOffs(108, 24)
            .addBox(-34.0F, -3.5F, -1.5F, 2.0F, 2.0F, 34.0F)
            .texOffs(109, 26)
            .addBox(-32.0F, -3.5F, -4.5F, 2.0F, 2.0F, 35.0F)
            .texOffs(107, 25)
            .addBox(-30.0F, -3.5F, -7.5F, 2.0F, 2.0F, 39.0F)
            .texOffs(104, 23)
            .addBox(-28.0F, -3.5F, -10.5F, 2.0F, 2.0F, 44.0F)
            .texOffs(101, 21)
            .addBox(-26.0F, -3.5F, -13.5F, 2.0F, 2.0F, 49.0F)
            .texOffs(98, 19)
            .addBox(-24.0F, -3.5F, -16.5F, 2.0F, 2.0F, 54.0F)
            .texOffs(97, 18)
            .addBox(-22.0F, -3.5F, -18.5F, 2.0F, 2.0F, 57.0F)
            .texOffs(94, 16)
            .addBox(-20.0F, -3.5F, -21.5F, 2.0F, 2.0F, 62.0F)
            .texOffs(91, 14)
            .addBox(-18.0F, -3.5F, -24.5F, 2.0F, 2.0F, 67.0F)
            .texOffs(88, 12)
            .addBox(-16.0F, -3.5F, -27.5F, 2.0F, 2.0F, 72.0F)
            .texOffs(85, 10)
            .addBox(-14.0F, -3.5F, -30.5F, 2.0F, 2.0F, 77.0F)
            .texOffs(84, 10)
            .addBox(-12.0F, -3.5F, -33.5F, 2.0F, 2.0F, 80.0F)
            .texOffs(83, 10)
            .addBox(-10.0F, -3.5F, -36.5F, 2.0F, 2.0F, 83.0F)
            .texOffs(82, 9)
            .addBox(-8.0F, -3.5F, -38.5F, 2.0F, 2.0F, 86.0F)
            .texOffs(81, 9)
            .addBox(-6.0F, -3.5F, -41.5F, 2.0F, 2.0F, 89.0F)
            .texOffs(80, 9)
            .addBox(-4.0F, -3.5F, -44.5F, 2.0F, 2.0F, 92.0F)
            .texOffs(78, 8)
            .addBox(-2.0F, -3.5F, -47.5F, 2.0F, 2.0F, 96.0F)
            .texOffs(80, 8)
            .addBox(0.0F, -3.5F, -47.5F, 2.0F, 2.0F, 96.0F)
            .texOffs(86, 9)
            .addBox(2.0F, -3.5F, -44.5F, 2.0F, 2.0F, 92.0F)
            .texOffs(91, 9)
            .addBox(4.0F, -3.5F, -41.5F, 2.0F, 2.0F, 89.0F)
            .texOffs(96, 9)
            .addBox(6.0F, -3.5F, -38.5F, 2.0F, 2.0F, 86.0F)
            .texOffs(102, 10)
            .addBox(8.0F, -3.5F, -35.5F, 2.0F, 2.0F, 82.0F)
            .texOffs(106, 10)
            .addBox(10.0F, -3.5F, -33.5F, 2.0F, 2.0F, 80.0F)
            .texOffs(111, 10)
            .addBox(12.0F, -3.5F, -30.5F, 2.0F, 2.0F, 77.0F)
            .texOffs(118, 12)
            .addBox(14.0F, -3.5F, -27.5F, 2.0F, 2.0F, 72.0F)
            .texOffs(125, 14)
            .addBox(16.0F, -3.5F, -24.5F, 2.0F, 2.0F, 67.0F)
            .texOffs(132, 16)
            .addBox(18.0F, -3.5F, -21.5F, 2.0F, 2.0F, 62.0F)
            .texOffs(139, 18)
            .addBox(20.0F, -3.5F, -18.5F, 2.0F, 2.0F, 57.0F)
            .texOffs(146, 20)
            .addBox(22.0F, -3.5F, -15.5F, 2.0F, 2.0F, 52.0F)
            .texOffs(152, 21)
            .addBox(24.0F, -3.5F, -12.5F, 2.0F, 2.0F, 48.0F)
            .texOffs(158, 23)
            .addBox(26.0F, -3.5F, -10.5F, 2.0F, 2.0F, 44.0F)
            .texOffs(165, 25)
            .addBox(28.0F, -3.5F, -7.5F, 2.0F, 2.0F, 39.0F)
            .texOffs(170, 25)
            .addBox(30.0F, -3.5F, -4.5F, 2.0F, 2.0F, 36.0F)
            .texOffs(174, 24)
            .addBox(32.0F, -3.5F, -1.5F, 2.0F, 2.0F, 34.0F)
            .texOffs(178, 23)
            .addBox(34.0F, -3.5F, 1.5F, 2.0F, 2.0F, 32.0F)
            .texOffs(182, 22)
            .addBox(36.0F, -3.5F, 4.5F, 2.0F, 2.0F, 30.0F)
            .texOffs(186, 21)
            .addBox(38.0F, -3.5F, 7.5F, 2.0F, 2.0F, 28.0F)
            .texOffs(188, 19)
            .addBox(40.0F, -3.5F, 9.5F, 2.0F, 2.0F, 28.0F)
            .texOffs(192, 18)
            .addBox(42.0F, -3.5F, 12.5F, 2.0F, 2.0F, 26.0F)
            .texOffs(196, 17)
            .addBox(44.0F, -3.5F, 15.5F, 2.0F, 2.0F, 24.0F)
            .texOffs(200, 16)
            .addBox(46.0F, -3.5F, 18.5F, 2.0F, 2.0F, 22.0F)
            .texOffs(203, 14)
            .addBox(48.0F, -3.5F, 21.5F, 2.0F, 2.0F, 21.0F)
            .texOffs(207, 13)
            .addBox(50.0F, -3.5F, 24.5F, 2.0F, 2.0F, 19.0F)
            .texOffs(211, 12)
            .addBox(52.0F, -3.5F, 27.5F, 2.0F, 2.0F, 17.0F)
            .texOffs(214, 11)
            .addBox(54.0F, -3.5F, 29.5F, 2.0F, 2.0F, 16.0F)
            .texOffs(217, 9)
            .addBox(56.0F, -3.5F, 32.5F, 2.0F, 2.0F, 15.0F)
            .texOffs(221, 8)
            .addBox(58.0F, -3.5F, 35.5F, 2.0F, 2.0F, 13.0F)
            .texOffs(225, 7)
            .addBox(60.0F, -3.5F, 38.5F, 2.0F, 2.0F, 11.0F)
            .texOffs(229, 6)
            .addBox(62.0F, -3.5F, 41.5F, 2.0F, 2.0F, 9.0F)
            .texOffs(232, 4)
            .addBox(64.0F, -3.5F, 44.5F, 2.0F, 2.0F, 8.0F)
            .texOffs(236, 3)
            .addBox(66.0F, -3.5F, 47.5F, 2.0F, 2.0F, 6.0F)
            .texOffs(240, 2)
            .addBox(68.0F, -3.5F, 50.5F, 2.0F, 2.0F, 4.0F)
            .texOffs(243, 1)
            .addBox(70.0F, -3.5F, 52.5F, 2.0F, 2.0F, 3.0F)
            .texOffs(173, 102)
            .addBox(-1.0038024F, -1.9412886F, -47.5F, 2.0076048F, 0.94128865F, 1.5F)
            .texOffs(174, 102)
            .addBox(-0.78296584F, -2.3073454F, -47.5F, 1.5659317F, 1.3073454F, 1.5F)
            .texOffs(173, 101)
            .addBox(-1.6628718F, -2.0717423F, -46.0F, 3.3257437F, 1.0717423F, 1.5F)
            .texOffs(173, 101)
            .addBox(-1.29704F, -2.4885309F, -46.0F, 2.59408F, 1.4885309F, 1.5F)
            .texOffs(172, 100)
            .addBox(-2.3463027F, -2.1929946F, -44.5F, 4.6926055F, 1.1929946F, 1.5F)
            .texOffs(173, 100)
            .addBox(-1.830116F, -2.656937F, -44.5F, 3.660232F, 1.6569369F, 1.5F)
            .texOffs(171, 98)
            .addBox(-3.0439272F, -2.3093526F, -43.0F, 6.0878544F, 1.3093525F, 1.5F)
            .texOffs(172, 98)
            .addBox(-2.3742633F, -2.818545F, -43.0F, 4.7485266F, 1.8185452F, 1.5F)
            .texOffs(171, 96)
            .addBox(-3.7517278F, -2.4223852F, -41.5F, 7.5034556F, 1.4223853F, 1.5F)
            .texOffs(172, 96)
            .addBox(-2.9263477F, -2.9755352F, -41.5F, 5.8526955F, 1.9755352F, 1.5F)
            .texOffs(170, 95)
            .addBox(-4.467502F, -2.5329123F, -40.0F, 8.935004F, 1.5329123F, 1.5F)
            .texOffs(171, 95)
            .addBox(-3.4846516F, -3.1290448F, -40.0F, 6.969303F, 2.1290448F, 1.5F)
            .texOffs(169, 94)
            .addBox(-5.1898484F, -2.641436F, -38.5F, 10.379697F, 1.6414361F, 1.5F)
            .texOffs(170, 94)
            .addBox(-4.048082F, -3.2797723F, -38.5F, 8.096164F, 2.2797723F, 1.5F)
            .texOffs(169, 92)
            .addBox(-5.9177947F, -2.7482963F, -37.0F, 11.835589F, 1.7482964F, 1.5F)
            .texOffs(170, 92)
            .addBox(-4.61588F, -3.4281893F, -37.0F, 9.23176F, 2.4281893F, 1.5F)
            .texOffs(168, 90)
            .addBox(-6.6506243F, -2.8537369F, -35.5F, 13.301249F, 1.8537369F, 1.5F)
            .texOffs(169, 90)
            .addBox(-5.187487F, -3.5746346F, -35.5F, 10.374974F, 2.5746346F, 1.5F)
            .texOffs(167, 89)
            .addBox(-7.3877873F, -2.957941F, -34.0F, 14.775575F, 1.957941F, 1.5F)
            .texOffs(169, 89)
            .addBox(-5.762474F, -3.7193627F, -34.0F, 11.524948F, 2.7193627F, 1.5F)
            .texOffs(166, 88)
            .addBox(-8.128847F, -3.061052F, -32.5F, 16.257694F, 2.061052F, 1.5F)
            .texOffs(168, 88)
            .addBox(-6.340501F, -3.8625724F, -32.5F, 12.681002F, 2.8625724F, 1.5F)
            .texOffs(166, 86)
            .addBox(-8.873449F, -3.1631842F, -31.0F, 17.746899F, 2.1631842F, 1.5F)
            .texOffs(168, 86)
            .addBox(-6.921291F, -4.0044227F, -31.0F, 13.842582F, 3.0044227F, 1.5F)
            .texOffs(165, 84)
            .addBox(-9.621301F, -3.264431F, -29.5F, 19.242601F, 2.264431F, 1.5F)
            .texOffs(167, 84)
            .addBox(-7.5046144F, -4.145043F, -29.5F, 15.009229F, 3.1450431F, 1.5F)
            .texOffs(164, 83)
            .addBox(-10.372152F, -3.36487F, -28.0F, 20.744305F, 2.36487F, 1.5F)
            .texOffs(166, 83)
            .addBox(-8.090279F, -4.2845416F, -28.0F, 16.180557F, 3.2845416F, 1.5F)
            .texOffs(165, 82)
            .addBox(-10.874281F, -3.4314137F, -26.5F, 21.748562F, 2.4314137F, 0.5F)
            .texOffs(167, 82)
            .addBox(-8.481939F, -4.376963F, -26.5F, 16.963879F, 3.3769634F, 0.5F)
            .texOffs(163, 78)
            .addBox(-8.71F, -6.8F, -26.0F, 17.42F, 5.8F, 4.0F)
            .texOffs(160, 74)
            .addBox(-11.5F, -5.176F, -22.0F, 23.0F, 4.176F, 4.0F)
            .texOffs(163, 74)
            .addBox(-8.97F, -6.8F, -22.0F, 17.94F, 5.8F, 4.0F)
            .texOffs(160, 70)
            .addBox(-11.833333F, -5.176F, -18.0F, 23.666666F, 4.176F, 4.0F)
            .texOffs(163, 70)
            .addBox(-9.23F, -6.8F, -18.0F, 18.46F, 5.8F, 4.0F)
            .texOffs(126, 32)
            .addBox(-12.0F, -5.176F, -14.0F, 24.0F, 4.176F, 38.0F)
            .texOffs(129, 32)
            .addBox(-9.36F, -6.8F, -14.0F, 18.72F, 5.8F, 38.0F)
            .texOffs(161, 30)
            .addBox(-11.942074F, -5.16128F, 24.0F, 23.884148F, 4.16128F, 3.0F)
            .texOffs(164, 30)
            .addBox(-9.314817F, -6.7795553F, 24.0F, 18.629635F, 5.7795553F, 3.0F)
            .texOffs(161, 26)
            .addBox(-11.502082F, -5.04947F, 27.0F, 23.004164F, 4.04947F, 3.0F)
            .texOffs(164, 26)
            .addBox(-8.971623F, -6.6242642F, 27.0F, 17.943247F, 5.6242642F, 3.0F)
            .texOffs(162, 24)
            .addBox(-10.739992F, -4.8558097F, 30.0F, 21.479984F, 3.85581F, 3.0F)
            .texOffs(165, 24)
            .addBox(-8.377194F, -6.3552914F, 30.0F, 16.754389F, 5.3552914F, 3.0F)
            .texOffs(163, 20)
            .addBox(-9.860007F, -4.63219F, 33.0F, 19.720015F, 3.6321902F, 3.0F)
            .texOffs(165, 20)
            .addBox(-7.690806F, -6.0447087F, 33.0F, 15.381612F, 5.0447087F, 3.0F)
            .texOffs(164, 18)
            .addBox(-9.0979185F, -4.43853F, 36.0F, 18.195837F, 3.43853F, 3.0F)
            .texOffs(166, 18)
            .addBox(-7.0963764F, -5.775736F, 36.0F, 14.192753F, 4.775736F, 3.0F)
            .texOffs(164, 14)
            .addBox(-8.657927F, -4.32672F, 39.0F, 17.315853F, 3.32672F, 3.0F)
            .texOffs(166, 14)
            .addBox(-6.7531824F, -5.6204443F, 39.0F, 13.506365F, 4.6204443F, 3.0F)
            .texOffs(360, 160)
            .addBox(-3.6075F, -4.8015F, 42.0F, 7.215F, 3.003F, 5.6F)
            .texOffs(360, 160)
            .addBox(-2.7495F, -6.0495F, 42.0F, 5.499F, 5.499F, 5.6F)
            .texOffs(360, 160)
            .addBox(-1.5015F, -6.9075F, 42.0F, 3.003F, 7.215F, 5.6F)
            .texOffs(420, 160)
            .addBox(-3.9775F, -4.9555F, 47.6F, 7.955F, 3.311F, 1.6F)
            .texOffs(420, 160)
            .addBox(-3.0315F, -6.3315F, 47.6F, 6.063F, 6.063F, 1.6F)
            .texOffs(420, 160)
            .addBox(-1.6555F, -7.2775F, 47.6F, 3.311F, 7.955F, 1.6F)
            .texOffs(360, 200)
            .addBox(-2.8675F, -4.4935F, 49.2F, 5.735F, 2.387F, 0.25F)
            .texOffs(360, 200)
            .addBox(-2.1855F, -5.4855F, 49.2F, 4.371F, 4.371F, 0.25F)
            .texOffs(360, 200)
            .addBox(-1.1935F, -6.1675F, 49.2F, 2.387F, 5.735F, 0.25F)
            .texOffs(420, 200)
            .addBox(-1.295F, -3.839F, 49.45F, 2.59F, 1.078F, 0.2F)
            .texOffs(420, 200)
            .addBox(-0.987F, -4.287F, 49.45F, 1.974F, 1.974F, 0.2F)
            .texOffs(420, 200)
            .addBox(-0.539F, -4.595F, 49.45F, 1.078F, 2.59F, 0.2F),
         PartPose.offset(0.0F, -10.6F, 0.0F)
      );
      var2.addOrReplaceChild(
         "gear_r",
         CubeListBuilder.create()
            .texOffs(300, 160)
            .addBox(-0.75F, -2.0F, -0.75F, 1.5F, 10.95F, 1.5F)
            .texOffs(320, 160)
            .addBox(-1.5F, 8.55F, -3.0F, 3.0F, 4.45F, 6.0F),
         PartPose.offset(18.0F, 0.0F, 14.0F)
      );
      var2.addOrReplaceChild(
         "gear_l",
         CubeListBuilder.create()
            .texOffs(300, 160)
            .addBox(-0.75F, -2.0F, -0.75F, 1.5F, 10.95F, 1.5F)
            .texOffs(320, 160)
            .addBox(-1.5F, 8.55F, -3.0F, 3.0F, 4.45F, 6.0F),
         PartPose.offset(-18.0F, 0.0F, 14.0F)
      );
      var2.addOrReplaceChild(
         "gear_n",
         CubeListBuilder.create()
            .texOffs(300, 160)
            .addBox(-0.75F, -2.0F, -0.75F, 1.5F, 10.95F, 1.5F)
            .texOffs(320, 160)
            .addBox(-1.5F, 8.55F, -3.0F, 3.0F, 4.45F, 6.0F),
         PartPose.offset(0.0F, 0.0F, -26.0F)
      );
      return WheelSwap.s70(var0, 512, 512);
   }

   public static LayerDefinition createLeleka100() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(100, 0)
            .addBox(-1.5F, -4.1F, -12.0F, 3.0F, 3.0F, 4.0F)
            .texOffs(62, 0)
            .addBox(-2.5F, -5.2F, -8.0F, 5.0F, 5.0F, 4.0F)
            .texOffs(81, 0)
            .addBox(-2.5F, -5.2F, -4.0F, 5.0F, 5.0F, 4.0F)
            .texOffs(76, 16)
            .addBox(-1.5F, -4.1F, 0.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(11, 37)
            .addBox(-0.5F, -4.0F, -13.0F, 1.0F, 2.0F, 1.0F)
            .texOffs(51, 31)
            .addBox(-1.5F, -4.0F, -12.0F, 3.0F, 3.0F, 1.0F)
            .texOffs(0, 16)
            .addBox(-2.5F, -2.0F, -8.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(89, 16)
            .addBox(-1.5F, 0.0F, -7.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(37, 37)
            .addBox(-0.5F, 1.0F, -8.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(42, 37)
            .addBox(-0.5F, 1.0F, -8.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(102, 16)
            .addBox(-0.5F, -4.0F, -16.0F, 1.0F, 1.0F, 5.0F)
            .texOffs(21, 16)
            .addBox(2.0F, -6.0F, -4.0F, 4.0F, 2.0F, 5.0F)
            .texOffs(0, 24)
            .addBox(6.0F, -6.0F, -4.0F, 3.0F, 2.0F, 4.0F)
            .texOffs(15, 24)
            .addBox(9.0F, -6.0F, -4.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(32, 24)
            .addBox(13.0F, -6.0F, -3.0F, 3.0F, 2.0F, 4.0F)
            .texOffs(40, 16)
            .addBox(-6.0F, -6.0F, -4.0F, 4.0F, 2.0F, 5.0F)
            .texOffs(47, 24)
            .addBox(-9.0F, -6.0F, -4.0F, 3.0F, 2.0F, 4.0F)
            .texOffs(62, 24)
            .addBox(-13.0F, -6.0F, -4.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(79, 24)
            .addBox(-16.0F, -6.0F, -3.0F, 3.0F, 2.0F, 4.0F)
            .texOffs(0, 0)
            .addBox(6.1F, -5.9F, -2.0F, 2.0F, 2.0F, 13.0F)
            .texOffs(0, 31)
            .addBox(6.0F, -6.0F, 7.0F, 2.0F, 2.0F, 3.0F)
            .texOffs(11, 31)
            .addBox(6.0F, -9.0F, 8.0F, 2.0F, 3.0F, 2.0F)
            .texOffs(31, 0)
            .addBox(-8.1F, -5.9F, -2.0F, 2.0F, 2.0F, 13.0F)
            .texOffs(20, 31)
            .addBox(-8.0F, -6.0F, 7.0F, 2.0F, 2.0F, 3.0F)
            .texOffs(31, 31)
            .addBox(-8.0F, -9.0F, 8.0F, 2.0F, 3.0F, 2.0F)
            .texOffs(60, 31)
            .addBox(-7.9F, -8.0F, 7.0F, 15.0F, 1.0F, 3.0F)
            .texOffs(59, 16)
            .addBox(-1.0F, -6.0F, -6.0F, 2.0F, 1.0F, 6.0F)
            .texOffs(94, 24)
            .addBox(-2.0F, 1.0F, -6.1F, 4.0F, 1.0F, 5.0F)
            .texOffs(16, 37)
            .addBox(0.5F, 0.0F, -4.1F, 1.0F, 2.0F, 1.0F)
            .texOffs(21, 37)
            .addBox(-1.5F, 0.0F, -4.1F, 1.0F, 2.0F, 1.0F)
            .texOffs(97, 31)
            .addBox(-0.5F, -8.4F, -1.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(47, 37)
            .addBox(15.0F, -7.0F, -2.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(52, 37)
            .addBox(-16.0F, -7.0F, -2.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(113, 24)
            .addBox(-2.0F, -5.0F, 1.0F, 4.0F, 3.0F, 3.0F)
            .texOffs(102, 31)
            .addBox(1.0F, -4.0F, 2.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(111, 31)
            .addBox(-2.0F, -4.0F, 2.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(0, 37)
            .addBox(-1.0F, -2.0F, 1.0F, 2.0F, 1.0F, 3.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(26, 37)
            .addBox(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 1.0F)
            .texOffs(57, 37)
            .addBox(-4.0F, 0.0F, 0.0F, 8.0F, 1.0F, 1.0F)
            .texOffs(40, 31)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -3.0F, 4.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createShark() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(46, 21)
            .addBox(-2.0F, -5.5F, -16.0F, 4.0F, 4.0F, 5.0F)
            .texOffs(82, 0)
            .addBox(-3.5F, -7.2F, -11.0F, 7.0F, 7.0F, 5.0F)
            .texOffs(0, 21)
            .addBox(-3.5F, -7.2F, -6.0F, 7.0F, 7.0F, 5.0F)
            .texOffs(25, 21)
            .addBox(-2.0F, -6.1F, -1.0F, 4.0F, 5.0F, 6.0F)
            .texOffs(20, 61)
            .addBox(-1.0F, -5.0F, -18.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(56, 53)
            .addBox(-2.0F, -6.0F, -16.0F, 4.0F, 4.0F, 1.0F)
            .texOffs(23, 34)
            .addBox(-3.0F, -2.0F, -11.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(48, 34)
            .addBox(-2.0F, 0.0F, -10.0F, 4.0F, 4.0F, 4.0F)
            .texOffs(45, 61)
            .addBox(-0.0F, 1.0F, -11.0F, 1.0F, 2.0F, 1.0F)
            .texOffs(75, 61)
            .addBox(-1.0F, 2.0F, -11.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(43, 53)
            .addBox(-0.5F, -5.0F, -21.0F, 1.0F, 1.0F, 5.0F)
            .texOffs(65, 21)
            .addBox(3.0F, -7.0F, -6.0F, 5.0F, 2.0F, 7.0F)
            .texOffs(65, 34)
            .addBox(8.0F, -8.0F, -5.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(59, 44)
            .addBox(14.0F, -8.0F, -5.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(80, 44)
            .addBox(19.0F, -8.0F, -4.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(90, 21)
            .addBox(-8.0F, -7.0F, -6.0F, 5.0F, 2.0F, 7.0F)
            .texOffs(90, 34)
            .addBox(-14.0F, -8.0F, -5.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(101, 44)
            .addBox(-19.0F, -8.0F, -5.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(0, 53)
            .addBox(-24.0F, -8.0F, -4.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(0, 0)
            .addBox(9.1F, -7.3F, -4.0F, 2.0F, 2.0F, 18.0F)
            .texOffs(115, 34)
            .addBox(9.0F, -9.0F, 9.0F, 2.0F, 4.0F, 4.0F)
            .texOffs(21, 53)
            .addBox(9.0F, -13.0F, 11.0F, 2.0F, 4.0F, 3.0F)
            .texOffs(41, 0)
            .addBox(-11.1F, -7.3F, -4.0F, 2.0F, 2.0F, 18.0F)
            .texOffs(0, 44)
            .addBox(-11.0F, -9.0F, 9.0F, 2.0F, 4.0F, 4.0F)
            .texOffs(32, 53)
            .addBox(-11.0F, -13.0F, 11.0F, 2.0F, 4.0F, 3.0F)
            .texOffs(67, 53)
            .addBox(-10.9F, -11.0F, 10.0F, 21.0F, 1.0F, 4.0F)
            .texOffs(0, 34)
            .addBox(-1.6F, -8.0F, -8.0F, 3.0F, 1.0F, 8.0F)
            .texOffs(13, 44)
            .addBox(-3.2F, 1.0F, -8.4F, 6.0F, 1.0F, 7.0F)
            .texOffs(50, 61)
            .addBox(1.3F, 0.0F, -5.4F, 1.0F, 2.0F, 1.0F)
            .texOffs(55, 61)
            .addBox(-2.3F, 0.0F, -5.4F, 1.0F, 2.0F, 1.0F)
            .texOffs(29, 61)
            .addBox(-0.5F, -10.4F, -2.1F, 1.0F, 3.0F, 1.0F)
            .texOffs(80, 61)
            .addBox(23.0F, -8.0F, -2.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(85, 61)
            .addBox(-24.0F, -8.0F, -2.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(40, 44)
            .addBox(-2.5F, -6.0F, 1.0F, 5.0F, 4.0F, 4.0F)
            .texOffs(118, 53)
            .addBox(1.5F, -5.0F, 2.0F, 1.0F, 2.0F, 3.0F)
            .texOffs(0, 61)
            .addBox(-2.5F, -5.0F, 2.0F, 1.0F, 2.0F, 3.0F)
            .texOffs(34, 61)
            .addBox(-1.0F, -2.0F, 2.0F, 2.0F, 1.0F, 3.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(60, 61)
            .addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F)
            .texOffs(90, 61)
            .addBox(-6.0F, 0.0F, 0.0F, 12.0F, 1.0F, 1.0F)
            .texOffs(9, 61)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -4.0F, 6.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createPd2() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(87, 46)
            .addBox(-2.0F, -5.4F, -18.0F, 4.0F, 4.0F, 7.0F)
            .texOffs(31, 30)
            .addBox(-3.5F, -7.0F, -11.0F, 7.0F, 7.0F, 7.0F)
            .texOffs(0, 30)
            .addBox(-3.5F, -7.0F, -4.0F, 7.0F, 7.0F, 8.0F)
            .texOffs(60, 30)
            .addBox(-3.0F, -7.0F, 4.0F, 6.0F, 7.0F, 7.0F)
            .texOffs(0, 61)
            .addBox(-2.0F, -5.4F, 11.0F, 4.0F, 4.0F, 7.0F)
            .texOffs(101, 100)
            .addBox(-1.0F, -5.0F, -20.0F, 2.0F, 2.0F, 1.0F)
            .texOffs(51, 92)
            .addBox(-2.0F, -6.0F, -19.0F, 4.0F, 4.0F, 2.0F)
            .texOffs(58, 73)
            .addBox(-3.0F, -2.0F, -12.0F, 6.0F, 2.0F, 6.0F)
            .texOffs(83, 73)
            .addBox(-2.0F, 0.0F, -11.0F, 4.0F, 4.0F, 4.0F)
            .texOffs(108, 100)
            .addBox(-0.0F, 1.0F, -12.0F, 1.0F, 2.0F, 1.0F)
            .texOffs(96, 107)
            .addBox(-1.0F, 2.0F, -12.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(64, 92)
            .addBox(-0.5F, -5.0F, -24.0F, 1.0F, 1.0F, 5.0F)
            .texOffs(50, 61)
            .addBox(3.0F, -7.0F, -5.0F, 6.0F, 2.0F, 8.0F)
            .texOffs(0, 73)
            .addBox(9.0F, -7.0F, -4.0F, 7.0F, 2.0F, 7.0F)
            .texOffs(21, 83)
            .addBox(16.0F, -8.0F, -4.0F, 6.0F, 2.0F, 5.0F)
            .texOffs(0, 107)
            .addBox(16.0F, -7.0F, 1.0F, 6.0F, 1.0F, 2.0F)
            .texOffs(77, 92)
            .addBox(22.0F, -8.0F, -3.0F, 7.0F, 2.0F, 4.0F)
            .texOffs(17, 107)
            .addBox(22.0F, -7.0F, 1.0F, 7.0F, 1.0F, 2.0F)
            .texOffs(79, 61)
            .addBox(-9.0F, -7.0F, -5.0F, 6.0F, 2.0F, 8.0F)
            .texOffs(29, 73)
            .addBox(-16.0F, -7.0F, -4.0F, 7.0F, 2.0F, 7.0F)
            .texOffs(44, 83)
            .addBox(-22.0F, -8.0F, -4.0F, 6.0F, 2.0F, 5.0F)
            .texOffs(36, 107)
            .addBox(-22.0F, -7.0F, 1.0F, 6.0F, 1.0F, 2.0F)
            .texOffs(100, 92)
            .addBox(-29.0F, -8.0F, -3.0F, 7.0F, 2.0F, 4.0F)
            .texOffs(53, 107)
            .addBox(-29.0F, -7.0F, 1.0F, 7.0F, 1.0F, 2.0F)
            .texOffs(0, 0)
            .addBox(12.1F, -5.1F, -14.0F, 2.0F, 2.0F, 27.0F)
            .texOffs(105, 83)
            .addBox(11.1F, -6.1F, -12.0F, 4.0F, 3.0F, 4.0F)
            .texOffs(0, 92)
            .addBox(11.1F, -6.1F, 10.0F, 4.0F, 3.0F, 4.0F)
            .texOffs(34, 100)
            .addBox(13.0F, -4.0F, -12.0F, 1.0F, 5.0F, 1.0F)
            .texOffs(65, 100)
            .addBox(12.5F, 0.0F, -12.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(39, 100)
            .addBox(13.0F, -4.0F, 9.0F, 1.0F, 5.0F, 1.0F)
            .texOffs(74, 100)
            .addBox(12.5F, 0.0F, 8.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(59, 0)
            .addBox(-14.1F, -5.1F, -14.0F, 2.0F, 2.0F, 27.0F)
            .texOffs(17, 92)
            .addBox(-15.1F, -6.1F, -12.0F, 4.0F, 3.0F, 4.0F)
            .texOffs(34, 92)
            .addBox(-15.1F, -6.1F, 10.0F, 4.0F, 3.0F, 4.0F)
            .texOffs(44, 100)
            .addBox(-14.0F, -4.0F, -12.0F, 1.0F, 5.0F, 1.0F)
            .texOffs(83, 100)
            .addBox(-14.5F, 0.0F, -12.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(49, 100)
            .addBox(-14.0F, -4.0F, 9.0F, 1.0F, 5.0F, 1.0F)
            .texOffs(92, 100)
            .addBox(-14.5F, 0.0F, 8.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(23, 61)
            .addBox(-1.7F, -8.0F, -8.0F, 3.0F, 1.0F, 10.0F)
            .texOffs(72, 107)
            .addBox(-1.3F, -6.0F, -17.0F, 3.0F, 2.0F, 1.0F)
            .texOffs(101, 107)
            .addBox(28.0F, -8.0F, -1.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(106, 107)
            .addBox(-29.0F, -8.0F, -1.0F, 1.0F, 1.0F, 1.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(100, 73).addBox(0.0F, -2.5F, -0.5F, 4.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-0.0F, -3.5F, 12.5F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(67, 83).addBox(4.0F, -2.5F, 1.5F, 4.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(-0.0F, -3.5F, 12.5F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(0, 100).addBox(8.0F, -2.5F, 2.5F, 4.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-0.0F, -3.5F, 12.5F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(0, 83).addBox(-4.0F, -2.5F, -0.5F, 4.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-0.0F, -3.5F, 12.5F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r4",
         CubeListBuilder.create().texOffs(86, 83).addBox(-8.0F, -2.5F, 1.5F, 4.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(-0.0F, -3.5F, 12.5F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r5",
         CubeListBuilder.create().texOffs(17, 100).addBox(-12.0F, -2.5F, 2.5F, 4.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-0.0F, -3.5F, 12.5F, -0.0F, -0.0F, 0.6981F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "rotor",
         CubeListBuilder.create()
            .texOffs(0, 111)
            .addBox(5.4F, -1.0F, -11.0F, 13.0F, 1.0F, 1.0F)
            .texOffs(87, 30)
            .addBox(11.6F, -1.0F, -17.3F, 1.0F, 1.0F, 13.0F)
            .texOffs(29, 111)
            .addBox(5.4F, -1.0F, 11.0F, 13.0F, 1.0F, 1.0F)
            .texOffs(0, 46)
            .addBox(11.6F, -1.0F, 4.7F, 1.0F, 1.0F, 13.0F)
            .texOffs(58, 111)
            .addBox(-18.8F, -1.0F, -11.0F, 13.0F, 1.0F, 1.0F)
            .texOffs(29, 46)
            .addBox(-12.6F, -1.0F, -17.3F, 1.0F, 1.0F, 13.0F)
            .texOffs(87, 111)
            .addBox(-18.8F, -1.0F, 11.0F, 13.0F, 1.0F, 1.0F)
            .texOffs(58, 46)
            .addBox(-12.6F, -1.0F, 4.7F, 1.0F, 1.0F, 13.0F),
         PartPose.offset(0.0F, -6.1F, 0.0F)
      );
      PartDefinition var4 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(81, 107)
            .addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F)
            .texOffs(0, 114)
            .addBox(-6.0F, 0.0F, 0.0F, 12.0F, 1.0F, 1.0F)
            .texOffs(54, 100)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -4.0F, -23.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createLiutyi() {
      return LiutyiMesh.create();
   }

   public static LayerDefinition createUj22() {
      return PlaneModels.createUj22();
   }

   public static LayerDefinition createRamIi() {
      return PlaneModels.createRamIi();
   }

   public static LayerDefinition createShahed101() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         SmoothFin.add(
               SmoothFin.add(
                     FuseUV.add(
                           FuseUV.add(
                                 FuseUV.add(
                                       FuseUV.add(
                                             FuseUV.add(CubeListBuilder.create().texOffs(36, 0), -2.25F, -4.5F, -12.0F, 4.5F, 4.5F, 22.5F).texOffs(36, 0),
                                             -2.4F,
                                             -4.65F,
                                             -18.0F,
                                             4.8F,
                                             4.8F,
                                             6.0F
                                          )
                                          .texOffs(36, 0),
                                       -1.95F,
                                       -4.2F,
                                       -21.75F,
                                       3.9F,
                                       3.9F,
                                       3.75F
                                    )
                                    .texOffs(36, 0),
                                 -1.35F,
                                 -3.6F,
                                 -24.75F,
                                 2.7F,
                                 2.7F,
                                 3.0F
                              )
                              .texOffs(0, 0),
                           -0.675F,
                           -2.9250002F,
                           -27.0F,
                           1.35F,
                           1.35F,
                           2.25F
                        )
                        .texOffs(36, 0)
                        .addBox(2.25F, -2.625F, -9.75F, 0.375F, 1.125F, 20.25F)
                        .texOffs(36, 0)
                        .addBox(-2.625F, -2.625F, -9.75F, 0.375F, 1.125F, 20.25F)
                        .texOffs(36, 0)
                        .addBox(2.625F, -2.625F, -9.1641F, 0.375F, 1.125F, 19.6406F)
                        .texOffs(36, 0)
                        .addBox(-3.0F, -2.625F, -9.1641F, 0.375F, 1.125F, 19.6406F)
                        .texOffs(36, 0)
                        .addBox(3.0F, -2.625F, -8.5781F, 0.375F, 1.125F, 19.0312F)
                        .texOffs(36, 0)
                        .addBox(-3.375F, -2.625F, -8.5781F, 0.375F, 1.125F, 19.0312F)
                        .texOffs(36, 0)
                        .addBox(3.375F, -2.625F, -7.9922F, 0.375F, 1.125F, 18.4219F)
                        .texOffs(36, 0)
                        .addBox(-3.75F, -2.625F, -7.9922F, 0.375F, 1.125F, 18.4219F)
                        .texOffs(36, 0)
                        .addBox(3.75F, -2.625F, -7.4062F, 0.375F, 1.125F, 17.8125F)
                        .texOffs(36, 0)
                        .addBox(-4.125F, -2.625F, -7.4062F, 0.375F, 1.125F, 17.8125F)
                        .texOffs(36, 0)
                        .addBox(4.125F, -2.625F, -6.8203F, 0.375F, 1.125F, 17.2031F)
                        .texOffs(36, 0)
                        .addBox(-4.5F, -2.625F, -6.8203F, 0.375F, 1.125F, 17.2031F)
                        .texOffs(36, 0)
                        .addBox(4.5F, -2.625F, -6.2344F, 0.375F, 1.125F, 16.5938F)
                        .texOffs(36, 0)
                        .addBox(-4.875F, -2.625F, -6.2344F, 0.375F, 1.125F, 16.5938F)
                        .texOffs(36, 0)
                        .addBox(4.875F, -2.625F, -5.6484F, 0.375F, 1.125F, 15.9844F)
                        .texOffs(36, 0)
                        .addBox(-5.25F, -2.625F, -5.6484F, 0.375F, 1.125F, 15.9844F)
                        .texOffs(36, 0)
                        .addBox(5.25F, -2.625F, -5.0625F, 0.375F, 1.125F, 15.375F)
                        .texOffs(36, 0)
                        .addBox(-5.625F, -2.625F, -5.0625F, 0.375F, 1.125F, 15.375F)
                        .texOffs(36, 0)
                        .addBox(5.625F, -2.625F, -4.4766F, 0.375F, 1.125F, 14.7656F)
                        .texOffs(36, 0)
                        .addBox(-6.0F, -2.625F, -4.4766F, 0.375F, 1.125F, 14.7656F)
                        .texOffs(36, 0)
                        .addBox(6.0F, -2.625F, -3.8906F, 0.375F, 1.125F, 14.1562F)
                        .texOffs(36, 0)
                        .addBox(-6.375F, -2.625F, -3.8906F, 0.375F, 1.125F, 14.1562F)
                        .texOffs(36, 0)
                        .addBox(6.375F, -2.625F, -3.3047F, 0.375F, 1.125F, 13.5469F)
                        .texOffs(36, 0)
                        .addBox(-6.75F, -2.625F, -3.3047F, 0.375F, 1.125F, 13.5469F)
                        .texOffs(36, 0)
                        .addBox(6.75F, -2.625F, -2.7188F, 0.375F, 1.125F, 12.9375F)
                        .texOffs(36, 0)
                        .addBox(-7.125F, -2.625F, -2.7188F, 0.375F, 1.125F, 12.9375F)
                        .texOffs(36, 0)
                        .addBox(7.125F, -2.625F, -2.1328F, 0.375F, 1.125F, 12.3281F)
                        .texOffs(36, 0)
                        .addBox(-7.5F, -2.625F, -2.1328F, 0.375F, 1.125F, 12.3281F)
                        .texOffs(36, 0)
                        .addBox(7.5F, -2.625F, -1.5469F, 0.375F, 1.125F, 11.7188F)
                        .texOffs(36, 0)
                        .addBox(-7.875F, -2.625F, -1.5469F, 0.375F, 1.125F, 11.7188F)
                        .texOffs(36, 0)
                        .addBox(7.875F, -2.625F, -0.9609F, 0.375F, 1.125F, 11.1094F)
                        .texOffs(36, 0)
                        .addBox(-8.25F, -2.625F, -0.9609F, 0.375F, 1.125F, 11.1094F)
                        .texOffs(36, 0)
                        .addBox(8.25F, -2.625F, -0.375F, 0.375F, 1.125F, 10.5F)
                        .texOffs(36, 0)
                        .addBox(-8.625F, -2.625F, -0.375F, 0.375F, 1.125F, 10.5F)
                        .texOffs(36, 0)
                        .addBox(8.625F, -2.625F, 0.2109F, 0.375F, 1.125F, 9.8906F)
                        .texOffs(36, 0)
                        .addBox(-9.0F, -2.625F, 0.2109F, 0.375F, 1.125F, 9.8906F)
                        .texOffs(36, 0)
                        .addBox(9.0F, -2.625F, 0.7969F, 0.375F, 1.125F, 9.2812F)
                        .texOffs(36, 0)
                        .addBox(-9.375F, -2.625F, 0.7969F, 0.375F, 1.125F, 9.2812F)
                        .texOffs(36, 0)
                        .addBox(9.375F, -2.625F, 1.3828F, 0.375F, 1.125F, 8.6719F)
                        .texOffs(36, 0)
                        .addBox(-9.75F, -2.625F, 1.3828F, 0.375F, 1.125F, 8.6719F)
                        .texOffs(36, 0)
                        .addBox(9.75F, -2.625F, 1.9688F, 0.375F, 1.125F, 8.0625F)
                        .texOffs(36, 0)
                        .addBox(-10.125F, -2.625F, 1.9688F, 0.375F, 1.125F, 8.0625F)
                        .texOffs(36, 0)
                        .addBox(10.125F, -2.625F, 2.5547F, 0.375F, 1.125F, 7.4531F)
                        .texOffs(36, 0)
                        .addBox(-10.5F, -2.625F, 2.5547F, 0.375F, 1.125F, 7.4531F)
                        .texOffs(36, 0)
                        .addBox(10.5F, -2.625F, 3.1406F, 0.375F, 1.125F, 6.8438F)
                        .texOffs(36, 0)
                        .addBox(-10.875F, -2.625F, 3.1406F, 0.375F, 1.125F, 6.8438F)
                        .texOffs(36, 0)
                        .addBox(10.875F, -2.625F, 3.7266F, 0.375F, 1.125F, 6.2344F)
                        .texOffs(36, 0)
                        .addBox(-11.25F, -2.625F, 3.7266F, 0.375F, 1.125F, 6.2344F)
                        .texOffs(36, 0)
                        .addBox(11.25F, -2.625F, 4.3125F, 0.375F, 1.125F, 5.625F)
                        .texOffs(36, 0)
                        .addBox(-11.625F, -2.625F, 4.3125F, 0.375F, 1.125F, 5.625F)
                        .texOffs(36, 0)
                        .addBox(11.625F, -2.625F, 4.8984F, 0.375F, 1.125F, 5.0156F)
                        .texOffs(36, 0)
                        .addBox(-12.0F, -2.625F, 4.8984F, 0.375F, 1.125F, 5.0156F)
                        .texOffs(36, 0)
                        .addBox(12.0F, -2.625F, 5.4844F, 0.375F, 1.125F, 4.4062F)
                        .texOffs(36, 0)
                        .addBox(-12.375F, -2.625F, 5.4844F, 0.375F, 1.125F, 4.4062F)
                        .texOffs(36, 0)
                        .addBox(12.375F, -2.625F, 6.0703F, 0.375F, 1.125F, 3.7969F)
                        .texOffs(36, 0)
                        .addBox(-12.75F, -2.625F, 6.0703F, 0.375F, 1.125F, 3.7969F)
                        .texOffs(36, 0)
                        .addBox(12.75F, -2.625F, 6.6562F, 0.375F, 1.125F, 3.1875F)
                        .texOffs(36, 0)
                        .addBox(-13.125F, -2.625F, 6.6562F, 0.375F, 1.125F, 3.1875F)
                        .texOffs(36, 0)
                        .addBox(13.125F, -2.625F, 7.2422F, 0.375F, 1.125F, 2.5781F)
                        .texOffs(36, 0)
                        .addBox(-13.5F, -2.625F, 7.2422F, 0.375F, 1.125F, 2.5781F)
                        .texOffs(36, 0)
                        .addBox(13.5F, -2.625F, 7.8281F, 0.375F, 1.125F, 1.9688F)
                        .texOffs(36, 0)
                        .addBox(-13.875F, -2.625F, 7.8281F, 0.375F, 1.125F, 1.9688F)
                        .texOffs(36, 0)
                        .addBox(13.875F, -2.625F, 8.4141F, 0.375F, 1.125F, 1.3594F)
                        .texOffs(36, 0)
                        .addBox(-14.25F, -2.625F, 8.4141F, 0.375F, 1.125F, 1.3594F)
                        .texOffs(0, 0),
                     13.8F,
                     -5.719F,
                     5.719F,
                     1.05F,
                     6.188F,
                     4.781F
                  )
                  .texOffs(0, 0),
               -14.85F,
               -5.719F,
               5.719F,
               1.05F,
               6.188F,
               4.781F
            )
            .texOffs(0, 0)
            .addBox(-1.5F, -3.75F, 10.5F, 3.0F, 3.0F, 2.625F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(34, 75).addBox(-1.2F, -2.0F, 0.0F, 1.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(105, 75).addBox(-1.2F, -4.0F, 1.0F, 1.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(47, 75).addBox(-0.8F, -2.0F, 0.0F, 1.0F, 2.0F, 5.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(116, 75).addBox(-0.8F, -4.0F, 1.0F, 1.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(145, 84)
            .addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F)
            .texOffs(160, 84)
            .addBox(-7.0F, 0.0F, 0.0F, 14.0F, 1.0F, 1.0F)
            .texOffs(11, 84)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, -2.25F, 13.875F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createShahed107() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         FuseUV.add(
            SmoothFin.add(
                  SmoothFin.add(
                        FuseUV.add(
                              FuseUV.add(
                                    FuseUV.add(
                                          FuseUV.add(
                                                FuseUV.add(CubeListBuilder.create().texOffs(30, 0), -1.86F, -3.1999998F, -9.92F, 3.72F, 3.72F, 18.6F)
                                                   .texOffs(30, 0),
                                                -1.984F,
                                                -3.324F,
                                                -14.88F,
                                                3.968F,
                                                3.968F,
                                                4.96F
                                             )
                                             .texOffs(30, 0),
                                          -1.612F,
                                          -2.9520001F,
                                          -17.98F,
                                          3.224F,
                                          3.224F,
                                          3.1F
                                       )
                                       .texOffs(30, 0),
                                    -1.116F,
                                    -2.4559999F,
                                    -20.46F,
                                    2.232F,
                                    2.232F,
                                    2.48F
                                 )
                                 .texOffs(0, 0),
                              -0.558F,
                              -1.8979998F,
                              -22.32F,
                              1.116F,
                              1.116F,
                              1.86F
                           )
                           .texOffs(30, 0)
                           .addBox(1.86F, -1.6500001F, -8.06F, 0.31F, 0.93F, 16.74F)
                           .texOffs(30, 0)
                           .addBox(-2.17F, -1.6500001F, -8.06F, 0.31F, 0.93F, 16.74F)
                           .texOffs(30, 0)
                           .addBox(2.17F, -1.6500001F, -7.5756F, 0.31F, 0.93F, 16.2362F)
                           .texOffs(30, 0)
                           .addBox(-2.48F, -1.6500001F, -7.5756F, 0.31F, 0.93F, 16.2362F)
                           .texOffs(30, 0)
                           .addBox(2.48F, -1.6500001F, -7.0912F, 0.31F, 0.93F, 15.7325F)
                           .texOffs(30, 0)
                           .addBox(-2.79F, -1.6500001F, -7.0912F, 0.31F, 0.93F, 15.7325F)
                           .texOffs(30, 0)
                           .addBox(2.79F, -1.6500001F, -6.6069F, 0.31F, 0.93F, 15.2287F)
                           .texOffs(30, 0)
                           .addBox(-3.1F, -1.6500001F, -6.6069F, 0.31F, 0.93F, 15.2287F)
                           .texOffs(30, 0)
                           .addBox(3.1F, -1.6500001F, -6.1225F, 0.31F, 0.93F, 14.725F)
                           .texOffs(30, 0)
                           .addBox(-3.41F, -1.6500001F, -6.1225F, 0.31F, 0.93F, 14.725F)
                           .texOffs(30, 0)
                           .addBox(3.41F, -1.6500001F, -5.6381F, 0.31F, 0.93F, 14.2212F)
                           .texOffs(30, 0)
                           .addBox(-3.72F, -1.6500001F, -5.6381F, 0.31F, 0.93F, 14.2212F)
                           .texOffs(30, 0)
                           .addBox(3.72F, -1.6500001F, -5.1537F, 0.31F, 0.93F, 13.7175F)
                           .texOffs(30, 0)
                           .addBox(-4.03F, -1.6500001F, -5.1537F, 0.31F, 0.93F, 13.7175F)
                           .texOffs(30, 0)
                           .addBox(4.03F, -1.6500001F, -4.6694F, 0.31F, 0.93F, 13.2137F)
                           .texOffs(30, 0)
                           .addBox(-4.34F, -1.6500001F, -4.6694F, 0.31F, 0.93F, 13.2137F)
                           .texOffs(30, 0)
                           .addBox(4.34F, -1.6500001F, -4.185F, 0.31F, 0.93F, 12.71F)
                           .texOffs(30, 0)
                           .addBox(-4.65F, -1.6500001F, -4.185F, 0.31F, 0.93F, 12.71F)
                           .texOffs(30, 0)
                           .addBox(4.65F, -1.6500001F, -3.7006F, 0.31F, 0.93F, 12.2063F)
                           .texOffs(30, 0)
                           .addBox(-4.96F, -1.6500001F, -3.7006F, 0.31F, 0.93F, 12.2063F)
                           .texOffs(30, 0)
                           .addBox(4.96F, -1.6500001F, -3.2163F, 0.31F, 0.93F, 11.7025F)
                           .texOffs(30, 0)
                           .addBox(-5.27F, -1.6500001F, -3.2163F, 0.31F, 0.93F, 11.7025F)
                           .texOffs(30, 0)
                           .addBox(5.27F, -1.6500001F, -2.7319F, 0.31F, 0.93F, 11.1988F)
                           .texOffs(30, 0)
                           .addBox(-5.58F, -1.6500001F, -2.7319F, 0.31F, 0.93F, 11.1988F)
                           .texOffs(30, 0)
                           .addBox(5.58F, -1.6500001F, -2.2475F, 0.31F, 0.93F, 10.695F)
                           .texOffs(30, 0)
                           .addBox(-5.89F, -1.6500001F, -2.2475F, 0.31F, 0.93F, 10.695F)
                           .texOffs(30, 0)
                           .addBox(5.89F, -1.6500001F, -1.7631F, 0.31F, 0.93F, 10.1913F)
                           .texOffs(30, 0)
                           .addBox(-6.2F, -1.6500001F, -1.7631F, 0.31F, 0.93F, 10.1913F)
                           .texOffs(30, 0)
                           .addBox(6.2F, -1.6500001F, -1.2788F, 0.31F, 0.93F, 9.6875F)
                           .texOffs(30, 0)
                           .addBox(-6.51F, -1.6500001F, -1.2788F, 0.31F, 0.93F, 9.6875F)
                           .texOffs(30, 0)
                           .addBox(6.51F, -1.6500001F, -0.7944F, 0.31F, 0.93F, 9.1837F)
                           .texOffs(30, 0)
                           .addBox(-6.82F, -1.6500001F, -0.7944F, 0.31F, 0.93F, 9.1837F)
                           .texOffs(30, 0)
                           .addBox(6.82F, -1.6500001F, -0.31F, 0.31F, 0.93F, 8.68F)
                           .texOffs(30, 0)
                           .addBox(-7.13F, -1.6500001F, -0.31F, 0.31F, 0.93F, 8.68F)
                           .texOffs(30, 0)
                           .addBox(7.13F, -1.6500001F, 0.1744F, 0.31F, 0.93F, 8.1762F)
                           .texOffs(30, 0)
                           .addBox(-7.44F, -1.6500001F, 0.1744F, 0.31F, 0.93F, 8.1762F)
                           .texOffs(30, 0)
                           .addBox(7.44F, -1.6500001F, 0.6587F, 0.31F, 0.93F, 7.6725F)
                           .texOffs(30, 0)
                           .addBox(-7.75F, -1.6500001F, 0.6587F, 0.31F, 0.93F, 7.6725F)
                           .texOffs(30, 0)
                           .addBox(7.75F, -1.6500001F, 1.1431F, 0.31F, 0.93F, 7.1688F)
                           .texOffs(30, 0)
                           .addBox(-8.06F, -1.6500001F, 1.1431F, 0.31F, 0.93F, 7.1688F)
                           .texOffs(30, 0)
                           .addBox(8.06F, -1.6500001F, 1.6275F, 0.31F, 0.93F, 6.665F)
                           .texOffs(30, 0)
                           .addBox(-8.37F, -1.6500001F, 1.6275F, 0.31F, 0.93F, 6.665F)
                           .texOffs(30, 0)
                           .addBox(8.37F, -1.6500001F, 2.1119F, 0.31F, 0.93F, 6.1612F)
                           .texOffs(30, 0)
                           .addBox(-8.68F, -1.6500001F, 2.1119F, 0.31F, 0.93F, 6.1612F)
                           .texOffs(30, 0)
                           .addBox(8.68F, -1.6500001F, 2.5962F, 0.31F, 0.93F, 5.6575F)
                           .texOffs(30, 0)
                           .addBox(-8.99F, -1.6500001F, 2.5962F, 0.31F, 0.93F, 5.6575F)
                           .texOffs(30, 0)
                           .addBox(8.99F, -1.6500001F, 3.0806F, 0.31F, 0.93F, 5.1537F)
                           .texOffs(30, 0)
                           .addBox(-9.3F, -1.6500001F, 3.0806F, 0.31F, 0.93F, 5.1537F)
                           .texOffs(30, 0)
                           .addBox(9.3F, -1.6500001F, 3.565F, 0.31F, 0.93F, 4.65F)
                           .texOffs(30, 0)
                           .addBox(-9.61F, -1.6500001F, 3.565F, 0.31F, 0.93F, 4.65F)
                           .texOffs(30, 0)
                           .addBox(9.61F, -1.6500001F, 4.0494F, 0.31F, 0.93F, 4.1463F)
                           .texOffs(30, 0)
                           .addBox(-9.92F, -1.6500001F, 4.0494F, 0.31F, 0.93F, 4.1463F)
                           .texOffs(30, 0)
                           .addBox(9.92F, -1.6500001F, 4.5338F, 0.31F, 0.93F, 3.6425F)
                           .texOffs(30, 0)
                           .addBox(-10.23F, -1.6500001F, 4.5338F, 0.31F, 0.93F, 3.6425F)
                           .texOffs(30, 0)
                           .addBox(10.23F, -1.6500001F, 5.0181F, 0.31F, 0.93F, 3.1387F)
                           .texOffs(30, 0)
                           .addBox(-10.54F, -1.6500001F, 5.0181F, 0.31F, 0.93F, 3.1387F)
                           .texOffs(30, 0)
                           .addBox(10.54F, -1.6500001F, 5.5025F, 0.31F, 0.93F, 2.635F)
                           .texOffs(30, 0)
                           .addBox(-10.85F, -1.6500001F, 5.5025F, 0.31F, 0.93F, 2.635F)
                           .texOffs(30, 0)
                           .addBox(10.85F, -1.6500001F, 5.9869F, 0.31F, 0.93F, 2.1313F)
                           .texOffs(30, 0)
                           .addBox(-11.16F, -1.6500001F, 5.9869F, 0.31F, 0.93F, 2.1313F)
                           .texOffs(30, 0)
                           .addBox(11.16F, -1.6500001F, 6.4713F, 0.31F, 0.93F, 1.6275F)
                           .texOffs(30, 0)
                           .addBox(-11.47F, -1.6500001F, 6.4713F, 0.31F, 0.93F, 1.6275F)
                           .texOffs(30, 0)
                           .addBox(11.47F, -1.6500001F, 6.9556F, 0.31F, 0.93F, 1.1238F)
                           .texOffs(30, 0)
                           .addBox(-11.78F, -1.6500001F, 6.9556F, 0.31F, 0.93F, 1.1238F)
                           .texOffs(0, 0),
                        11.408F,
                        -4.207F,
                        4.728F,
                        0.868F,
                        5.115F,
                        3.952F
                     )
                     .texOffs(0, 0),
                  -12.276F,
                  -4.207F,
                  4.728F,
                  0.868F,
                  5.115F,
                  3.952F
               )
               .texOffs(0, 0),
            -1.24F,
            -2.58F,
            8.68F,
            2.48F,
            2.48F,
            2.17F
         ),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(60, 108).addBox(-1.0F, -2.0F, 0.0F, 1.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(71, 108).addBox(-1.0F, -4.0F, 1.0F, 1.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, -0.0F, -0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(82, 108).addBox(-1.0F, -2.0F, 0.0F, 1.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(93, 108).addBox(-1.0F, -4.0F, 1.0F, 1.0F, 2.0F, 4.0F),
         PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, -0.0F, -0.0F, -0.3142F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(87, 122)
            .addBox(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 1.0F)
            .texOffs(98, 122)
            .addBox(-5.0F, 0.0F, 0.0F, 10.0F, 1.0F, 1.0F)
            .texOffs(91, 116)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, -1.34F, 11.47F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createShahed129() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(189, 0)
            .addBox(-4.0F, -12.3F, -43.0F, 8.0F, 9.0F, 17.0F)
            .texOffs(65, 0)
            .addBox(-7.0F, -16.1F, -26.0F, 14.0F, 16.0F, 17.0F)
            .texOffs(0, 0)
            .addBox(-7.0F, -16.1F, -9.0F, 14.0F, 16.0F, 18.0F)
            .texOffs(128, 0)
            .addBox(-6.5F, -15.6F, 9.0F, 13.0F, 15.0F, 17.0F)
            .texOffs(0, 35)
            .addBox(-4.0F, -12.3F, 26.0F, 8.0F, 9.0F, 17.0F)
            .texOffs(164, 118)
            .addBox(-2.5F, -11.0F, -49.0F, 5.0F, 5.0F, 4.0F)
            .texOffs(198, 83)
            .addBox(-4.0F, -14.0F, -45.0F, 8.0F, 10.0F, 4.0F)
            .texOffs(0, 62)
            .addBox(6.0F, -15.0F, -1.0F, 17.0F, 2.0F, 18.0F)
            .texOffs(142, 62)
            .addBox(23.0F, -15.0F, 0.0F, 16.0F, 2.0F, 17.0F)
            .texOffs(86, 103)
            .addBox(39.0F, -16.0F, 1.0F, 17.0F, 2.0F, 11.0F)
            .texOffs(0, 131)
            .addBox(39.0F, -15.0F, 12.0F, 17.0F, 1.0F, 4.0F)
            .texOffs(41, 118)
            .addBox(56.0F, -16.0F, 3.0F, 16.0F, 2.0F, 9.0F)
            .texOffs(43, 131)
            .addBox(56.0F, -15.0F, 12.0F, 16.0F, 1.0F, 4.0F)
            .texOffs(71, 62)
            .addBox(-23.0F, -15.0F, -1.0F, 17.0F, 2.0F, 18.0F)
            .texOffs(0, 83)
            .addBox(-39.0F, -15.0F, 0.0F, 16.0F, 2.0F, 17.0F)
            .texOffs(143, 103)
            .addBox(-56.0F, -16.0F, 1.0F, 17.0F, 2.0F, 11.0F)
            .texOffs(84, 131)
            .addBox(-56.0F, -15.0F, 12.0F, 17.0F, 1.0F, 4.0F)
            .texOffs(92, 118)
            .addBox(-72.0F, -16.0F, 3.0F, 16.0F, 2.0F, 9.0F)
            .texOffs(127, 131)
            .addBox(-72.0F, -15.0F, 12.0F, 16.0F, 1.0F, 4.0F)
            .texOffs(114, 35)
            .addBox(-8.4F, -13.1F, -4.0F, 17.0F, 2.0F, 23.0F)
            .texOffs(51, 35)
            .addBox(-3.1F, -17.0F, 0.0F, 6.0F, 1.0F, 25.0F)
            .texOffs(175, 83)
            .addBox(-7.0F, -11.0F, -4.0F, 1.0F, 5.0F, 10.0F)
            .texOffs(183, 118)
            .addBox(-3.5F, -3.0F, -14.0F, 7.0F, 2.0F, 7.0F)
            .texOffs(143, 118)
            .addBox(-2.5F, -1.0F, -13.0F, 5.0F, 5.0F, 5.0F)
            .texOffs(184, 131)
            .addBox(-0.5F, 0.0F, -14.0F, 2.0F, 3.0F, 1.0F)
            .texOffs(31, 137)
            .addBox(-1.5F, 2.0F, -14.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(212, 118)
            .addBox(-0.5F, -10.0F, -54.0F, 1.0F, 1.0F, 7.0F)
            .texOffs(67, 83)
            .addBox(15.0F, -13.0F, 2.0F, 1.0F, 16.0F, 1.0F)
            .texOffs(191, 131)
            .addBox(14.5F, 2.0F, 1.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(72, 83)
            .addBox(-16.0F, -13.0F, 2.0F, 1.0F, 16.0F, 1.0F)
            .texOffs(200, 131)
            .addBox(-16.5F, 2.0F, 1.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(168, 131)
            .addBox(-1.0F, -1.0F, -17.0F, 1.0F, 4.0F, 1.0F)
            .texOffs(209, 131)
            .addBox(-1.5F, 2.0F, -17.5F, 2.0F, 2.0F, 2.0F)
            .texOffs(36, 137)
            .addBox(71.0F, -15.0F, 7.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(41, 137)
            .addBox(-72.0F, -15.0F, 7.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(218, 131)
            .addBox(-3.4F, -13.0F, 25.0F, 7.0F, 2.0F, 1.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(77, 83).addBox(0.0F, -1.5F, 0.2F, 10.0F, 2.0F, 14.0F),
         PartPose.offsetAndRotation(-0.0F, -8.5F, 28.8F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(0, 103).addBox(10.0F, -1.5F, 3.2F, 9.0F, 2.0F, 12.0F),
         PartPose.offsetAndRotation(-0.0F, -8.5F, 28.8F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(200, 103).addBox(19.0F, -1.5F, 6.2F, 10.0F, 2.0F, 10.0F),
         PartPose.offsetAndRotation(-0.0F, -8.5F, 28.8F, -0.0F, -0.0F, -0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(126, 83).addBox(-10.0F, -1.5F, 0.2F, 10.0F, 2.0F, 14.0F),
         PartPose.offsetAndRotation(-0.0F, -8.5F, 28.8F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r4",
         CubeListBuilder.create().texOffs(43, 103).addBox(-19.0F, -1.5F, 3.2F, 9.0F, 2.0F, 12.0F),
         PartPose.offsetAndRotation(-0.0F, -8.5F, 28.8F, -0.0F, -0.0F, 0.6981F)
      );
      var2.addOrReplaceChild(
         "body_r5",
         CubeListBuilder.create().texOffs(0, 118).addBox(-29.0F, -1.5F, 6.2F, 10.0F, 2.0F, 10.0F),
         PartPose.offsetAndRotation(-0.0F, -8.5F, 28.8F, -0.0F, -0.0F, 0.6981F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(0, 137)
            .addBox(-7.0F, -1.0F, 0.0F, 14.0F, 2.0F, 1.0F)
            .texOffs(46, 137)
            .addBox(-16.0F, 0.0F, 0.0F, 32.0F, 1.0F, 1.0F)
            .texOffs(173, 131)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -8.0F, 44.0F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createBayraktarTb2() {
      return HqModels.bayraktar();
   }

   public static LayerDefinition createFuria() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(100, 0)
            .addBox(-1.5F, -4.1F, -12.0F, 3.0F, 3.0F, 4.0F)
            .texOffs(62, 0)
            .addBox(-2.5F, -5.2F, -8.0F, 5.0F, 5.0F, 4.0F)
            .texOffs(81, 0)
            .addBox(-2.5F, -5.2F, -4.0F, 5.0F, 5.0F, 4.0F)
            .texOffs(80, 16)
            .addBox(-1.5F, -4.1F, 0.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(20, 38)
            .addBox(-0.5F, -4.0F, -13.0F, 1.0F, 2.0F, 1.0F)
            .texOffs(63, 31)
            .addBox(-1.5F, -4.0F, -12.0F, 3.0F, 3.0F, 1.0F)
            .texOffs(0, 16)
            .addBox(-2.5F, -2.0F, -8.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(93, 16)
            .addBox(-1.5F, 0.0F, -7.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(46, 38)
            .addBox(-0.5F, 1.0F, -8.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(51, 38)
            .addBox(-0.5F, 1.0F, -8.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(106, 16)
            .addBox(-0.5F, -4.0F, -16.0F, 1.0F, 1.0F, 5.0F)
            .texOffs(21, 16)
            .addBox(2.0F, -6.0F, -4.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(0, 24)
            .addBox(7.0F, -6.0F, -4.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(17, 24)
            .addBox(11.0F, -6.0F, -3.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(34, 24)
            .addBox(15.0F, -6.0F, -3.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(42, 16)
            .addBox(-7.0F, -6.0F, -4.0F, 5.0F, 2.0F, 5.0F)
            .texOffs(51, 24)
            .addBox(-11.0F, -6.0F, -4.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(68, 24)
            .addBox(-15.0F, -6.0F, -3.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(85, 24)
            .addBox(-19.0F, -6.0F, -3.0F, 4.0F, 2.0F, 4.0F)
            .texOffs(0, 0)
            .addBox(7.3F, -5.9F, -2.0F, 2.0F, 2.0F, 13.0F)
            .texOffs(102, 24)
            .addBox(7.0F, -7.0F, 7.0F, 2.0F, 3.0F, 3.0F)
            .texOffs(34, 31)
            .addBox(7.0F, -10.0F, 8.0F, 2.0F, 3.0F, 2.0F)
            .texOffs(31, 0)
            .addBox(-9.3F, -5.9F, -2.0F, 2.0F, 2.0F, 13.0F)
            .texOffs(113, 24)
            .addBox(-9.0F, -7.0F, 7.0F, 2.0F, 3.0F, 3.0F)
            .texOffs(43, 31)
            .addBox(-9.0F, -10.0F, 8.0F, 2.0F, 3.0F, 2.0F)
            .texOffs(72, 31)
            .addBox(-9.7F, -9.0F, 7.0F, 18.0F, 1.0F, 3.0F)
            .texOffs(63, 16)
            .addBox(-1.0F, -6.0F, -6.0F, 2.0F, 1.0F, 6.0F)
            .texOffs(0, 31)
            .addBox(-2.0F, 1.0F, -6.1F, 4.0F, 1.0F, 5.0F)
            .texOffs(25, 38)
            .addBox(0.5F, 0.0F, -4.1F, 1.0F, 2.0F, 1.0F)
            .texOffs(30, 38)
            .addBox(-1.5F, 0.0F, -4.1F, 1.0F, 2.0F, 1.0F)
            .texOffs(115, 31)
            .addBox(-0.5F, -8.4F, -1.5F, 1.0F, 3.0F, 1.0F)
            .texOffs(56, 38)
            .addBox(18.0F, -7.0F, -2.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(61, 38)
            .addBox(-19.0F, -7.0F, -2.0F, 1.0F, 1.0F, 1.0F)
            .texOffs(19, 31)
            .addBox(-2.0F, -5.0F, 1.0F, 4.0F, 3.0F, 3.0F)
            .texOffs(120, 31)
            .addBox(1.0F, -4.0F, 2.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(0, 38)
            .addBox(-2.0F, -4.0F, 2.0F, 1.0F, 1.0F, 3.0F)
            .texOffs(9, 38)
            .addBox(-1.0F, -2.0F, 1.0F, 2.0F, 1.0F, 3.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(35, 38)
            .addBox(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 1.0F)
            .texOffs(66, 38)
            .addBox(-5.0F, 0.0F, 0.0F, 10.0F, 1.0F, 1.0F)
            .texOffs(52, 31)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(-0.0F, -3.0F, 4.0F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createSupercamS350() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-7.0F, -4.0F, -7.0F, 14.0F, 3.0F, 14.0F)
            .texOffs(24, 17)
            .addBox(-5.0F, -3.5F, -10.5F, 10.0F, 2.0F, 4.0F)
            .texOffs(0, 17)
            .addBox(-3.0F, -5.5F, -5.0F, 6.0F, 2.0F, 6.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "wing_r0",
         CubeListBuilder.create().texOffs(56, 0).addBox(0.0F, 0.0F, 0.0F, 8.0F, 1.0F, 8.0F),
         PartPose.offsetAndRotation(6.0F, -3.0F, -5.0F, 0.0F, -0.3F, 0.0F)
      );
      PartDefinition var4 = var3.addOrReplaceChild(
         "wing_r1",
         CubeListBuilder.create().texOffs(52, 17).addBox(0.0F, -0.02F, 0.0F, 10.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, -0.5F, 0.0F)
      );
      PartDefinition var5 = var2.addOrReplaceChild(
         "wing_l0",
         CubeListBuilder.create().texOffs(88, 0).addBox(-8.0F, 0.0F, 0.0F, 8.0F, 1.0F, 8.0F),
         PartPose.offsetAndRotation(-6.0F, -3.0F, -5.0F, 0.0F, 0.3F, 0.0F)
      );
      PartDefinition var6 = var5.addOrReplaceChild(
         "wing_l1",
         CubeListBuilder.create().texOffs(82, 17).addBox(-10.0F, -0.02F, 0.0F, 10.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.5F, 0.0F)
      );
      PartDefinition var7 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(112, 17)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F)
            .texOffs(14, 25)
            .addBox(-5.0F, -0.5F, 0.0F, 10.0F, 1.0F, 1.0F)
            .texOffs(0, 25)
            .addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F),
         PartPose.offset(0.0F, -2.5F, -11.6F)
      );
      return LayerDefinition.create(var0, 128, 128);
   }

   public static LayerDefinition createFpv7() {
      return FpvModels.createFpv7();
   }

   public static LayerDefinition createFpv10() {
      return FpvModels.createFpv10();
   }

   public static LayerDefinition createFpvScout() {
      return ScoutModel.create();
   }

   public static LayerDefinition createVampire() {
      return VampireModel.create();
   }

   public static LayerDefinition createGeran2() {
      return GeranModels.create(false);
   }

   public static LayerDefinition createGeran3() {
      return GeranModels.create(true);
   }

   public static LayerDefinition createGarpiyaA1() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(70, 20)
            .addBox(2.0F, -4.0F, -10.0F, 1.0F, 3.0F, 32.0F)
            .texOffs(70, 20)
            .addBox(-3.0F, -4.0F, -10.0F, 1.0F, 3.0F, 32.0F)
            .texOffs(72, 21)
            .addBox(3.0F, -4.0F, -9.0F, 1.0F, 3.0F, 31.0F)
            .texOffs(72, 21)
            .addBox(-4.0F, -4.0F, -9.0F, 1.0F, 3.0F, 31.0F)
            .texOffs(75, 23)
            .addBox(4.0F, -4.0F, -7.0F, 1.0F, 3.0F, 29.0F)
            .texOffs(75, 23)
            .addBox(-5.0F, -4.0F, -7.0F, 1.0F, 3.0F, 29.0F)
            .texOffs(78, 25)
            .addBox(5.0F, -4.0F, -5.0F, 1.0F, 3.0F, 27.0F)
            .texOffs(78, 25)
            .addBox(-6.0F, -4.0F, -5.0F, 1.0F, 3.0F, 27.0F)
            .texOffs(80, 26)
            .addBox(6.0F, -4.0F, -4.0F, 1.0F, 3.0F, 26.0F)
            .texOffs(80, 26)
            .addBox(-7.0F, -4.0F, -4.0F, 1.0F, 3.0F, 26.0F)
            .texOffs(83, 28)
            .addBox(7.0F, -3.0F, -2.0F, 1.0F, 2.0F, 24.0F)
            .texOffs(83, 28)
            .addBox(-8.0F, -3.0F, -2.0F, 1.0F, 2.0F, 24.0F)
            .texOffs(85, 29)
            .addBox(8.0F, -3.0F, -1.0F, 1.0F, 2.0F, 23.0F)
            .texOffs(85, 29)
            .addBox(-9.0F, -3.0F, -1.0F, 1.0F, 2.0F, 23.0F)
            .texOffs(88, 31)
            .addBox(9.0F, -3.0F, 1.0F, 1.0F, 2.0F, 21.0F)
            .texOffs(88, 31)
            .addBox(-10.0F, -3.0F, 1.0F, 1.0F, 2.0F, 21.0F)
            .texOffs(90, 32)
            .addBox(10.0F, -3.0F, 2.0F, 1.0F, 2.0F, 20.0F)
            .texOffs(90, 32)
            .addBox(-11.0F, -3.0F, 2.0F, 1.0F, 2.0F, 20.0F)
            .texOffs(93, 34)
            .addBox(11.0F, -3.0F, 4.0F, 1.0F, 2.0F, 18.0F)
            .texOffs(93, 34)
            .addBox(-12.0F, -3.0F, 4.0F, 1.0F, 2.0F, 18.0F)
            .texOffs(96, 36)
            .addBox(12.0F, -3.0F, 6.0F, 1.0F, 2.0F, 16.0F)
            .texOffs(96, 36)
            .addBox(-13.0F, -3.0F, 6.0F, 1.0F, 2.0F, 16.0F)
            .texOffs(98, 37)
            .addBox(13.0F, -3.0F, 7.0F, 1.0F, 2.0F, 15.0F)
            .texOffs(98, 37)
            .addBox(-14.0F, -3.0F, 7.0F, 1.0F, 2.0F, 15.0F)
            .texOffs(101, 39)
            .addBox(14.0F, -3.0F, 9.0F, 1.0F, 2.0F, 13.0F)
            .texOffs(101, 39)
            .addBox(-15.0F, -3.0F, 9.0F, 1.0F, 2.0F, 13.0F)
            .texOffs(103, 40)
            .addBox(15.0F, -3.0F, 10.0F, 1.0F, 2.0F, 12.0F)
            .texOffs(103, 40)
            .addBox(-16.0F, -3.0F, 10.0F, 1.0F, 2.0F, 12.0F)
            .texOffs(106, 42)
            .addBox(16.0F, -3.0F, 12.0F, 1.0F, 2.0F, 10.0F)
            .texOffs(106, 42)
            .addBox(-17.0F, -3.0F, 12.0F, 1.0F, 2.0F, 10.0F)
            .texOffs(108, 43)
            .addBox(17.0F, -3.0F, 13.0F, 1.0F, 2.0F, 9.0F)
            .texOffs(108, 43)
            .addBox(-18.0F, -3.0F, 13.0F, 1.0F, 2.0F, 9.0F)
            .texOffs(111, 45)
            .addBox(18.0F, -3.0F, 15.0F, 1.0F, 2.0F, 7.0F)
            .texOffs(111, 45)
            .addBox(-19.0F, -3.0F, 15.0F, 1.0F, 2.0F, 7.0F)
            .texOffs(114, 47)
            .addBox(19.0F, -3.0F, 17.0F, 1.0F, 2.0F, 5.0F)
            .texOffs(114, 47)
            .addBox(-20.0F, -3.0F, 17.0F, 1.0F, 2.0F, 5.0F)
            .texOffs(116, 48)
            .addBox(20.0F, -3.0F, 18.0F, 1.0F, 2.0F, 4.0F)
            .texOffs(116, 48)
            .addBox(-21.0F, -3.0F, 18.0F, 1.0F, 2.0F, 4.0F)
            .texOffs(119, 50)
            .addBox(21.0F, -3.0F, 20.0F, 1.0F, 2.0F, 2.0F)
            .texOffs(119, 50)
            .addBox(-22.0F, -3.0F, 20.0F, 1.0F, 2.0F, 2.0F)
            .texOffs(121, 51)
            .addBox(22.0F, -3.0F, 21.0F, 1.0F, 2.0F, 1.0F)
            .texOffs(121, 51)
            .addBox(-23.0F, -3.0F, 21.0F, 1.0F, 2.0F, 1.0F)
            .texOffs(0, 0)
            .addBox(-2.5F, -6.0F, -20.0F, 5.0F, 5.0F, 48.0F)
            .texOffs(0, 0)
            .addBox(-2.0F, -5.0F, -23.0F, 4.0F, 4.0F, 3.0F)
            .texOffs(0, 0)
            .addBox(-1.5F, -4.5F, -26.0F, 3.0F, 3.0F, 3.0F)
            .texOffs(0, 0)
            .addBox(-2.0F, -9.0F, 15.0F, 4.0F, 4.0F, 13.0F)
            .texOffs(0, 0)
            .addBox(-1.0F, -8.0F, 28.0F, 2.0F, 2.0F, 1.5F)
            .texOffs(0, 0)
            .addBox(2.5F, -8.0F, 17.0F, 2.0F, 4.0F, 10.0F)
            .texOffs(0, 0)
            .addBox(-4.5F, -8.0F, 17.0F, 2.0F, 4.0F, 10.0F),
         PartPose.offset(0.0F, -3.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(147, 155).addBox(-1.2F, -3.0F, 0.0F, 1.0F, 3.0F, 8.0F),
         PartPose.offsetAndRotation(22.2F, -1.0F, 20.0F, 0.0F, 0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(57, 171).addBox(-1.2F, -5.0F, 1.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(22.2F, -1.0F, 20.0F, 0.0F, 0.0F, 0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r2",
         CubeListBuilder.create().texOffs(166, 155).addBox(-0.8F, -3.0F, 0.0F, 1.0F, 3.0F, 8.0F),
         PartPose.offsetAndRotation(-22.2F, -1.0F, 20.0F, 0.0F, 0.0F, -0.3142F)
      );
      var2.addOrReplaceChild(
         "body_r3",
         CubeListBuilder.create().texOffs(72, 171).addBox(-0.8F, -5.0F, 1.0F, 1.0F, 2.0F, 6.0F),
         PartPose.offsetAndRotation(-22.2F, -1.0F, 20.0F, 0.0F, 0.0F, -0.3142F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create()
            .texOffs(141, 181)
            .addBox(-4.0F, -1.0F, 0.0F, 8.0F, 2.0F, 1.0F)
            .texOffs(160, 181)
            .addBox(-8.0F, 0.0F, 0.0F, 16.0F, 1.0F, 1.0F)
            .texOffs(72, 181)
            .addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 2.0F),
         PartPose.offset(0.0F, -7.0F, 29.0F)
      );
      return LayerDefinition.create(var0, 256, 256);
   }

   public static LayerDefinition createGerbera() {
      return HqModels.gerbera();
   }

   public static LayerDefinition createAerialBomb() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(35, 34)
            .addBox(-1.5F, -3.0F, -11.0F, 3.0F, 3.0F, 2.0F)
            .texOffs(46, 34)
            .addBox(-2.0F, -4.0F, -9.0F, 4.0F, 4.0F, 1.0F)
            .texOffs(34, 18)
            .addBox(-2.5F, -5.0F, -8.0F, 5.0F, 5.0F, 2.0F)
            .texOffs(0, 0)
            .addBox(-2.5F, -4.5F, -6.0F, 5.0F, 5.0F, 12.0F)
            .texOffs(0, 18)
            .addBox(-2.0F, -4.0F, 6.0F, 4.0F, 4.0F, 4.0F)
            .texOffs(17, 18)
            .addBox(-3.0F, -5.0F, -1.0F, 6.0F, 6.0F, 2.0F)
            .texOffs(0, 41)
            .addBox(-2.5F, -5.5F, -5.0F, 5.0F, 1.0F, 3.0F)
            .texOffs(35, 0)
            .addBox(5.0F, -5.0F, 6.0F, 1.0F, 7.0F, 3.0F)
            .texOffs(44, 0)
            .addBox(-6.0F, -5.0F, 6.0F, 1.0F, 7.0F, 3.0F)
            .texOffs(17, 41)
            .addBox(-6.0F, 1.0F, 6.0F, 12.0F, 1.0F, 3.0F)
            .texOffs(0, 46)
            .addBox(-6.0F, -5.0F, 6.0F, 12.0F, 1.0F, 3.0F),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r0",
         CubeListBuilder.create().texOffs(0, 27).addBox(-6.0F, -0.5F, -2.0F, 12.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(-0.0F, -1.5F, 7.0F, -0.0F, -0.0F, 0.0F)
      );
      var2.addOrReplaceChild(
         "body_r1",
         CubeListBuilder.create().texOffs(0, 34).addBox(-6.0F, -0.5F, -2.0F, 12.0F, 1.0F, 5.0F),
         PartPose.offsetAndRotation(-0.0F, -1.5F, 7.0F, -0.0F, -0.0F, 1.5708F)
      );
      return LayerDefinition.create(var0, 64, 64);
   }

   public static LayerDefinition create(DroneKind var0) {
      if (var0 == DroneKind.PALIANYTSIA) {
         return PalianytsiaModel.create();
      } else if (var0 == DroneKind.BABA_YAGA) {
         return BabaYagaModel.create();
      } else if (DroneKind.isCargo(var0)) {
         return CargoModel.create();
      } else if (var0 == DroneKind.QUEEN_HORNET) {
         return QueenHornetModel.create();
      } else if (var0 == DroneKind.STRIZH) {
         return StrizhModel.create();
      } else {
         return switch (var0) {
            case SHAHED_131 -> createGeran2();
            case SHAHED_136 -> createGeran2();
            case SHAHED_238 -> Shahed238Model.create();
            case ORLAN_10 -> NewUavModels.createOrlan10();
            case ORLAN_30 -> NewUavModels.createOrlan30();
            case ELERON_3 -> CustomUavModels.createEleron3();
            case ZALA_421_16E -> createZala42116e();
            case ZALA_421_08 -> createZala42108();
            case GRANAT_4 -> CustomUavModels.createGranat4();
            case LANCET_1 -> NewUavModels.createLancet1();
            case LANCET_3 -> NewUavModels.createLancet3();
            case KUB_BLA -> CustomUavModels.createKubBla();
            case ORION -> NewUavModels.createOrion();
            case S_70 -> createS70();
            case LELEKA_100 -> CustomUavModels.createLeleka100();
            case SHARK -> CustomUavModels.createShark();
            case PD_2 -> createPd2();
            case LIUTYI -> createLiutyi();
            case UJ_22 -> createUj22();
            case RAM_II -> createRamIi();
            case SHAHED_101 -> createGeran2();
            case SHAHED_107 -> createGeran2();
            case SHAHED_129 -> NewUavModels.createShahed129();
            case BAYRAKTAR_TB2 -> createBayraktarTb2();
            case BOBER -> createBober();
            case FURIA -> NewUavModels.createFuria();
            case SUPERCAM_S350 -> createSupercamS350();
            case FPV_7 -> createFpv7();
            case FPV_10 -> createFpv10();
            case STRIZH -> createFpv10();
            case FPV_SCOUT -> createFpvScout();
            case VAMPIRE -> createVampire();
            case GERAN_2 -> createGeran2();
            case GERAN_3 -> createGeran3();
            case GARPIYA_A1 -> GarpiyaModel.createGarpiyaA1();
            case GERBERA -> createGerbera();
            default -> createFpvScout();
         };
      }
   }

   public static Vector3f cameraMount(DroneKind var0) {
      if (var0 == null) {
         return new Vector3f(0.0F, 0.0F, 0.0F);
      }
      if (var0 == DroneKind.PALIANYTSIA) {
         var0 = DroneKind.BOBER;
      }

      if (DroneKind.isCargo(var0) || var0 == DroneKind.QUEEN_HORNET) {
         return new Vector3f(0.0F, 3.06F, -5.5799994F);
      }
      return switch (var0) {
         case SHAHED_131 -> new Vector3f(0.0F, 6.5F, -33.75F);
         case SHAHED_136 -> new Vector3f(0.0F, 6.5F, -40.5F);
         case SHAHED_238 -> new Vector3f(0.0F, 6.5F, -40.5F);
         case ORLAN_10 -> new Vector3f(0.0F, 1.5F, -16.5F);
         case ORLAN_30 -> new Vector3f(0.0F, 1.0F, -18.0F);
         case ELERON_3 -> new Vector3f(0.0F, 1.0F, -11.7F);
         case ZALA_421_16E -> new Vector3f(0.0F, 2.5F, -11.5F);
         case ZALA_421_08 -> new Vector3f(0.0F, 2.5F, -14.5F);
         case GRANAT_4 -> new Vector3f(0.0F, 1.0F, -16.0F);
         case LANCET_1 -> new Vector3f(0.0F, 3.5F, -16.8F);
         case LANCET_3 -> new Vector3f(0.0F, 4.5F, -21.1F);
         case KUB_BLA -> new Vector3f(0.0F, 0.8F, -14.0F);
         case ORION -> new Vector3f(0.0F, 10.5F, -46.0F);
         case S_70 -> new Vector3f(0.0F, 3.5F, -44.55F);
         case LELEKA_100 -> new Vector3f(0.0F, 1.4F, -13.9F);
         case SHARK -> new Vector3f(0.0F, 1.0F, -16.0F);
         case PD_2 -> new Vector3f(0.0F, 1.0F, -17.0F);
         case LIUTYI -> new Vector3f(0.0F, 1.5F, -26.5F);
         case UJ_22 -> new Vector3f(0.0F, -5.2F, -30.5F);
         case RAM_II -> new Vector3f(0.0F, 1.5F, -14.5F);
         case SHAHED_101 -> new Vector3f(0.0F, 6.5F, -26.0F);
         case SHAHED_107 -> new Vector3f(0.0F, 6.5F, -23.0F);
         case SHAHED_129 -> new Vector3f(0.0F, 23.5F, -73.5F);
         case BAYRAKTAR_TB2 -> new Vector3f(0.0F, 3.5F, -46.0F);
         case BOBER -> new Vector3f(0.0F, 1.0F, -12.0F);
         case FURIA -> new Vector3f(0.0F, 1.5F, -13.5F);
         case SUPERCAM_S350 -> new Vector3f(0.0F, 2.5F, -15.5F);
         case FPV_7 -> new Vector3f(0.0F, 3.4F, -6.2F);
         case FPV_10 -> new Vector3f(0.0F, 4.76F, -8.679999F);
         case STRIZH -> new Vector3f(0.0F, 4.76F, -8.679999F);
         case FPV_SCOUT -> new Vector3f(0.0F, 1.03F, -3.95F);
         case VAMPIRE -> new Vector3f(0.0F, 2.22F, -6.12F);
         case GERAN_2 -> new Vector3f(0.0F, 6.5F, -40.5F);
         case GERAN_3 -> new Vector3f(0.0F, 6.5F, -40.5F);
         case GARPIYA_A1 -> new Vector3f(0.0F, 6.5F, -37.8F);
         case GERBERA -> new Vector3f(0.0F, 6.5F, -29.0F);
         default -> new Vector3f(0.0F, 3.0F, -6.0F);
      };
   }

   private DroneLayers() {
   }

   public static LayerDefinition createBober() {
      MeshDefinition var0 = new MeshDefinition();
      PartDefinition var1 = var0.getRoot();
      PartDefinition var2 = var1.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(24, 63)
            .addBox(-0.75F, -3.8275F, -25.0F, 1.5F, 1.5F, 2.0F)
            .texOffs(98, 52)
            .addBox(-1.75F, -4.7165F, -23.0F, 3.5F, 3.0F, 2.0F)
            .texOffs(84, 44)
            .addBox(-2.5F, -5.584F, -21.0F, 5.0F, 4.5F, 2.0F)
            .texOffs(83, 35)
            .addBox(-3.25F, -6.1801F, -19.0F, 6.5F, 5.5F, 2.0F)
            .texOffs(56, 25)
            .addBox(-3.75F, -6.7548F, -17.0F, 7.5F, 6.5F, 2.0F)
            .texOffs(36, 25)
            .addBox(-4.0F, -7.058F, -15.0F, 8.0F, 7.0F, 2.0F)
            .texOffs(35, 14)
            .addBox(-4.25F, -7.3397F, -13.0F, 8.5F, 7.5F, 2.0F)
            .texOffs(56, 14)
            .addBox(-4.25F, -7.6F, -11.0F, 8.5F, 8.0F, 2.0F)
            .texOffs(77, 14)
            .addBox(-4.25F, -7.3609F, -9.0F, 8.5F, 7.5F, 2.0F)
            .texOffs(98, 14)
            .addBox(-4.25F, -7.3901F, -7.0F, 8.5F, 7.5F, 2.0F)
            .texOffs(0, 25)
            .addBox(-4.0F, -7.436F, -5.0F, 8.0F, 7.5F, 2.0F)
            .texOffs(75, 25)
            .addBox(-3.75F, -7.2482F, -3.0F, 7.5F, 7.0F, 2.0F)
            .texOffs(94, 25)
            .addBox(-3.75F, -7.076F, -1.0F, 7.5F, 6.5F, 2.0F)
            .texOffs(65, 35)
            .addBox(-3.5F, -6.9191F, 1.0F, 7.0F, 6.0F, 2.0F)
            .texOffs(100, 35)
            .addBox(-3.25F, -7.0273F, 3.0F, 6.5F, 6.0F, 2.0F)
            .texOffs(0, 44)
            .addBox(-3.0F, -6.9004F, 5.0F, 6.0F, 5.5F, 2.0F)
            .texOffs(69, 44)
            .addBox(-2.75F, -6.788F, 7.0F, 5.5F, 5.0F, 2.0F)
            .texOffs(98, 44)
            .addBox(-2.25F, -6.6902F, 9.0F, 4.5F, 4.5F, 2.0F)
            .texOffs(42, 52)
            .addBox(-2.0F, -6.3566F, 11.0F, 4.0F, 3.5F, 2.0F)
            .texOffs(109, 52)
            .addBox(-1.75F, -6.2872F, 13.0F, 3.5F, 3.0F, 2.0F)
            .texOffs(22, 58)
            .addBox(-1.5F, -6.2319F, 15.0F, 3.0F, 2.5F, 2.0F)
            .texOffs(0, 63)
            .addBox(-1.0F, -6.1905F, 17.0F, 2.0F, 2.0F, 2.0F)
            .texOffs(32, 58)
            .addBox(-1.0F, -0.2F, -17.0F, 2.0F, 1.5F, 3.0F)
            .texOffs(45, 63)
            .addBox(-0.25F, -4.1F, -27.0F, 0.5F, 0.5F, 2.5F)
            .texOffs(42, 58)
            .addBox(-0.5F, -9.6F, -3.0F, 1.0F, 1.0F, 4.0F)
            .texOffs(20, 25)
            .addBox(-0.5F, -4.6F, 12.5F, 1.0F, 3.0F, 7.0F)
            .texOffs(113, 25)
            .addBox(-0.5F, -7.6F, 13.5F, 1.0F, 3.0F, 6.0F)
            .texOffs(0, 35)
            .addBox(-0.5F, -10.4F, 14.5F, 1.0F, 2.8F, 5.5F)
            .texOffs(111, 44)
            .addBox(-0.5F, -12.6F, 15.5F, 1.0F, 2.2F, 4.5F)
            .texOffs(82, 58)
            .addBox(-0.5F, -13.6F, 16.0F, 1.0F, 1.2F, 3.5F)
            .texOffs(16, 44)
            .addBox(-2.0F, -7.2F, 18.5F, 4.0F, 4.0F, 3.5F)
            .texOffs(52, 58)
            .addBox(-4.6F, -6.7F, 19.2F, 2.6F, 2.2F, 2.2F)
            .texOffs(62, 58)
            .addBox(2.0F, -6.7F, 19.2F, 2.6F, 2.2F, 2.2F)
            .texOffs(37, 63)
            .addBox(-1.0F, -8.3F, 20.0F, 2.0F, 1.0F, 1.8F),
         PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var3 = var2.addOrReplaceChild(
         "canard_r",
         CubeListBuilder.create().texOffs(54, 52).addBox(0.0F, -0.5F, -2.0F, 7.0F, 1.0F, 4.0F).texOffs(103, 58).addBox(7.0F, -0.5F, -1.5F, 2.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(3.4F, -2.6F, -14.0F, 0.0F, -0.28F, -0.05F)
      );
      PartDefinition var4 = var2.addOrReplaceChild(
         "canard_l",
         CubeListBuilder.create().texOffs(76, 52).addBox(-7.0F, -0.5F, -2.0F, 7.0F, 1.0F, 4.0F).texOffs(113, 58).addBox(-9.0F, -0.5F, -1.5F, 2.0F, 1.0F, 3.0F),
         PartPose.offsetAndRotation(-3.4F, -2.6F, -14.0F, 0.0F, 0.28F, 0.05F)
      );
      PartDefinition var5 = var2.addOrReplaceChild(
         "wing_r",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(0.0F, -1.0F, 0.0F, 8.0F, 2.0F, 12.0F)
            .texOffs(80, 0)
            .addBox(8.0F, -0.75F, 0.0F, 8.0F, 1.5F, 9.5F)
            .texOffs(13, 35)
            .addBox(16.0F, -0.5F, 0.0F, 6.0F, 1.0F, 7.0F),
         PartPose.offsetAndRotation(3.6F, -2.2F, -4.0F, 0.0F, -0.36F, -0.07F)
      );
      PartDefinition var6 = var5.addOrReplaceChild(
         "wing_r_tip",
         CubeListBuilder.create().texOffs(31, 44).addBox(0.0F, -0.5F, 0.5F, 4.0F, 1.0F, 5.5F),
         PartPose.offsetAndRotation(22.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.45F)
      );
      PartDefinition var7 = var2.addOrReplaceChild(
         "wing_l",
         CubeListBuilder.create()
            .texOffs(40, 0)
            .addBox(-8.0F, -1.0F, 0.0F, 8.0F, 2.0F, 12.0F)
            .texOffs(0, 14)
            .addBox(-16.0F, -0.75F, 0.0F, 8.0F, 1.5F, 9.5F)
            .texOffs(39, 35)
            .addBox(-22.0F, -0.5F, 0.0F, 6.0F, 1.0F, 7.0F),
         PartPose.offsetAndRotation(-3.6F, -2.2F, -4.0F, 0.0F, 0.36F, 0.07F)
      );
      PartDefinition var8 = var7.addOrReplaceChild(
         "wing_l_tip",
         CubeListBuilder.create().texOffs(50, 44).addBox(-4.0F, -0.5F, 0.5F, 4.0F, 1.0F, 5.5F),
         PartPose.offsetAndRotation(-22.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.45F)
      );
      PartDefinition var9 = var2.addOrReplaceChild(
         "hstab_r",
         CubeListBuilder.create().texOffs(0, 52).addBox(0.0F, -0.5F, 0.0F, 6.0F, 1.0F, 4.5F).texOffs(0, 58).addBox(6.0F, -0.5F, 0.3F, 2.0F, 1.0F, 3.5F),
         PartPose.offsetAndRotation(0.8F, -5.4F, 15.0F, 0.0F, -0.3F, 0.08F)
      );
      PartDefinition var10 = var2.addOrReplaceChild(
         "hstab_l",
         CubeListBuilder.create().texOffs(21, 52).addBox(-6.0F, -0.5F, 0.0F, 6.0F, 1.0F, 4.5F).texOffs(11, 58).addBox(-8.0F, -0.5F, 0.3F, 2.0F, 1.0F, 3.5F),
         PartPose.offsetAndRotation(-0.8F, -5.4F, 15.0F, 0.0F, 0.3F, -0.08F)
      );
      PartDefinition var11 = var2.addOrReplaceChild(
         "gear_n",
         CubeListBuilder.create().texOffs(91, 58).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 3.8F, 0.8F).texOffs(31, 63).addBox(-0.5F, 3.4F, -0.9F, 1.0F, 1.8F, 1.8F),
         PartPose.offsetAndRotation(0.0F, 0.0F, -9.0F, 0.0F, 0.0F, 0.0F)
      );
      PartDefinition var12 = var2.addOrReplaceChild(
         "gear_r",
         CubeListBuilder.create().texOffs(95, 58).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 3.8F, 0.8F).texOffs(8, 63).addBox(-0.8F, 3.4F, -1.0F, 1.6F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(3.0F, 0.0F, 4.0F, 0.0F, 0.0F, -0.28F)
      );
      PartDefinition var13 = var2.addOrReplaceChild(
         "gear_l",
         CubeListBuilder.create().texOffs(99, 58).addBox(-0.4F, 0.0F, -0.4F, 0.8F, 3.8F, 0.8F).texOffs(16, 63).addBox(-0.8F, 3.4F, -1.0F, 1.6F, 2.0F, 2.0F),
         PartPose.offsetAndRotation(-3.0F, 0.0F, 4.0F, 0.0F, 0.0F, 0.28F)
      );
      PartDefinition var14 = var2.addOrReplaceChild(
         "propeller",
         CubeListBuilder.create().texOffs(72, 58).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 2.0F).texOffs(51, 63).addBox(-6.5F, -0.5F, 0.2F, 13.0F, 1.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, -5.2F, 22.6F, 0.0F, 0.0F, 0.0F)
      );
      return WheelSwap.bober(var0, 128, 128);
   }
}
