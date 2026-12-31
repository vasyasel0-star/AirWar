package com.stxmods.airwar.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Map;

/**
 * .mesh loader. Header: magic, vertices, triangles, body triangles, then
 * AMS2: 4 rotor sizes, 4 x, 4 z; AMS3/AMSH: two floats (prop axis).
 */
public final class Mesh {
    private static final int AMSH = 0x48534D41, AMS2 = 0x32534D41, AMS3 = 0x33534D41, AMSN = 0x4E534D41;
    private static final Map<String, Mesh> CACHE = new HashMap<>();

    private float[] pos, nrm, uv, rx, rz;
    private int[] idx, rotorEnd;
    private int tris, body;
    private float propX, propY;
    /** Rotors that spin around the nose axis (Strizh): rz then holds the height of each hub. */
    private boolean axial;

    public static void clear() { CACHE.clear(); }

    public static Mesh get(String name) {
        return CACHE.computeIfAbsent(name, Mesh::load);
    }

    private static Mesh load(String name) {
        Mesh m = new Mesh();
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(AirWar.ID, "meshes/" + name + ".mesh");
        try (InputStream in = Minecraft.getInstance().getResourceManager().getResource(file).orElseThrow().open()) {
            ByteBuffer b = ByteBuffer.wrap(in.readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
            int magic = b.getInt();
            if (magic != AMSH && magic != AMS2 && magic != AMS3 && magic != AMSN) throw new IllegalStateException("bad magic");
            int nv = b.getInt();
            m.tris = b.getInt();
            m.body = b.getInt();
            if (magic == AMS2 || magic == AMSN) {
                int rotors = magic == AMSN ? b.getInt() : 4;
                m.rotorEnd = new int[rotors];
                int end = m.body;
                for (int i = 0; i < rotors; i++) m.rotorEnd[i] = end += b.getInt();
                m.rx = new float[rotors];
                m.rz = new float[rotors];
                for (int i = 0; i < rotors; i++) m.rx[i] = b.getFloat() / 16;
                for (int i = 0; i < rotors; i++) m.rz[i] = b.getFloat() / 16;
            } else {
                m.propX = b.getFloat() / 16;
                m.propY = b.getFloat() / 16;
            }
            m.axial = name.equals("strizh");
            // these files carry a wrong prop axis; the values are the area centroids of the blades
            if (name.equals("shahed_107")) { m.propX = 0; m.propY = 0.1f / 16; }
            if (name.equals("shahed_129")) { m.propX = 0; m.propY = -14.004f / 16; }
            if (name.equals("orion")) { m.propX = 0; m.propY = -4.748f / 16; }
            m.pos = new float[nv * 3];
            for (int i = 0; i < m.pos.length; i++) m.pos[i] = b.getFloat() / 16;
            m.nrm = new float[nv * 3];
            for (int i = 0; i < m.nrm.length; i++) m.nrm[i] = b.get() / 127f;
            m.uv = new float[nv * 2];
            for (int i = 0; i < m.uv.length; i++) m.uv[i] = b.getFloat();
            m.idx = new int[m.tris * 3];
            for (int i = 0; i < m.idx.length; i++) m.idx[i] = b.getShort() & 0xFFFF;
        } catch (Exception ex) {
            System.err.println("[AirWar] cannot load mesh " + file + ": " + ex);
            m.tris = 0;
        }
        return m;
    }

    private float[] box;

    /** How far below its origin the model reaches when turned like this. */
    public float depth(org.joml.Quaternionf turn) {
        if (box == null) {
            box = new float[6];
            if (pos != null) for (int v = 0; v < pos.length; v++) {
                box[v % 3] = Math.min(box[v % 3], pos[v]);
                box[v % 3 + 3] = Math.max(box[v % 3 + 3], pos[v]);
            }
        }
        float depth = 0;
        Vector3f corner = new Vector3f();
        for (int c = 0; c < 8; c++) { // the mesh is drawn turned half round and upside down: (x, -y, -z)
            corner.set(box[(c & 1) * 3], -box[1 + (c >> 1 & 1) * 3], -box[2 + (c >> 2 & 1) * 3]);
            depth = Math.max(depth, -turn.transform(corner).y);
        }
        return depth;
    }

    private float spanX, tailZ;

    /** Does triangle t belong to the part that can break off: 1 and 2 are the wings, 3 the tail. */
    private boolean belongs(int t, int part) {
        if (spanX == 0) {
            for (int v = 0; v < pos.length; v += 3) {
                spanX = Math.max(spanX, Math.abs(pos[v]));
                tailZ = Math.max(tailZ, pos[v + 2]);
            }
        }
        float x = 0, z = 0;
        for (int k = 0; k < 3; k++) {
            x += pos[idx[t * 3 + k] * 3] / 3;
            z += pos[idx[t * 3 + k] * 3 + 2] / 3;
        }
        return switch (part) {
            case 1 -> x > spanX * 0.28f;
            case 2 -> x < -spanX * 0.28f;
            default -> z > tailZ * 0.5f;
        };
    }

    public void render(PoseStack ps, VertexConsumer vc, int light, float spin) { render(ps, vc, light, spin, 0, false); }

    /** broken: the part that came off; piece: draw only that part, otherwise everything but it. */
    public void render(PoseStack ps, VertexConsumer vc, int light, float spin, int broken, boolean piece) {
        Matrix4f m4 = ps.last().pose();
        Matrix3f m3 = ps.last().normal();
        Vector4f p = new Vector4f();
        Vector3f n = new Vector3f();
        float cos = (float) Math.cos(spin), sin = (float) Math.sin(spin);
        for (int t = 0; t < tris; t++) {
            if (broken != 0 && belongs(t, broken) != piece) continue;
            int rotor = -1;
            if (t >= body && rotorEnd != null) {
                rotor = 0;
                while (rotor < rotorEnd.length - 1 && t >= rotorEnd[rotor]) rotor++;
            }
            for (int k = 0; k < 4; k++) { // the buffer wants quads: repeat the last corner
                int v = idx[t * 3 + Math.min(k, 2)];
                float x = pos[v * 3], y = pos[v * 3 + 1], z = pos[v * 3 + 2];
                float nx = nrm[v * 3], ny = nrm[v * 3 + 1], nz = nrm[v * 3 + 2];
                if (rotor >= 0 && axial) {
                    float s = (rotor & 1) == 0 ? sin : -sin;
                    float dx = x - rx[rotor], dy = y - rz[rotor], ox = nx;
                    x = rx[rotor] + dx * cos - dy * s;
                    y = rz[rotor] + dx * s + dy * cos;
                    nx = ox * cos - ny * s;
                    ny = ox * s + ny * cos;
                } else if (rotor >= 0) { // quad rotor: spins around the vertical axis
                    float s = (rotor & 1) == 0 ? sin : -sin;
                    float dx = x - rx[rotor], dz = z - rz[rotor], ox = nx;
                    x = rx[rotor] + dx * cos - dz * s;
                    z = rz[rotor] + dx * s + dz * cos;
                    nx = ox * cos - nz * s;
                    nz = ox * s + nz * cos;
                } else if (t >= body) { // plane prop: spins around the nose axis
                    float dx = x - propX, dy = y - propY, ox = nx;
                    x = propX + dx * cos - dy * sin;
                    y = propY + dx * sin + dy * cos;
                    nx = ox * cos - ny * sin;
                    ny = ox * sin + ny * cos;
                }
                p.set(x, y, z, 1).mul(m4);
                n.set(nx, ny, nz).mul(m3);
                vc.addVertex(p.x, p.y, p.z, -1, uv[v * 2], uv[v * 2 + 1], OverlayTexture.NO_OVERLAY, light, n.x, n.y, n.z);
            }
        }
    }
}
