/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.rbxlu.airsystem.content.drone.DroneKind;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Triangle-mesh model for a drone (the vanilla ModelPart can only draw boxes).
 * The mesh lives in assets/airwar/meshes/NAME.mesh (see tools/build_mesh.py for the format).
 * Coordinates are in model space: 16 px = 1 block, +y is down, the nose looks to -z.
 * Triangles from {@code propStart} on form the propeller; it is rotated around the z axis through (0, 0).
 */
public final class MeshModel {
    /** Set by the renderer for distant drones: rotating props are skipped (saves CPU with many drones). */
    public static boolean far;
    private static MeshModel shahed238;
    private static MeshModel geran3;
    private static MeshModel geran5;
    private static MeshModel shahed107;
    private static MeshModel supercamS350;
    private static MeshModel shahed129;
    private static MeshModel orionHybrid;
    private static MeshModel shahed136;
    private static MeshModel shahed101;
   private static MeshModel fpvScout;
   private static MeshModel orlan10;
   private static MeshModel fpv10;
   private static MeshModel orlan30;
   private static MeshModel granat4;
   /** Quad mesh (magic AMS2): tris [0, propStart) = body, then 4 rotor groups spun around the vertical axis. */
   private int[] rotEnd;
   private float[] rotCx;
   private float[] rotCz;
    private final ResourceLocation file;
    /** Triangle winding is reversed at draw time (shader packs shade back-facing triangles dark). */
    private boolean flip;
    private boolean tried;
    private boolean ok;
    private int tris;
    private int propStart;
    private float[] pos;
    private byte[] nrm;
    private float[] uv;
    private int[] idx;

    private float propCx;
    private float propCy;
    private final float scale;

    private MeshModel(ResourceLocation file) {
        this(file, 1.0f);
    }

    private MeshModel(ResourceLocation file, float scale) {
        this.file = file;
        this.scale = scale;
    }

    /** Mesh model of the drone kind, or null when the kind still uses the box model. */
    public static MeshModel forKind(DroneKind kind) {
        if (kind == DroneKind.SHAHED_238) {
            if (shahed238 == null) {
                shahed238 = new MeshModel(new ResourceLocation("airwar", "meshes/shahed_238.mesh"));
            }
            return shahed238;
        }
        if (kind == DroneKind.GERAN_3) {
            if (geran3 == null) {
                geran3 = new MeshModel(new ResourceLocation("airwar", "meshes/geran_3.mesh"));
            }
            return geran3;
        }
        if (kind == DroneKind.GERAN_5) {
            if (geran5 == null) {
                geran5 = new MeshModel(new ResourceLocation("airwar", "meshes/geran_5.mesh"));
            }
            return geran5;
        }

        // Shahed-131 / Shahed-136: shared triangle mesh, sized per kind by ShahedScale (131 is drawn smaller)
        if (kind == DroneKind.SHAHED_131 || kind == DroneKind.SHAHED_136) {
            if (shahed136 == null) {
                shahed136 = new MeshModel(new ResourceLocation("airwar", "meshes/shahed_136.mesh"));
            }
            return shahed136;
        }
        if (kind == DroneKind.SHAHED_101) {
            if (shahed101 == null) {
                shahed101 = new MeshModel(new ResourceLocation("airwar", "meshes/shahed_107.mesh"));
            }
            return shahed101;
        }
        if (kind == DroneKind.SHAHED_107) {
            if (shahed107 == null) {
                shahed107 = new MeshModel(new ResourceLocation("airwar", "meshes/shahed_107.mesh"));
            }
            return shahed107;
        }
        if (kind == DroneKind.FPV_10) {
            if (fpv10 == null) {
                fpv10 = new MeshModel(new ResourceLocation("airwar", "meshes/fpv_10.mesh"));
            }
            return fpv10;
        }

        if (kind == DroneKind.ORLAN_10) {
            if (orlan10 == null) {
                orlan10 = new MeshModel(new ResourceLocation("airwar", "meshes/orlan_10.mesh"), 1.0f);
            }
            return orlan10;
        }
        if (kind == DroneKind.ORLAN_30) {
            if (orlan30 == null) {
                orlan30 = new MeshModel(new ResourceLocation("airwar", "meshes/orlan_30.mesh"), 1.2f);
            }
            return orlan30;
        }
        if (kind == DroneKind.GRANAT_4) {
            if (granat4 == null) {
                granat4 = new MeshModel(new ResourceLocation("airwar", "meshes/granat_4.mesh"));
            }
            return granat4;
        }

        if (kind == DroneKind.SUPERCAM_S350) {
            if (supercamS350 == null) {
                supercamS350 = new MeshModel(new ResourceLocation("airwar", "meshes/supercam_s350.mesh"));
            }
            return supercamS350;
        }

        if (kind == DroneKind.SHAHED_129) {
            if (shahed129 == null) {
                shahed129 = new MeshModel(new ResourceLocation("airwar", "meshes/shahed_129.mesh"));
            }
            return shahed129;
        }

        if (kind == DroneKind.ORION) {
            if (orionHybrid == null) {
                orionHybrid = new MeshModel(new ResourceLocation("airwar", "meshes/orion.mesh"));
            }
            return orionHybrid;
        }

        if (kind == DroneKind.FPV_SCOUT) {
            if (fpvScout == null) {
                fpvScout = new MeshModel(new ResourceLocation("airwar", "meshes/fpv_scout.mesh"));
            }
            return fpvScout;
        }

        return null;
    }

    private void load() {
        this.tried = true;
        try (InputStream in = Minecraft.getInstance().getResourceManager().getResource(this.file).orElseThrow().open();){
            ByteBuffer b = ByteBuffer.wrap(in.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
            int magic = b.getInt();
            if (magic != 0x48534D41 && magic != 0x32534D41 && magic != 0x33534D41) {
               throw new IllegalStateException("bad magic");
            }

            int nv = b.getInt();
            this.tris = b.getInt();
            this.propStart = b.getInt();
            if (magic == 0x32534D41) {
               this.rotEnd = new int[4];
               int acc = this.propStart;
               for (int i = 0; i < 4; i++) {
                  acc += b.getInt();
                  this.rotEnd[i] = acc;
               }

               this.rotCx = new float[4];
               this.rotCz = new float[4];
               for (int i = 0; i < 4; i++) {
                  this.rotCx[i] = b.getFloat();
               }

               for (int i = 0; i < 4; i++) {
                  this.rotCz[i] = b.getFloat();
               }
            } else if (magic == 0x33534D41) {
               this.propCx = b.getFloat();
               this.propCy = b.getFloat();
            } else {
               b.getFloat();
               b.getFloat();
            }
            this.pos = new float[nv * 3];
            for (int i = 0; i < this.pos.length; ++i) {
                this.pos[i] = b.getFloat();
            }
            if (this.scale != 1.0f) {
                for (int i = 0; i < this.pos.length; i += 3) {
                    this.pos[i] *= this.scale;
                    this.pos[i + 1] = (this.pos[i + 1] - 3.0f) * this.scale + 3.0f;
                    this.pos[i + 2] *= this.scale;
                }
                this.propCx *= this.scale;
                this.propCy = (this.propCy - 3.0f) * this.scale + 3.0f;
            }
            this.nrm = new byte[nv * 3];
            b.get(this.nrm);
            this.uv = new float[nv * 2];
            for (int i = 0; i < this.uv.length; ++i) {
                this.uv[i] = b.getFloat();
            }
            this.idx = new int[this.tris * 3];
            for (int i = 0; i < this.idx.length; ++i) {
                this.idx[i] = b.getShort() & 0xFFFF;
            }
            String fp = this.file.getPath();
            this.flip = !fp.endsWith("shahed_136.mesh");
            if (fp.endsWith("shahed_129.mesh")) { this.propCx = 0.0f; this.propCy = -14.004f; }
            else if (fp.endsWith("orion.mesh")) { this.propCx = 0.0f; this.propCy = -4.748f; }
            else if (fp.endsWith("supercam_s350.mesh")) { this.propCx = 0.0f; this.propCy = -0.203f; }
            this.ok = true;
        }
        catch (Throwable t) {
            System.err.println("[AirWar] cannot load mesh " + this.file + ": " + t);
        }
    }

    public void render(PoseStack ps, VertexConsumer vc, int light, int overlay, float propRad) {
        if (!this.tried) {
            this.load();
        }
        if (!this.ok) {
            return;
        }
        PoseStack.Pose pose = ps.last();
        Matrix4f m4 = pose.pose();
        Matrix3f m3 = pose.normal();
        Vector4f p = new Vector4f();
        Vector3f n = new Vector3f();
        float cs = (float)Math.cos(propRad);
        float sn = (float)Math.sin(propRad);
        int tEnd = far && this.propStart > 0 && this.propStart < this.tris ? this.propStart : this.tris;
        for (int t = 0; t < tEnd; ++t) {
            boolean prop = t >= this.propStart;
         int grp = 0;
         float gcs = cs;
         float gsn = sn;
         if (prop && this.rotEnd != null) {
            while (grp < 3 && t >= this.rotEnd[grp]) {
               grp++;
            }

            if ((grp & 1) != 0) {
               gsn = -sn;
            }
         }

            for (int k = 0; k < 4; ++k) {
                int v = this.idx[t * 3 + (this.flip && k > 0 ? 3 - (k < 3 ? k : 2) : (k < 3 ? k : 2))];
                float x = this.pos[v * 3];
                float y = this.pos[v * 3 + 1];
                float z = this.pos[v * 3 + 2];
                float nx = (float)this.nrm[v * 3] / 127.0f;
                float ny = (float)this.nrm[v * 3 + 1] / 127.0f;
                float nz = (float)this.nrm[v * 3 + 2] / 127.0f;
                if (prop && this.rotEnd != null) {
               float dx = x - this.rotCx[grp];
               float dz = z - this.rotCz[grp];
               x = this.rotCx[grp] + dx * gcs - dz * gsn;
               z = this.rotCz[grp] + dx * gsn + dz * gcs;
               float rnx = nx * gcs - nz * gsn;
               nz = nx * gsn + nz * gcs;
               nx = rnx;
            } else if (prop) {
                    float pdx = x - this.propCx;
                    float pdy = y - this.propCy;
                    x = this.propCx + pdx * cs - pdy * sn;
                    y = this.propCy + pdx * sn + pdy * cs;
                    float rnx = nx * cs - ny * sn;
                    float rny = nx * sn + ny * cs;
                    nx = rnx;
                    ny = rny;
                }
                p.set(x / 16.0f, y / 16.0f, z / 16.0f, 1.0f);
                m4.transform(p);
                n.set(nx, ny, nz);
                m3.transform(n);
                vc.vertex(p.x(), p.y(), p.z(), 1.0f, 1.0f, 1.0f, 1.0f, this.uv[v * 2], this.uv[v * 2 + 1], overlay, light, n.x(), n.y(), n.z());
            }
        }
    }
}
