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
    /** Set by the renderer for very distant drones or large swarms: draws a lightweight bounding box instead of full mesh. */
    public static boolean lodBox;
    /** Set by the renderer beyond LOD_DISTANCE: draws the simplified mesh. */
    public static boolean lod;
    public static final double LOD_DISTANCE_SQ = 240.0 * 240.0;
    private int[] lodIdx;
    private int[] quads;
    private int[] lodQuads;
    private int quadPropStart;
    private int[] quadRotEnd;
    private static MeshModel shahed238;
    private static MeshModel geran3;
    private static MeshModel gerbera;
    private static MeshModel molniya;
    private static MeshModel bober;
    private static MeshModel furia;
    private static MeshModel s70;
    private static MeshModel geran5;
    private static MeshModel shahed107;
    private static MeshModel supercamS350;
    private static MeshModel shahed129;
    private static MeshModel orionHybrid;
    private static MeshModel shahed136;
    private static MeshModel shahed101;
   private static MeshModel fpvScout;
    private static MeshModel shark;
    private static MeshModel liutyi;
    private static MeshModel tb01;
    private static MeshModel bayraktarTb2;
    private static MeshModel vampire;
    private static MeshModel queenHornet;
   private static MeshModel orlan10;
   private static MeshModel fpv10;
   private static MeshModel fpv7;
   private static MeshModel orlan30;
   private static MeshModel granat4;
    private static MeshModel eleron3;
    private static MeshModel kubBla;
    private static MeshModel tu141;
    private static MeshModel fp5;
    private static MeshModel strizh;
    /** AMS2 rotors that spin around the nose axis (P1-Sun): rotCz then holds the y of each hub. */
    private boolean axial;
    private static MeshModel zala42108;
    private static MeshModel zala42116e;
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
    private float[] nrmF;
    private float[] uv;
    private int[] idx;
    private float minX, minY, minZ, maxX, maxY, maxZ, avgU, avgV;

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
    private static MeshModel garpiyaA1;
    private static MeshModel palianytsia;
    private static MeshModel babaYagaRockets;
    /** Smooth mesh drawn on top of a box model. */
    public static MeshModel extraFor(DroneKind kind) {
        if (kind != DroneKind.BABA_YAGA) {
            return null;
        }
        if (babaYagaRockets == null) {
            babaYagaRockets = new MeshModel(new ResourceLocation("airwar", "meshes/baba_yaga_rockets.mesh"));
        }
        return babaYagaRockets;
    }
    public static MeshModel forKind(DroneKind kind) {
        if (kind == DroneKind.GARPIYA_A1) {
            if (garpiyaA1 == null) {
                garpiyaA1 = new MeshModel(new ResourceLocation("airwar", "meshes/garpiya_a1.mesh"));
            }
            return garpiyaA1;
        }
        if (kind == DroneKind.PALIANYTSIA) {
            if (palianytsia == null) {
                palianytsia = new MeshModel(new ResourceLocation("airwar", "meshes/palianytsia.mesh"));
            }
            return palianytsia;
        }
        if (kind == DroneKind.SHAHED_238) {
            if (shahed238 == null) {
                shahed238 = new MeshModel(new ResourceLocation("airwar", "meshes/shahed_238.mesh"));
            }
            return shahed238;
        }
        if (kind == DroneKind.MOLNIYA) {
            if (molniya == null) {
                molniya = new MeshModel(new ResourceLocation("airwar", "meshes/molniya.mesh"));
            }
            return molniya;
        }
        if (kind == DroneKind.GERBERA) {
            if (gerbera == null) {
                gerbera = new MeshModel(new ResourceLocation("airwar", "meshes/gerbera.mesh"));
            }
            return gerbera;
        }
        if (kind == DroneKind.S_70) {
            if (s70 == null) {
                s70 = new MeshModel(new ResourceLocation("airwar", "meshes/s_70.mesh"));
            }
            return s70;
        }
        if (kind == DroneKind.BOBER) {
            if (bober == null) {
                bober = new MeshModel(new ResourceLocation("airwar", "meshes/bober.mesh"), 0.75f);
            }
            return bober;
        }
        if (kind == DroneKind.FURIA) {
            if (furia == null) {
                furia = new MeshModel(new ResourceLocation("airwar", "meshes/furia.mesh"));
            }
            return furia;
        }
        if (kind == DroneKind.GERAN_3) {
            if (geran3 == null) {
                geran3 = new MeshModel(new ResourceLocation("airwar", "meshes/geran_3.mesh"));
            }
            return geran3;
        }
        if (kind == DroneKind.GERAN_5) {
            if (geran5 == null) {
                geran5 = new MeshModel(new ResourceLocation("airwar", "meshes/geran_5.mesh"), 2.3158f); // 2.375 -> 5.5 blocks long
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
        if (kind == DroneKind.FPV_7) {
            if (fpv7 == null) {
                fpv7 = new MeshModel(new ResourceLocation("airwar", "meshes/fpv_7.mesh"));
            }
            return fpv7;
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
        // AirWar: replaced models (converted by tools/obj2mesh.py; Mavic-with-drop = Vampire (DJI Mavic 3))
        if (kind == DroneKind.SHARK) {
            if (shark == null) {
                shark = new MeshModel(new ResourceLocation("airwar", "meshes/shark.mesh"));
            }
            return shark;
        }
        if (kind == DroneKind.TB_01) {
            if (tb01 == null) {
                tb01 = new MeshModel(new ResourceLocation("airwar", "meshes/tb_01.mesh"));
            }
            return tb01;
        }
        if (kind == DroneKind.LIUTYI) {
            if (liutyi == null) {
                liutyi = new MeshModel(new ResourceLocation("airwar", "meshes/liutyi.mesh"));
            }
            return liutyi;
        }
        if (kind == DroneKind.BAYRAKTAR_TB2) {
            if (bayraktarTb2 == null) {
                bayraktarTb2 = new MeshModel(new ResourceLocation("airwar", "meshes/bayraktar_tb2.mesh"));
            }
            return bayraktarTb2;
        }
        if (kind == DroneKind.QUEEN_HORNET) {
            if (queenHornet == null) {
                queenHornet = new MeshModel(new ResourceLocation("airwar", "meshes/queen_hornet.mesh"));
            }
            return queenHornet;
        }
        if (kind == DroneKind.VAMPIRE) {
            if (vampire == null) {
                vampire = new MeshModel(new ResourceLocation("airwar", "meshes/vampire.mesh"));
            }
            return vampire;
        }

        if (kind == DroneKind.FPV_SCOUT) {
            if (fpvScout == null) {
                fpvScout = new MeshModel(new ResourceLocation("airwar", "meshes/fpv_scout.mesh"));
            }
            return fpvScout;
        }
        if (kind == DroneKind.ELERON_3) {
            if (eleron3 == null) {
                eleron3 = new MeshModel(new ResourceLocation("airwar", "meshes/eleron_3.mesh"));
            }
            return eleron3;
        }
        if (kind == DroneKind.FP_5) {
            if (fp5 == null) {
                fp5 = new MeshModel(new ResourceLocation("airwar", "meshes/fp_5.mesh"));
            }
            return fp5;
        }
        if (kind == DroneKind.STRIZH) {
            if (strizh == null) {
                strizh = new MeshModel(new ResourceLocation("airwar", "meshes/strizh.mesh"));
                strizh.axial = true;
            }
            return strizh;
        }
        if (kind == DroneKind.TU_141) {
            if (tu141 == null) {
                tu141 = new MeshModel(new ResourceLocation("airwar", "meshes/tu_141.mesh"));
            }
            return tu141;
        }
        if (kind == DroneKind.KUB_BLA) {
            if (kubBla == null) {
                kubBla = new MeshModel(new ResourceLocation("airwar", "meshes/kub_bla.mesh"));
            }
            return kubBla;
        }
        if (kind == DroneKind.ZALA_421_08) {
            if (zala42108 == null) {
                zala42108 = new MeshModel(new ResourceLocation("airwar", "meshes/zala_421_08.mesh"));
            }
            return zala42108;
        }
        if (kind == DroneKind.ZALA_421_16E) {
            if (zala42116e == null) {
                zala42116e = new MeshModel(new ResourceLocation("airwar", "meshes/zala_421_16e.mesh"));
            }
            return zala42116e;
        }

        return null;
    }

    /** Vertex clustering: merges vertices that share a grid cell and face the same way. Props are left out. */
    private void buildLod(int nv) {
        float cell = Math.max(this.maxX - this.minX, Math.max(this.maxY - this.minY, this.maxZ - this.minZ)) / 24.0f;
        if (cell <= 0.0f) {
            return;
        }
        java.util.HashMap<Long, Integer> cells = new java.util.HashMap<>();
        int[] rep = new int[nv];
        for (int v = 0; v < nv; v++) {
            long key = (long)((this.pos[v * 3] - this.minX) / cell)
                    | (long)((this.pos[v * 3 + 1] - this.minY) / cell) << 8
                    | (long)((this.pos[v * 3 + 2] - this.minZ) / cell) << 16
                    | (this.nrmF[v * 3] < 0.0f ? 1L << 24 : 0L)
                    | (this.nrmF[v * 3 + 1] < 0.0f ? 1L << 25 : 0L)
                    | (this.nrmF[v * 3 + 2] < 0.0f ? 1L << 26 : 0L);
            Integer first = cells.putIfAbsent(key, v);
            rep[v] = first == null ? v : first;
        }
        int body = this.propStart > 0 && this.propStart < this.tris ? this.propStart : this.tris;
        int[] out = new int[body * 3];
        int n = 0;
        for (int t = 0; t < body; t++) {
            int a = rep[this.idx[t * 3]], b = rep[this.idx[t * 3 + 1]], c = rep[this.idx[t * 3 + 2]];
            if (a != b && b != c && a != c) {
                out[n++] = a;
                out[n++] = b;
                out[n++] = c;
            }
        }
        this.lodIdx = n > 0 ? java.util.Arrays.copyOf(out, n) : null;
    }

    /**
     * Склеивает соседние треугольники [from, to) в четырёхугольники: картинка та же, а вершин на отрисовку меньше
     * (игра всё равно рисует четырёхугольники, одиночный треугольник уходит с повторённой вершиной).
     */
    static int pairQuads(int[] ix, int from, int to, int[] out, int n) {
        java.util.HashMap<Long, Integer> edges = new java.util.HashMap<>();
        for (int t = from; t < to; t++) {
            for (int e = 0; e < 3; e++) {
                edges.put((long)ix[t * 3 + e] << 32 | ix[t * 3 + (e + 1) % 3], t);
            }
        }
        boolean[] used = new boolean[Math.max(0, to - from)];
        for (int t = from; t < to; t++) {
            if (used[t - from]) {
                continue;
            }
            used[t - from] = true;
            int q0 = ix[t * 3], q1 = ix[t * 3 + 1], q2 = ix[t * 3 + 2], q3 = q2;
            for (int e = 0; e < 3; e++) {
                int a = ix[t * 3 + e], b = ix[t * 3 + (e + 1) % 3];
                Integer s = edges.get((long)b << 32 | a);
                if (s == null || used[s - from]) {
                    continue;
                }
                used[s - from] = true;
                q0 = b;
                q1 = ix[t * 3 + (e + 2) % 3];
                q2 = a;
                q3 = ix[s * 3] + ix[s * 3 + 1] + ix[s * 3 + 2] - a - b;
                break;
            }
            out[n++] = q0;
            out[n++] = q1;
            out[n++] = q2;
            out[n++] = q3;
        }
        return n;
    }

    /** Quads for drawing: body first, then the propeller / each rotor, so the spinning parts stay separate. */
    private void buildQuads() {
        int[] out = new int[this.tris * 4];
        int ps = Math.max(0, Math.min(this.propStart, this.tris));
        int n = pairQuads(this.idx, 0, ps, out, 0);
        this.quadPropStart = n / 4;
        if (this.rotEnd != null) {
            this.quadRotEnd = new int[4];
            int from = ps;
            for (int g = 0; g < 4; g++) {
                int to = g == 3 ? this.tris : Math.max(from, Math.min(this.rotEnd[g], this.tris));
                n = pairQuads(this.idx, from, to, out, n);
                this.quadRotEnd[g] = n / 4;
                from = to;
            }
        } else {
            n = pairQuads(this.idx, ps, this.tris, out, n);
        }
        this.quads = java.util.Arrays.copyOf(out, n);
        if (this.lodIdx != null) {
            int[] far = new int[this.lodIdx.length / 3 * 4];
            int m = pairQuads(this.lodIdx, 0, this.lodIdx.length / 3, far, 0);
            this.lodQuads = java.util.Arrays.copyOf(far, m);
        }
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
            byte[] nrmBytes = new byte[nv * 3];
            b.get(nrmBytes);
            this.nrmF = new float[nv * 3];
            for (int i = 0; i < nrmBytes.length; ++i) {
                this.nrmF[i] = (float)nrmBytes[i] / 127.0f;
            }
            this.uv = new float[nv * 2];
            for (int i = 0; i < this.uv.length; ++i) {
                this.uv[i] = b.getFloat();
            }
            this.idx = new int[this.tris * 3];
            for (int i = 0; i < this.idx.length; ++i) {
                this.idx[i] = b.getShort() & 0xFFFF;
            }
            String fp = this.file.getPath();
            this.flip = false; // file winding now agrees with the normals for every mesh (shaders treat it as the front face)
            if (fp.endsWith("shahed_129.mesh")) { this.propCx = 0.0f; this.propCy = -14.004f; }
            else if (fp.endsWith("orion.mesh")) { this.propCx = 0.0f; this.propCy = -4.748f; }
           
            // Pre-scale positions and pivots to blocks (/16.0f) and pre-bake flip into idx
            float mnX = Float.MAX_VALUE, mnY = Float.MAX_VALUE, mnZ = Float.MAX_VALUE;
            float mxX = -Float.MAX_VALUE, mxY = -Float.MAX_VALUE, mxZ = -Float.MAX_VALUE;
            for (int i = 0; i < this.pos.length; i += 3) {
                float px = this.pos[i] / 16.0f;
                float py = this.pos[i + 1] / 16.0f;
                float pz = this.pos[i + 2] / 16.0f;
                this.pos[i] = px;
                this.pos[i + 1] = py;
                this.pos[i + 2] = pz;
                if (px < mnX) mnX = px; if (px > mxX) mxX = px;
                if (py < mnY) mnY = py; if (py > mxY) mxY = py;
                if (pz < mnZ) mnZ = pz; if (pz > mxZ) mxZ = pz;
            }
            this.minX = mnX; this.minY = mnY; this.minZ = mnZ;
            this.maxX = mxX; this.maxY = mxY; this.maxZ = mxZ;
            if (nv > 0) {
                this.avgU = this.uv[0];
                this.avgV = this.uv[1];
            }
            this.propCx /= 16.0f;
            this.propCy /= 16.0f;
            if (this.rotCx != null) {
                for (int i = 0; i < this.rotCx.length; i++) {
                    this.rotCx[i] /= 16.0f;
                    this.rotCz[i] /= 16.0f;
                }
            }
            if (this.flip) {
                for (int t = 0; t < this.tris; t++) {
                    int i1 = t * 3 + 1;
                    int i2 = t * 3 + 2;
                    int tmp = this.idx[i1];
                    this.idx[i1] = this.idx[i2];
                    this.idx[i2] = tmp;
                }
            }
            this.buildLod(nv);
            this.buildQuads();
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
        if (lodBox) {
            float cy = (this.minY + this.maxY) * 0.5f;
            float cz = (this.minZ + this.maxZ) * 0.5f;
            float cx = (this.minX + this.maxX) * 0.5f;
            emitQuad(vc, m4, m3, p, n, light, overlay, this.minX, cy, this.minZ, this.maxX, cy, this.minZ, this.maxX, cy, this.maxZ, this.minX, cy, this.maxZ, 0f, -1f, 0f);
            emitQuad(vc, m4, m3, p, n, light, overlay, cx, this.minY, this.minZ, cx, this.maxY, this.minZ, cx, this.maxY, this.maxZ, cx, this.minY, this.maxZ, 1f, 0f, 0f);
            return;
        }
        float cs = (float)Math.cos(propRad);
        float sn = (float)Math.sin(propRad);
        int[] ix = lod && this.lodQuads != null ? this.lodQuads : this.quads;
        int tEnd = ix.length / 4;
        for (int t = 0; t < tEnd; ++t) {
            boolean prop = !far && ix == this.quads && t >= this.quadPropStart;
            int grp = 0;
            float gcs = cs;
            float gsn = sn;
            if (prop && this.rotEnd != null) {
                while (grp < 3 && t >= this.quadRotEnd[grp]) {
                    grp++;
                }
                if ((grp & 1) != 0) {
                    gsn = -sn;
                }
            }

            int base = t * 4;
            for (int k = 0; k < 4; ++k) {
                int v = ix[base + k];
                int v3 = v * 3;
                float x = this.pos[v3];
                float y = this.pos[v3 + 1];
                float z = this.pos[v3 + 2];
                float nx = this.nrmF[v3];
                float ny = this.nrmF[v3 + 1];
                float nz = this.nrmF[v3 + 2];
                if (prop && this.rotEnd != null && this.axial) {
                    float dx = x - this.rotCx[grp];
                    float dy = y - this.rotCz[grp];
                    x = this.rotCx[grp] + dx * gcs - dy * gsn;
                    y = this.rotCz[grp] + dx * gsn + dy * gcs;
                    float rnx = nx * gcs - ny * gsn;
                    ny = nx * gsn + ny * gcs;
                    nx = rnx;
                } else if (prop && this.rotEnd != null) {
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
                p.set(x, y, z, 1.0f);
                m4.transform(p);
                n.set(nx, ny, nz);
                m3.transform(n);
                float u = this.uv[v * 2];
                float tv = this.uv[v * 2 + 1];
                vc.vertex(p.x(), p.y(), p.z(), 1.0f, 1.0f, 1.0f, 1.0f, u, tv, overlay, light, n.x(), n.y(), n.z());
            }
        }
    }

    private void emitQuad(VertexConsumer vc, Matrix4f m4, Matrix3f m3, Vector4f p, Vector3f n, int light, int overlay,
                          float x0, float y0, float z0, float x1, float y1, float z1,
                          float x2, float y2, float z2, float x3, float y3, float z3,
                          float nx, float ny, float nz) {
        n.set(nx, ny, nz);
        m3.transform(n);
        p.set(x0, y0, z0, 1f); m4.transform(p);
        vc.vertex(p.x(), p.y(), p.z(), 1f, 1f, 1f, 1f, avgU, avgV, overlay, light, n.x(), n.y(), n.z());
        p.set(x1, y1, z1, 1f); m4.transform(p);
        vc.vertex(p.x(), p.y(), p.z(), 1f, 1f, 1f, 1f, avgU, avgV, overlay, light, n.x(), n.y(), n.z());
        p.set(x2, y2, z2, 1f); m4.transform(p);
        vc.vertex(p.x(), p.y(), p.z(), 1f, 1f, 1f, 1f, avgU, avgV, overlay, light, n.x(), n.y(), n.z());
        p.set(x3, y3, z3, 1f); m4.transform(p);
        vc.vertex(p.x(), p.y(), p.z(), 1f, 1f, 1f, 1f, avgU, avgV, overlay, light, n.x(), n.y(), n.z());
    }
}
