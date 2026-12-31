/*
 * AirWar - volumetric explosion and rocket-launch effects.
 * Replaces the old vanilla-particle fireball with a custom billboard particle system:
 *  - alpha-blended, lit smoke (mushroom cloud, launch plume, dust ring)
 *  - additive fire / glow / ground-glow / shockwave ring
 */
package com.stxmods.airwar.client.handler;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.stxmods.airwar.DroneEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

public final class BlastFx {
    private static final ResourceLocation SMOKE = tex("smoke_atlas");
    private static final ResourceLocation GLOW = tex("glow_soft");
    private static final ResourceLocation ORANGE = tex("glow_orange");
    private static final ResourceLocation RING = tex("ring");
    private static final ResourceLocation FLASH = tex("flash_a");
    private static final ResourceLocation[] FIRE = {tex("fire_a0"), tex("fire_a1"), tex("fire_a2"), tex("fire_a3")};
    // Glow textures with a real alpha channel. RenderType.eyes (additive) is NOT used any more: it is invisible/black with shader packs.
    private static final ResourceLocation GLOW_ADD = tex("blast_glow");
    private static final ResourceLocation FLASH_ADD = tex("blast_core");
    /** White disc with a wide opaque plateau and a soft limb: the body of the explosion sphere. */
    private static final ResourceLocation SPHERE = tex("blast_sphere");
    private static final ResourceLocation[] FIRE_ADD = {tex("fire_a0"), tex("fire_a1"), tex("fire_a2"), tex("fire_a3")};

    // particle types
    private static final int T_SMOKE = 0, T_FIRE = 1, T_GLOW = 2, T_ORANGE = 3, T_GROUND = 4, T_RING = 5, T_FLASH = 6;
    /** Explosion only, drawn additively: soft glow / sparks, white-hot core, fire. */
    private static final int T_BLOOM = 7, T_CORE = 8, T_EMBER = 9;
    /** One layer of the smooth explosion sphere (swells, hangs, cools to orange and fades; see render). */
    private static final int T_SPHERE = 10;

    // ---- tuning knobs (brightness 0..1 of the smoke; sizes are multiplied in render) ----
    /** Launch smoke: light, almost white. */
    private static final float LAUNCH_SMOKE_MIN = 0.90f, LAUNCH_SMOKE_MAX = 1.00f;
    /** Smoke of the fireball right after the hit (starts lighter, warm grey). */
    private static final float BLAST_SMOKE_MIN = 0.64f, BLAST_SMOKE_MAX = 0.78f;
    /** Mushroom / long column after the hit: ordinary grey (was almost black 0.10-0.26). */
    private static final float COLUMN_SMOKE_MIN = 0.50f, COLUMN_SMOKE_MAX = 0.62f;
    /** glow_orange.png is a normal square soft glow now (the old orange_glow.png strip was the cause of the hard disc). */
    private static final float ORANGE_V1 = 1.0f;

    private static final int MAX_PARTICLES = 4500;
    /** Effects are visible from this far (blocks). Vanilla fog / far plane may still cut them earlier. */
    private static final double MAX_DRAW_DIST = 384.0; // 24 chunks
    private static final List<Pt> PARTS = new ArrayList<>();
    // reused every frame instead of allocating new lists
    private static final List<Pt> SMOKE_DRAW = new ArrayList<>();
    private static final List<Pt> ADD_DRAW = new ArrayList<>();
    private static final List<Column> COLUMNS = new ArrayList<>();
    private static final Map<Integer, Track> TRACKS = new HashMap<>();

    private BlastFx() {
    }

    // ------------------------------------------------------------------ particle

    private static final class Pt {
        int type, variant;
        double x, y, z, px, py, pz, vx, vy, vz;
        double sx, sy, sz, tx, ty, tz;
        int move;
        float drag = 1f, buoy;
        float size0 = 1f, size1 = 1f;
        int life = 20, age, delay;
        float rot, prot, spin;
        float r = 1f, g = 1f, b = 1f, alpha = 1f;
        float heat, heatEnd = 0.3f;
        float fade = 1.5f, fin = 0.08f;
        /** Explosion smoke: stays dense longer and glows additively from inside. */
        boolean blast;
        int light = 0xF000F0;
        double camDist;
        double key;

        Pt at(double x, double y, double z) {
            this.x = this.px = this.sx = x;
            this.y = this.py = this.sy = y;
            this.z = this.pz = this.sz = z;
            return this;
        }

        Pt vel(double x, double y, double z) {
            this.vx = x;
            this.vy = y;
            this.vz = z;
            return this;
        }

        Pt to(double x, double y, double z, int moveTicks) {
            this.tx = x;
            this.ty = y;
            this.tz = z;
            this.move = moveTicks;
            return this;
        }

        Pt size(float a, float b) {
            this.size0 = a;
            this.size1 = b;
            return this;
        }

        Pt life(int l, int d) {
            this.life = Math.max(1, l);
            this.delay = d;
            return this;
        }

        Pt tint(float r, float g, float b, float a) {
            this.r = r;
            this.g = g;
            this.b = b;
            this.alpha = a;
            return this;
        }

        Pt heat(float h, float end) {
            this.heat = h;
            this.heatEnd = end;
            return this;
        }

        Pt phys(float drag, float buoy) {
            this.drag = drag;
            this.buoy = buoy;
            return this;
        }

        Pt spin(float rot, float spin) {
            this.rot = this.prot = rot;
            this.spin = spin;
            return this;
        }

        Pt env(float fin, float fade) {
            this.fin = fin;
            this.fade = fade;
            return this;
        }

        Pt blast() {
            this.blast = true;
            return this;
        }
    }

    private static Pt add(int type, int variant) {
        Pt p = new Pt();
        p.type = type;
        p.variant = variant;
        if (PARTS.size() >= MAX_PARTICLES) {
            PARTS.remove(0);
        }
        PARTS.add(p);
        return p;
    }

    private static int sampleLight(ClientLevel lv, double x, double y, double z) {
        try {
            return LevelRenderer.getLightColor(lv, BlockPos.containing(x, y, z));
        } catch (Throwable t) {
            return 0xF000F0;
        }
    }

    // ------------------------------------------------------------------ explosion

    private static final class Column {
        final Vec3 at;
        final float power;
        final boolean incendiary;
        final int end;
        int age;

        Column(Vec3 at, float power, boolean incendiary, int end) {
            this.at = at;
            this.power = power;
            this.incendiary = incendiary;
            this.end = end;
        }
    }

    /**
     * Explosion like the reference video (a Shahed hit seen from ~100 blocks):
     *  1) a blinding white-yellow ball with a huge soft halo ("a second sun") that tints the sky for ~1.5 s;
     *  2) bright sparks thrown up in a fan;
     *  3) after ~0.4 s a big brown-grey mushroom cap grows out of the ball, lit orange from below while it is hot,
     *     with a faint thin stem and a clear gap above the ground;
     *  4) a wide, low dust skirt rolls out along the ground (about 3 ball radii);
     *  5) the cloud hangs for 8-10 s, slowly rising and spreading.
     * The ball, fire, sparks and the inner glow of the smoke are additive (they only add light), so the ball is a glowing
     * sphere and not a flat red disc.
     */
    public static void explosion(Vec3 at, float power, boolean incendiary, boolean wreck, RandomSource r) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel lv = mc.level;
        if (lv == null || mc.player == null) {
            return;
        }
        double dist = mc.player.position().distanceTo(at);
        // screen-space glow (HUD layer, survives shader packs) is spawned even for far explosions: it is the visible flash on the horizon
        float P0 = Mth.clamp(wreck ? Math.max(power, 4.5f) : power, 0.8f, 12.0f);
        BlastGlow.spawn(at, 1.8f + P0 * 0.5f, P0);
        if (dist > MAX_DRAW_DIST) {
            return;
        }
        float P = Mth.clamp(wreck ? Math.max(power, 4.5f) : power, 0.8f, 12.0f); // a crashed drone gets the same full ball as a warhead
        // level of detail: far away -> fewer particles, but the ball and the cloud always stay
        float lod = (float) Mth.clamp(1.25 - dist / 420.0, 0.35, 1.0);
        float dc = (float) (dist * 0.005);

        float R = 1.8f + P * 0.5f;
        double cy = at.y + R * 0.6;

        // ===== PHASE 1 (0 - 2.8 s): one smooth glowing sphere, like the reference video =====
        // No fire sprites: a white-hot core inside a yellow body and an orange halo. It swells in ~0.15 s,
        // hangs there, then from ~1.5 s cools to orange, shrinks a little and fades out while the smoke takes over.
        float Rb = R * 1.2f;              // radius of the fireball
        double bcy = at.y + Rb * 0.95;     // it sits on the ground, the horizon cuts off only its bottom
        // 1) very short blinding flash
        add(T_CORE, 0).at(at.x, bcy, at.z).size(R * 0.9f + dc, R * 1.35f + dc).life(8, 0)
                .tint(1f, 0.98f, 0.9f, 1f).env(0.02f, 1.7f);
        add(T_BLOOM, 0).at(at.x, bcy, at.z).size(R * 3.2f + dc * 2f, R * 3.8f + dc * 2f).life(14, 0)
                .tint(1f, 0.85f, 0.6f, 0.8f).env(0.03f, 1.8f);
        // 2) the sphere: four camera-facing layers (variant 0 = sphere disc texture, 1 = soft glow), drawn big to small
        add(T_SPHERE, 1).at(at.x, bcy, at.z).vel(0, 0.015, 0).size(Rb * 10.0f + dc * 3f, 0).life(46, 0)
                .tint(1f, 0.72f, 0.6f, 0.26f);   // wide warm glow over the sky
        add(T_SPHERE, 1).at(at.x, bcy, at.z).vel(0, 0.015, 0).size(Rb * 5.0f + dc * 2f, 0).life(56, 0)
                .tint(1f, 0.8f, 0.5f, 0.55f);    // orange-yellow halo around the ball
        add(T_SPHERE, 1).at(at.x, bcy, at.z).vel(0, 0.015, 0).size(Rb * 3.6f + dc, 0).life(54, 0)
                .tint(1f, 0.98f, 0.7f, 0.9f);   // soft yellow rim around the white ball
        add(T_SPHERE, 0).at(at.x, bcy, at.z).vel(0, 0.015, 0).size(Rb * 1.8f + dc * 0.6f, 0).life(48, 0)
                .tint(1f, 1f, 0.96f, 1f);        // white-hot core (the shader ball adds the rest)
        // 3) the ground under the ball is lit orange
        add(T_BLOOM, 0).at(at.x, at.y + 0.4, at.z).size(Rb * 2.8f, Rb * 3.4f).life(60, 0)
                .tint(1f, 0.5f, 0.14f, 0.55f).env(0.05f, 1.2f);
        // licking flames and sparks thrown out of the ball; they live up to 2.5 s
        int sparkN = (int) Mth.clamp((34 + P * 6) * lod, 18, 90);
        for (int i = 0; i < sparkN; i++) {
            double az = r.nextDouble() * Math.PI * 2.0;
            double elev = Math.toRadians(25.0 + r.nextDouble() * 60.0);
            double sp = (0.3 + r.nextDouble() * 0.6) * (0.7 + R * 0.08);
            double hz = Math.cos(elev) * sp;
            add(T_BLOOM, 0).at(at.x, bcy, at.z).vel(Math.cos(az) * hz, Math.sin(elev) * sp, Math.sin(az) * hz)
                    .phys(0.965f, -0.02f).size(0.3f + R * 0.03f, 0.15f).life(24 + r.nextInt(36), r.nextInt(4))
                    .tint(1f, 0.78f, 0.4f, 1f).env(0.01f, 0.7f);
        }

        // 4) mushroom cap: grows out of the ball and stops high above the ground
        int smokeDelay = 34 + r.nextInt(6);
        float Rc = R * 1.4f;
        float Hc = R * 2.7f;
        int capN = (int) Mth.clamp((70 + P * 8) * lod, 36, 150);
        for (int i = 0; i < capN; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.6, r.nextGaussian()).normalize();
            double rr = Rc * (0.25 + 0.75 * Math.cbrt(r.nextDouble()));
            double tx = at.x + d.x * rr, tz = at.z + d.z * rr;
            double ty = at.y + Hc + d.y * rr * 0.75;
            float s0 = Rc * (0.3f + r.nextFloat() * 0.18f);
            float[] c = blastSmokeColour(r);
            // puffs at the bottom of the cap sit right above the fire and glow brighter
            float hot = Mth.clamp(0.55f + 0.45f * (float) -d.y, 0.3f, 1f);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + d.x * R * 0.35, cy + d.y * R * 0.3, at.z + d.z * R * 0.35)
                    .to(tx, ty, tz, 40 + r.nextInt(20))
                    .vel(d.x * 0.004, 0.01, d.z * 0.004).phys(0.995f, 0.0001f)
                    .size(s0 * 0.55f, s0 * 1.6f).life(170 + r.nextInt(70), smokeDelay + r.nextInt(6))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 1.2f).tint(c[0], c[1], c[2], 0.9f)
                    .heat(hot, 0.15f).blast();
            p.light = sampleLight(lv, tx, ty, tz);
        }

        // faint thin stem between the ground and the cap
        int stemN = (int) Mth.clamp((10 + P * 1.5f) * lod, 6, 26);
        double stemTop = Hc - Rc * 0.5;
        for (int i = 0; i < stemN; i++) {
            double ang = r.nextDouble() * Math.PI * 2.0;
            double rad = R * 0.12 * r.nextDouble();
            double rx = Math.cos(ang) * rad, rz = Math.sin(ang) * rad;
            float s0 = R * (0.22f + r.nextFloat() * 0.1f);
            float[] c = blastSmokeColour(r);
            double ty = at.y + R * 0.5 + (stemTop - R * 0.5) * (i + r.nextDouble()) / stemN;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + rx, at.y + 0.5 + r.nextDouble() * R * 0.4, at.z + rz)
                    .to(at.x + rx, ty, at.z + rz, 30 + r.nextInt(16))
                    .vel(rx * 0.004, 0.006, rz * 0.004).phys(0.99f, 0.0001f)
                    .size(s0 * 0.7f, s0 * 1.4f).life(120 + r.nextInt(50), smokeDelay + 4)
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(c[0], c[1], c[2], 0.45f)
                    .heat(0.5f, 0.18f).blast();
            p.light = sampleLight(lv, p.tx, p.ty, p.tz);
        }

        // 5) wide low dust skirt that rolls out along the ground and stays there
        int skirtN = (int) Mth.clamp((44 + P * 6) * lod, 24, 110);
        double reach = R * 3.0;
        for (int i = 0; i < skirtN; i++) {
            double a = Math.PI * 2 * i / skirtN + r.nextDouble() * 0.2;
            double ca = Math.cos(a), sa = Math.sin(a);
            double dEnd = reach * (0.55 + 0.45 * r.nextDouble());
            double py = at.y + 0.3 + r.nextDouble() * R * 0.22;
            float s0 = R * (0.32f + r.nextFloat() * 0.16f);
            float[] c = blastSmokeColour(r);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + ca * R * 0.4, py, at.z + sa * R * 0.4)
                    .to(at.x + ca * dEnd, py + r.nextDouble() * R * 0.18, at.z + sa * dEnd, 22 + r.nextInt(16))
                    .vel(ca * 0.01, 0.003, sa * 0.01).phys(0.99f, 0.00005f)
                    .size(s0 * 0.6f, s0 * 1.7f).life(150 + r.nextInt(60), 12 + r.nextInt(8))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(c[0] * 1.05f, c[1] * 1.03f, c[2], 0.85f)
                    .heat(0.7f, 0.14f).blast();
            p.light = sampleLight(lv, p.tx, p.ty, p.tz);
        }
        // filler inside the skirt, so it reads as a solid band and not as a hollow ring
        int fillN = skirtN / 3;
        for (int i = 0; i < fillN; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            double ca = Math.cos(a), sa = Math.sin(a);
            double dEnd = reach * 0.6 * Math.sqrt(r.nextDouble());
            double py = at.y + 0.4 + r.nextDouble() * R * 0.25;
            float s0 = R * (0.38f + r.nextFloat() * 0.16f);
            float[] c = blastSmokeColour(r);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + ca * R * 0.2, py, at.z + sa * R * 0.2)
                    .to(at.x + ca * dEnd, py + R * 0.15, at.z + sa * dEnd, 26 + r.nextInt(14))
                    .vel(0, 0.004, 0).phys(0.99f, 0.00005f)
                    .size(s0 * 0.6f, s0 * 1.6f).life(150 + r.nextInt(50), 14 + r.nextInt(8))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(c[0], c[1], c[2], 0.8f)
                    .heat(0.8f, 0.14f).blast();
            p.light = sampleLight(lv, p.tx, p.ty, p.tz);
        }

        // procedural fire balls: the main hot ball and a smaller one that rises out of it
        realistic(lv, at, P, R, Rb, bcy, lod, smokeDelay, r);

        // 6) only burning targets keep a small smoke plume afterwards; a plain hit leaves just the cap and the skirt
        if (incendiary && !wreck) {
            COLUMNS.add(new Column(at, Math.min(P, 4f), true, 160));
        }
    }

    /**
     * Extra layers on top of the base blast so it reads as volumetric (own implementation, drawn with the same
     * sprite system): turbulent fire shell around the ball, fast ground shock ring, dark rolled cap rim,
     * denser stem and ballistic debris.
     */
    private static void realistic(ClientLevel lv, Vec3 at, float P, float R, float Rb, double bcy, float lod, int smokeDelay, RandomSource r) {
        // A) turbulent fire shell: billowing fire sprites that expand out of the ball and cool white -> orange -> red
        int fireN = (int) Mth.clamp((22 + P * 3) * lod, 12, 50);
        for (int i = 0; i < fireN; i++) {
            Vec3 d = new Vec3(r.nextGaussian(), Math.abs(r.nextGaussian()) * 0.8 + 0.1, r.nextGaussian()).normalize();
            double rr = Rb * (0.2 + 0.6 * Math.cbrt(r.nextDouble()));
            float s0 = Rb * (0.55f + r.nextFloat() * 0.45f);
            double sp = 0.05 * Rb;
            add(T_FIRE, r.nextInt(4)).at(at.x + d.x * rr, bcy + d.y * rr * 0.8, at.z + d.z * rr)
                    .vel(d.x * sp, d.y * sp + 0.02, d.z * sp).phys(0.93f, 0.004f)
                    .size(s0 * 0.7f, s0 * 1.25f).life(28 + r.nextInt(22), r.nextInt(4))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(1f, 1f, 1f, 0.45f);
        }

        // B) shock ring: a fast, pale dust ring racing out along the ground
        int ringN = (int) Mth.clamp(36 * lod, 18, 48);
        double ringReach = R * 5.5;
        for (int i = 0; i < ringN; i++) {
            double a = Math.PI * 2 * i / ringN + r.nextDouble() * 0.15;
            double ca = Math.cos(a), sa = Math.sin(a);
            double dEnd = ringReach * (0.9 + 0.2 * r.nextDouble());
            double py = at.y + 0.25 + r.nextDouble() * 0.5;
            float s0 = R * (0.22f + r.nextFloat() * 0.12f);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + ca * R * 0.5, py, at.z + sa * R * 0.5)
                    .to(at.x + ca * dEnd, py + 0.6, at.z + sa * dEnd, 16 + r.nextInt(6))
                    .vel(0, 0.002, 0).phys(0.99f, 0f)
                    .size(s0, s0 * 1.8f).life(70 + r.nextInt(30), 2 + r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(0.78f, 0.74f, 0.66f, 0.55f)
                    .heat(0.4f, 0.08f).blast();
            p.light = sampleLight(lv, p.tx, p.ty, p.tz);
        }

        // C) dark rim of the mushroom cap, gives the cap a defined rolled edge and a dark underside
        float Rc = R * 1.4f;
        float Hc = R * 2.7f;
        int rimN = (int) Mth.clamp(30 * lod, 16, 40);
        for (int i = 0; i < rimN; i++) {
            double a = Math.PI * 2 * i / rimN + r.nextDouble() * 0.2;
            double ca = Math.cos(a), sa = Math.sin(a);
            double rr = Rc * (1.0 + 0.15 * r.nextDouble());
            double tx = at.x + ca * rr, tz = at.z + sa * rr;
            double ty = at.y + Hc + (r.nextDouble() - 0.3) * Rc * 0.35;
            float s0 = Rc * (0.32f + r.nextFloat() * 0.14f);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x, at.y + R * 0.9, at.z)
                    .to(tx, ty, tz, 44 + r.nextInt(16))
                    .vel(ca * 0.003, 0.008, sa * 0.003).phys(0.995f, 0.0001f)
                    .size(s0 * 0.5f, s0 * 1.5f).life(190 + r.nextInt(60), smokeDelay + 2 + r.nextInt(6))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 1.2f).tint(0.30f, 0.27f, 0.24f, 0.92f)
                    .heat(0.7f, 0.15f).blast();
            p.light = sampleLight(lv, tx, ty, tz);
        }

        // D) denser, darker stem so the column is visible between the ground and the cap
        int stemN = (int) Mth.clamp((14 + P * 2) * lod, 8, 30);
        double stemTop = Hc - Rc * 0.4;
        for (int i = 0; i < stemN; i++) {
            double ang = r.nextDouble() * Math.PI * 2.0;
            double rad = R * 0.22 * r.nextDouble();
            double rx = Math.cos(ang) * rad, rz = Math.sin(ang) * rad;
            float s0 = R * (0.26f + r.nextFloat() * 0.12f);
            double ty = at.y + R * 0.5 + (stemTop - R * 0.5) * (i + r.nextDouble()) / stemN;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x + rx, at.y + 0.5 + r.nextDouble() * R * 0.4, at.z + rz)
                    .to(at.x + rx, ty, at.z + rz, 30 + r.nextInt(16))
                    .vel(rx * 0.004, 0.006, rz * 0.004).phys(0.99f, 0.0001f)
                    .size(s0 * 0.7f, s0 * 1.4f).life(130 + r.nextInt(50), smokeDelay + 2)
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(0.36f, 0.32f, 0.28f, 0.6f)
                    .heat(0.5f, 0.18f).blast();
            p.light = sampleLight(lv, p.tx, p.ty, p.tz);
        }

        // E) ballistic debris: dark chunks thrown up and out that fall back down
        int debN = (int) Mth.clamp((14 + P * 2) * lod, 8, 30);
        for (int i = 0; i < debN; i++) {
            double az = r.nextDouble() * Math.PI * 2.0;
            double elev = Math.toRadians(35.0 + r.nextDouble() * 50.0);
            double sp = (0.5 + r.nextDouble() * 0.7) * (0.8 + R * 0.06);
            double hz = Math.cos(elev) * sp;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(at.x, at.y + 0.8, at.z)
                    .vel(Math.cos(az) * hz, Math.sin(elev) * sp, Math.sin(az) * hz).phys(0.985f, -0.035f)
                    .size(0.35f + r.nextFloat() * 0.35f, 0.5f + r.nextFloat() * 0.4f).life(36 + r.nextInt(30), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 6f).tint(0.16f, 0.13f, 0.11f, 1f).env(0.02f, 1f);
            p.light = sampleLight(lv, at.x, at.y + 2, at.z);
        }
    }

    /** Brown-grey explosion smoke: mostly earthy brown, some lighter grey puffs and a few dark ones. */
    private static float[] blastSmokeColour(RandomSource r) {
        float k = r.nextFloat();
        if (k < 0.2f) {
            float g = 0.56f + r.nextFloat() * 0.12f; // grey
            return new float[]{g, g * 0.97f, g * 0.93f};
        }
        float v = k < 0.32f ? 0.26f + r.nextFloat() * 0.08f : 0.38f + r.nextFloat() * 0.18f; // dark / brown
        return new float[]{v, v * 0.86f, v * 0.72f};
    }

    // ------------------------------------------------------------------ launch

    private static final class Track {
        final Vec3 pad;
        final float scale;
        Vec3 last;
        int miss;
        int ticks;

        Track(Vec3 pad, float scale) {
            this.pad = pad;
            this.scale = scale;
        }
    }

    /** Called when a non-FPV drone is fired from a launcher: big start cloud + ground glow, then the plume follows the drone. */
    public static void launch(int netId, Vec3 pad, float yawDeg, float scale) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel lv = mc.level;
        if (lv == null || mc.player == null) {
            return;
        }
        double dist = mc.player.position().distanceTo(pad);
        if (dist > 1500.0) {
            return;
        }
        RandomSource r = lv.random;
        float lod = (float) Mth.clamp(1.3 - dist / 300.0, 0.4, 1.0);
        float s = Mth.clamp(scale, 1.2f, 6f);
        double yaw = Math.toRadians(yawDeg);
        double rx = Math.sin(yaw), rz = -Math.cos(yaw); // direction behind the drone
        TRACKS.put(netId, new Track(pad, s));

        // ignition flash (camera-facing only: no flat orange disc / ring on the ground any more)
        add(T_GLOW, 0).at(pad.x, pad.y + 0.9, pad.z).size(2.2f + s * 0.45f, 3.6f + s * 0.85f).life(10, 0)
                .tint(1f, 0.7f, 0.35f, 0.9f).env(0.02f, 1.6f);

        // fire under the nozzle
        int fireN = (int) (16 * lod);
        for (int i = 0; i < fireN; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            double rad = r.nextDouble() * 0.6;
            float s0 = (0.8f + s * 0.25f) * (0.6f + r.nextFloat() * 0.6f);
            add(T_FIRE, r.nextInt(4)).at(pad.x + Math.cos(a) * rad, pad.y + 0.4, pad.z + Math.sin(a) * rad)
                    .vel(rx * 0.25 + Math.cos(a) * 0.08, 0.02 + r.nextDouble() * 0.06, rz * 0.25 + Math.sin(a) * 0.08)
                    .phys(0.88f, 0f).size(s0, s0 * 2.0f).life(9 + r.nextInt(8), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 14f);
        }

        // backblast cloud thrown behind and around the launcher
        int backN = Math.max(6, (int) ((34 + s * 4) * lod * 0.5f));
        for (int i = 0; i < backN; i++) {
            double spread = (r.nextDouble() - 0.5) * 2.2; // +-63 degrees around "behind"
            double ang = Math.atan2(rz, rx) + spread;
            if (r.nextInt(4) == 0) {
                ang = r.nextDouble() * Math.PI * 2; // some billows go everywhere
            }
            double sp = 0.12 + r.nextDouble() * 0.55;
            float s0 = (1.2f + s * 0.3f) * (0.7f + r.nextFloat() * 0.6f) * 0.75f;
            float g = LAUNCH_SMOKE_MIN + r.nextFloat() * (LAUNCH_SMOKE_MAX - LAUNCH_SMOKE_MIN);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(pad.x + Math.cos(ang) * 0.5, pad.y + 0.5, pad.z + Math.sin(ang) * 0.5)
                    .vel(Math.cos(ang) * sp, 0.01 + r.nextDouble() * 0.05, Math.sin(ang) * sp).phys(0.925f, 0.0014f)
                    .size(s0, s0 * (2.6f + r.nextFloat() * 1.0f)).life((int) ((110 + r.nextInt(80)) * 0.68f), r.nextInt(4))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g, 0.85f)
                    .heat(0.35f, 0.22f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }
        // low dust ring
        int ringN = Math.max(5, (int) (18 * lod * 0.5f));
        for (int i = 0; i < ringN; i++) {
            double a = Math.PI * 2 * i / ringN + r.nextDouble() * 0.3;
            double sp = 0.35 + r.nextDouble() * 0.45;
            float g = LAUNCH_SMOKE_MIN - 0.08f + r.nextFloat() * 0.1f;
            Pt p = add(T_SMOKE, r.nextInt(4)).at(pad.x + Math.cos(a), pad.y + 0.4, pad.z + Math.sin(a))
                    .vel(Math.cos(a) * sp, 0.01, Math.sin(a) * sp).phys(0.9f, 0.0006f)
                    .size(0.75f, (3.0f + s * 0.5f) * 0.75f).life((int) ((60 + r.nextInt(40)) * 0.68f), r.nextInt(3))
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 4f).tint(g, g, g * 0.97f, 0.55f)
                    .heat(0.15f, 0.2f);
            p.light = sampleLight(lv, p.x, p.y, p.z);
        }
    }

    private static void tickTracks(ClientLevel lv) {
        if (TRACKS.isEmpty()) {
            return;
        }
        RandomSource r = lv.random;
        Iterator<Map.Entry<Integer, Track>> it = TRACKS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Track> e = it.next();
            Track tr = e.getValue();
            DroneEntity d = lv.getEntity(e.getKey()) instanceof DroneEntity x ? x : null;
            tr.ticks++;
            if (d == null) {
                if (++tr.miss > 25 || tr.ticks > 200) {
                    it.remove();
                }
                continue;
            }
            tr.miss = 0;
            int age = tr.ticks;
            if (age >= 100 || tr.ticks > 260) {
                it.remove();
                continue;
            }
            emitPlume(lv, r, tr, d, age);
        }
    }

    private static void emitPlume(ClientLevel lv, RandomSource r, Track tr, DroneEntity d, int age) {
        float yaw = (float) Math.toRadians(d.getYRot());
        float pitch = (float) Math.toRadians(d.getXRot());
        double cp = Math.cos(pitch);
        Vec3 fwd = new Vec3(-Math.sin(yaw) * cp, -Math.sin(pitch), Math.cos(yaw) * cp);
        float len = Math.max(1.0f, d.droneType().quad ? 1f : 3f);
        Vec3 nozzle = d.position().subtract(fwd.scale(len * 0.5));
        Vec3 last = tr.last == null || last2(tr.last, nozzle) > 80.0 ? nozzle : tr.last;
        tr.last = nozzle;

        boolean boost = age < 42;
        float k = boost ? 1f : Mth.clamp(1f - (age - 42) / 16f, 0f, 1f);
        boolean thin = k <= 0f;
        double segLen = last.distanceTo(nozzle);
        float sc = tr.scale;

        // --- thick smoke trail along the flight path
        int rawSmokeN = boost ? Mth.clamp((int) Math.ceil(segLen * 2.5), 5, 14) : (thin ? 1 : 3 + (int) (4 * k));
        int smokeN = Math.max(1, Math.round(rawSmokeN * 0.5f));
        for (int i = 0; i < smokeN; i++) {
            double u = r.nextDouble();
            Vec3 pos = last.add(nozzle.subtract(last).scale(u));
            float s0 = (0.55f + sc * 0.16f) * (0.8f + r.nextFloat() * 0.35f) * (thin ? 0.6f : 1f) * 0.75f;
            float g = LAUNCH_SMOKE_MIN + r.nextFloat() * (LAUNCH_SMOKE_MAX - LAUNCH_SMOKE_MIN);
            int life = (int) ((thin ? 80 + r.nextInt(40) : 150 + r.nextInt(50)) * 0.68f);
            Pt p = add(T_SMOKE, r.nextInt(4)).at(pos.x + r.nextGaussian() * 0.15, pos.y + r.nextGaussian() * 0.15, pos.z + r.nextGaussian() * 0.15)
                    .vel(r.nextGaussian() * 0.012 - fwd.x * 0.03, r.nextGaussian() * 0.01 - fwd.y * 0.03 + 0.004, r.nextGaussian() * 0.012 - fwd.z * 0.03)
                    .phys(0.965f, 0.0005f).size(s0, s0 * (3.2f + r.nextFloat() * 0.8f)).life(life, 0)
                    .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g, thin ? 0.4f : 0.8f)
                    .heat(boost ? 0.45f : 0.25f * k, 0.15f);
            p.light = sampleLight(lv, pos.x, pos.y, pos.z);
        }

        // --- exhaust flame pushing the drone
        if (k > 0f) {
            double flame = Math.max(segLen, 1.2 + sc * 0.5) * (0.6 + 0.4 * k);
            int fireN = (int) (3 + 2 * k);
            for (int i = 0; i < fireN; i++) {
                double f = r.nextDouble();
                Vec3 pos = nozzle.subtract(fwd.scale(flame * f));
                float s0 = (0.35f + sc * 0.12f) * (1.05f - 0.55f * (float) f) * (0.8f + r.nextFloat() * 0.35f) * (0.5f + 0.5f * k);
                add(T_FIRE, r.nextInt(4)).at(pos.x + r.nextGaussian() * 0.06, pos.y + r.nextGaussian() * 0.06, pos.z + r.nextGaussian() * 0.06)
                        .vel(-fwd.x * 0.1, -fwd.y * 0.1, -fwd.z * 0.1).phys(0.8f, 0f)
                        .size(s0, s0 * 0.35f).life(2 + r.nextInt(2), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 20f);
            }
            // bright core glow, flickers
            float gs = (0.9f + sc * 0.25f) * (0.85f + r.nextFloat() * 0.3f) * (0.5f + 0.5f * k);
            add(T_GLOW, 0).at(nozzle.x, nozzle.y, nozzle.z).size(gs, gs * 1.3f).life(2, 0)
                    .tint(1f, 0.82f, 0.45f, 0.95f).env(0f, 1.0f);
            add(T_ORANGE, 0).at(nozzle.x, nozzle.y, nozzle.z).size(gs * 1.2f, gs * 1.4f).life(3, 0)
                    .tint(1f, 0.42f, 0.1f, 0.3f * k).env(0f, 1.0f);
        }

        // --- near the pad: extra ground-hugging billows (the big white cloud in the reference)
        double h = nozzle.y - tr.pad.y;
        if (age < 26 && h < 8.0) {
            int n = Math.max(1, Math.round((2 + (int) (2 * (1.0 - h / 8.0))) * 0.5f));
            for (int i = 0; i < n; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double sp = 0.2 + r.nextDouble() * 0.35;
                float g = LAUNCH_SMOKE_MIN - 0.05f + r.nextFloat() * 0.1f;
                float s0 = (1.0f + sc * 0.2f) * 0.75f;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(tr.pad.x + r.nextGaussian() * 0.6, tr.pad.y + 0.5, tr.pad.z + r.nextGaussian() * 0.6)
                        .vel(Math.cos(a) * sp, 0.01 + r.nextDouble() * 0.04, Math.sin(a) * sp).phys(0.92f, 0.001f)
                        .size(s0, s0 * 3.0f).life((int) ((90 + r.nextInt(60)) * 0.68f), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 3f).tint(g, g, g, 0.68f)
                        .heat(0.3f * (1f - (float) (h / 8.0)), 0.2f);
                p.light = sampleLight(lv, p.x, p.y, p.z);
            }
        }
    }

    private static double last2(Vec3 a, Vec3 b) {
        return a.distanceTo(b);
    }

    // ------------------------------------------------------------------ tick

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel lv = mc.level;
        if (lv == null) {
            clear();
            return;
        }
        RandomSource r = lv.random;
        tickTracks(lv);
        BlastGlow.tick();
        Iterator<Column> ci = COLUMNS.iterator();
        while (ci.hasNext()) {
            Column c = ci.next();
            if (++c.age > c.end) {
                ci.remove();
                continue;
            }
            float fall = 1f - (float) c.age / c.end;
            int n = Math.random() < (0.35 + 0.65 * fall) * (c.power > 3.5f ? 1.0 : 0.7) ? 1 : 0;
            if (c.power > 5f && c.age % 2 == 0) {
                n++;
            }
            for (int i = 0; i < n; i++) {
                double a = r.nextDouble() * Math.PI * 2;
                double rad = r.nextDouble() * (0.5 + c.power * 0.25);
                float s0 = (0.9f + c.power * 0.16f) * (0.7f + r.nextFloat() * 0.6f);
                float g = COLUMN_SMOKE_MIN + r.nextFloat() * (COLUMN_SMOKE_MAX - COLUMN_SMOKE_MIN);
                float hot = c.incendiary ? 0.45f : 0.22f;
                Pt p = add(T_SMOKE, r.nextInt(4)).at(c.at.x + Math.cos(a) * rad, c.at.y + 0.7, c.at.z + Math.sin(a) * rad)
                        .vel(r.nextGaussian() * 0.012, 0.06 + r.nextDouble() * 0.05, r.nextGaussian() * 0.012)
                        .phys(0.985f, 0.0004f).size(s0, s0 * (2.6f + r.nextFloat() * 0.8f)).life(110 + r.nextInt(70), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 2f).tint(g, g, g * 0.97f, 0.62f)
                        .heat(hot * fall + 0.05f, 0.2f);
                p.light = sampleLight(lv, p.x, p.y, p.z);
            }
            if (c.age < 90 && r.nextInt(3) == 0) { // licking flames at the base
                float s0 = 0.9f + c.power * 0.14f;
                add(T_FIRE, r.nextInt(4)).at(c.at.x + r.nextGaussian() * c.power * 0.2, c.at.y + 0.4, c.at.z + r.nextGaussian() * c.power * 0.2)
                        .vel(0, 0.04 + r.nextDouble() * 0.04, 0).phys(0.95f, 0.002f).size(s0, s0 * 0.4f).life(12 + r.nextInt(10), 0)
                        .spin(r.nextFloat() * 360f, (r.nextFloat() - 0.5f) * 8f).tint(1f, 1f, 1f, 0.75f);
            }
        }
        Iterator<Pt> it = PARTS.iterator();
        while (it.hasNext()) {
            Pt p = it.next();
            if (p.delay > 0) {
                p.delay--;
                continue;
            }
            p.px = p.x;
            p.py = p.y;
            p.pz = p.z;
            p.prot = p.rot;
            if (++p.age >= p.life) {
                it.remove();
                continue;
            }
            p.rot += p.spin;
            if (p.move > 0 && p.age <= p.move) {
                float kk = (float) p.age / p.move;
                float e = 1f - (1f - kk) * (1f - kk) * (1f - kk);
                p.x = p.sx + (p.tx - p.sx) * e;
                p.y = p.sy + (p.ty - p.sy) * e;
                p.z = p.sz + (p.tz - p.sz) * e;
            } else {
                p.vx *= p.drag;
                p.vy = p.vy * p.drag + p.buoy;
                p.vz *= p.drag;
                p.x += p.vx;
                p.y += p.vy;
                p.z += p.vz;
            }
            if (p.type == T_SMOKE && (p.age & 7) == 0) {
                p.light = sampleLight(lv, p.x, p.y, p.z);
            }
        }
    }

    public static void clear() {
        BlastGlow.clear();
        PARTS.clear();
        COLUMNS.clear();
        TRACKS.clear();
    }

    // ------------------------------------------------------------------ render

    public static void render(RenderLevelStageEvent ev) {
        if (ev.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            BlastGlow.capture(ev.getCamera(), ev.getProjectionMatrix(), ev.getModelViewMatrix());
        }
        if (ev.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PARTS.isEmpty()) {
            return;
        }
        if (BlastGlow.shadersOn()) {
            // Shader packs (Iris / Oculus) fade, tone-map or hide custom world sprites: the smoke came out see-through.
            // With a pack on, smoke / fire / sparks are drawn by renderHud() in the HUD pass instead (after the pack's composite).
            return;
        }
        // Vanilla fog ends at the render distance and would melt far explosions into the sky: switch it off for our sprites
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        RenderSystem.setShaderFogStart(Float.MAX_VALUE);
        RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
        try {
            renderParticles(ev);
        } finally {
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderFogEnd(fogEnd);
        }
    }

    /** Far away the sprites are enlarged (up to x2 at 1000 blocks) so a distant column stays readable. */
    private static float farK(Pt p) {
        float d = (float) Math.sqrt(p.camDist);
        return 1f + Mth.clamp((d - 250f) / 750f, 0f, 1f);
    }

    private static void renderParticles(RenderLevelStageEvent ev) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float pt = ev.getPartialTick().getGameTimeDeltaPartialTick(false);
        Camera cam = ev.getCamera();
        Vec3 cp = cam.getPosition();
        PoseStack ps = ev.getPoseStack();
        org.joml.Vector3f look = cam.getLookVector();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        double maxSq = MAX_DRAW_DIST * MAX_DRAW_DIST;

        List<Pt> smoke = SMOKE_DRAW;
        smoke.clear();
        List<Pt> addv = ADD_DRAW;
        addv.clear();
        for (Pt p : PARTS) {
            if (p.delay > 0) {
                continue;
            }
            double dx = p.x - cp.x, dy = p.y - cp.y, dz = p.z - cp.z;
            p.camDist = dx * dx + dy * dy + dz * dz;
            if (p.camDist > maxSq || dx * look.x() + dy * look.y() + dz * look.z() < -(3.0 * Math.max(p.size0, p.size1) * farK(p) + 4.0)) {
                continue;
            }
            (p.type == T_SMOKE ? smoke : addv).add(p);
        }

        // pass 1: alpha blended smoke, far to near
        if (!smoke.isEmpty()) {
            smoke.sort((a, b) -> Double.compare(b.camDist, a.camDist));
            RenderType rt = RenderType.entityTranslucent(SMOKE);
            VertexConsumer vc = buf.getBuffer(rt);
            for (Pt p : smoke) {
                float t = (p.age + pt) / p.life;
                float a = p.blast
                        ? p.alpha * smooth(t / 0.14f) * (1f - smooth((t - 0.4f) / 0.6f))
                        : p.alpha * smooth(t / Math.max(p.fin, 0.12f)) * (float) Math.pow(Math.max(0f, 1f - t), 1.35);
                if (a < 0.01f) {
                    continue;
                }
                float size = Mth.lerp(1f - (1f - t) * (1f - t), p.size0, p.size1) * farK(p);
                float roll = Mth.lerp(pt, p.prot, p.rot);
                double x = Mth.lerp(pt, p.px, p.x), y = Mth.lerp(pt, p.py, p.y), z = Mth.lerp(pt, p.pz, p.z);
                float u0 = (p.variant & 1) * 0.5f, v0 = (p.variant >> 1) * 0.5f;
                float cr = p.r, cg = p.g, cb = p.b;
                int lt = p.light;
                if (p.blast) {
                    // hot puffs: warm fire colour + full brightness, cooling down to the normal brown-grey
                    float h = p.heat * Mth.clamp(1f - t / Math.max(p.heatEnd, 0.01f), 0f, 1f);
                    if (h > 0.02f) {
                        cr = Mth.lerp(h * 0.55f, cr, 1.0f);
                        cg = Mth.lerp(h * 0.75f, cg, 0.66f);
                        cb = Mth.lerp(h * 0.9f, cb, 0.30f);
                        lt = 0xF000F0;
                    }
                }
                quad(ps, vc, cam, cp, x, y, z, size, roll, false, false, u0, v0, u0 + 0.5f, v0 + 0.5f, cr, cg, cb, a, lt);
            }
            buf.endBatch(rt);

            // pass 2: the same puffs again, lit orange from inside. Launch smoke keeps the old blended tint,
            // explosion smoke glows additively (blending orange over it made the ball look like a red disc).
            for (int pass = 0; pass < 1; pass++) {
                boolean additive = pass == 1;
                RenderType hrt = RenderType.entityTranslucent(SMOKE);
                VertexConsumer hv = null;
                for (Pt p : smoke) {
                    if (p.blast != additive) {
                        continue;
                    }
                    float t = (p.age + pt) / p.life;
                    float h = p.heat * Mth.clamp(1f - t / Math.max(p.heatEnd, 0.01f), 0f, 1f);
                    if (h < 0.04f) {
                        continue;
                    }
                    float a = h * 0.75f * smooth(t / 0.08f) * p.alpha;
                    float size = Mth.lerp(1f - (1f - t) * (1f - t), p.size0, p.size1) * 0.92f * farK(p);
                    float roll = Mth.lerp(pt, p.prot, p.rot);
                    double x = Mth.lerp(pt, p.px, p.x), y = Mth.lerp(pt, p.py, p.y), z = Mth.lerp(pt, p.pz, p.z);
                    float u0 = (p.variant & 1) * 0.5f, v0 = (p.variant >> 1) * 0.5f;
                    if (hv == null) {
                        hv = buf.getBuffer(hrt);
                    }
                    if (additive) {
                        quad(ps, hv, cam, cp, x, y, z, size, roll, false, false, u0, v0, u0 + 0.5f, v0 + 0.5f, a, (0.5f + 0.2f * h) * a, 0.14f * a, 1f, 0xF000F0);
                    } else {
                        quad(ps, hv, cam, cp, x, y, z, size, roll, false, false, u0, v0, u0 + 0.5f, v0 + 0.5f, 1.0f, 0.36f + 0.16f * h, 0.08f, a, 0xF000F0);
                    }
                }
                if (hv != null) {
                    buf.endBatch(hrt);
                }
            }
        }

        // pass 3: additive fire, glows, ground glow, ring (grouped by texture)
        if (!addv.isEmpty()) {
            for (Pt p : addv) {
                p.key = layerKey(p);
            }
            addv.sort((a, b) -> Double.compare(a.key, b.key));
            // the big ball layers are drawn by BlastGlow (screen space, anchored to the impact point) for both modes
            boolean packOn = true; // the ball is always drawn by BlastGlow, with and without shader packs
            for (Pt p : addv) {
                if (packOn && (p.type == T_SPHERE || p.type == T_CORE || (p.type == T_BLOOM && Math.max(p.size0, p.size1) > 1.5f))) {
                    continue;
                }
                float t = (p.age + pt) / p.life;
                float size = Mth.lerp(p.type == T_RING ? 1f - (1f - t) * (1f - t) : (float) Math.sqrt(Math.max(0f, t)), p.size0, p.size1) * farK(p);
                float roll = Mth.lerp(pt, p.prot, p.rot);
                double x = Mth.lerp(pt, p.px, p.x), y = Mth.lerp(pt, p.py, p.y), z = Mth.lerp(pt, p.pz, p.z);
                float r, g, b, a;
                ResourceLocation tex;
                boolean flat = false;
                switch (p.type) {
                    case T_FIRE -> {
                        float[] c = fireRamp(t);
                        r = c[0];
                        g = c[1];
                        b = c[2];
                        a = p.alpha * smooth(t / 0.05f) * (float) Math.pow(Math.max(0f, 1f - t), 0.8);
                        tex = FIRE[p.variant & 3];
                    }
                    case T_GLOW -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = GLOW;
                    }
                    case T_BLOOM, T_CORE -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = p.type == T_CORE ? FLASH_ADD : GLOW_ADD;
                    }
                    case T_EMBER -> {
                        float[] c = fireRamp(t);
                        r = c[0];
                        g = c[1];
                        b = c[2];
                        a = p.alpha * smooth(t / 0.05f) * (float) Math.pow(Math.max(0f, 1f - t), 0.8);
                        tex = FIRE_ADD[p.variant & 3];
                    }
                    case T_SPHERE -> {
                        // swell in ~3 ticks, grow slowly, then shrink a little and fade; cool white/yellow -> orange
                        float grow = 1f - (float) Math.pow(1f - Math.min(1f, t / 0.06f), 3);
                        size = p.size0 * (0.3f + 0.7f * grow) * (1f + 0.1f * t) * (1f - 0.3f * smooth((t - 0.55f) / 0.45f)) * farK(p);
                        float k = smooth((t - 0.3f) / 0.6f);
                        r = p.r;
                        g = Mth.lerp(k, p.g, p.g * 0.68f);
                        b = Mth.lerp(k, p.b, p.b * 0.4f);
                        float flicker = 0.94f + 0.06f * Mth.sin((p.age + pt) * 1.9f + p.variant * 2f);
                        a = p.alpha * flicker * smooth(t / 0.03f) * (1f - smooth((t - 0.6f) / 0.4f));
                        tex = p.variant == 0 ? SPHERE : GLOW_ADD;
                    }
                    case T_ORANGE -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = ORANGE;
                    }
                    case T_GROUND -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = ORANGE;
                        flat = true;
                    }
                    case T_RING -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = RING;
                        flat = true;
                    }
                    default -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = FLASH;
                    }
                }
                if (p.type == T_GLOW || p.type == T_ORANGE || p.type == T_FLASH || p.type == T_GROUND) {
                    // push the additive colour from yellow towards orange (several layers add up and clip to yellow)
                    g *= 0.88f;
                    b *= 0.68f;
                }
                if (p.type == T_GLOW || p.type == T_ORANGE || p.type == T_FLASH || p.type == T_BLOOM || p.type == T_CORE || p.type == T_SPHERE) {
                    // when the camera is inside / right next to a glow sprite, do not wash the whole screen out
                    float dd = (float) Math.sqrt(p.camDist);
                    a *= 0.15f + 0.85f * smooth((dd - size * 0.2f) / Math.max(size * 0.7f, 0.5f));
                }
                if (a < 0.01f) {
                    continue;
                }
                float vEnd = (p.type == T_ORANGE || p.type == T_GROUND) ? ORANGE_V1 : 1f;
                if (p.type >= T_BLOOM) {
                    // alpha-blended + emissive (works with and without shader packs); fade is in the alpha
                    a = Math.min(a, 1f);
                    VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(tex));
                    quad(ps, vc, cam, cp, x, y, z, size, roll, false, true, 0f, 0f, 1f, 1f, r, g, b, a, 0xF000F0);
                    continue;
                }
                VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(tex));
                quad(ps, vc, cam, cp, x, y, z, size, roll, flat, false, 0f, 0f, 1f, vEnd, r, g, b, Math.min(a, 1f), 0xF000F0);
            }
        }
        buf.endBatch();
    }

    /** Draw order of the glow pass: big halos first, then fire, then the white core, then small sparks on top. */
    private static double layerKey(Pt p) {
        float sz = Math.max(p.size0, p.size1);
        int layer = p.type == T_CORE ? 2 : (p.type == T_EMBER || p.type == T_FIRE) ? 1 : sz > 1.5f ? 0 : 3;
        if (layer == 1) {
            return 10000.0 - Math.sqrt(p.camDist); // fire sprites: far to near
        }
        return layer * 100000.0 - sz;
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    private static final float[] RAMP = new float[3];

    private static float[] fireRamp(float t) {
        if (t < 0.2f) {
            float k = t / 0.2f;
            RAMP[0] = 1f; RAMP[1] = Mth.lerp(k, 0.90f, 0.60f); RAMP[2] = Mth.lerp(k, 0.40f, 0.10f);
        } else if (t < 0.6f) {
            float k = (t - 0.2f) / 0.4f;
            RAMP[0] = 1f; RAMP[1] = Mth.lerp(k, 0.60f, 0.35f); RAMP[2] = Mth.lerp(k, 0.10f, 0.02f);
        } else {
            float k = (t - 0.6f) / 0.4f;
            RAMP[0] = 1f; RAMP[1] = Mth.lerp(k, 0.35f, 0.20f); RAMP[2] = Mth.lerp(k, 0.02f, 0.00f);
        }
        return RAMP;
    }

    /** The camera's turn in the axes these sprites were drawn for (1.21 turned the camera half round). */
    private static Quaternionf sprite(Camera cam) {
        return new Quaternionf(cam.rotation()).rotateY((float) Math.PI);
    }

    private static void quad(PoseStack ps, VertexConsumer vc, Camera cam, Vec3 cp, double x, double y, double z, float size, float roll,
                             boolean flat, boolean up, float u0, float v0, float u1, float v1, float r, float g, float b, float a, int light) {
        ps.pushPose();
        ps.translate(x - cp.x, y - cp.y, z - cp.z);
        if (flat) {
            ps.mulPose(Axis.XP.rotationDegrees(-90f));
        } else {
            ps.mulPose(sprite(cam));
        }
        ps.mulPose(Axis.ZP.rotationDegrees(roll));
        ps.scale(size, size, size);
        PoseStack.Pose pose = ps.last();
        // Emissive sprites still get the vanilla directional light by their normal; a camera-facing normal makes them
        // dull and brown. "up" points the normal at the sky (where both level lights are), so glows stay at full brightness.
        Vector3f n = new Vector3f(0f, 0f, 1f);
        if (up && !flat) {
            n.set(0f, 1f, 0f);
            sprite(cam).mul(Axis.ZP.rotationDegrees(roll)).conjugate().transform(n);
        }
        float nx = n.x, ny = n.y, nz = n.z;
        vtx(vc, pose, 1f, -1f, u1, v1, r, g, b, a, light, nx, ny, nz);
        vtx(vc, pose, 1f, 1f, u1, v0, r, g, b, a, light, nx, ny, nz);
        vtx(vc, pose, -1f, 1f, u0, v0, r, g, b, a, light, nx, ny, nz);
        vtx(vc, pose, -1f, -1f, u0, v1, r, g, b, a, light, nx, ny, nz);
        ps.popPose();
    }

    private static void vtx(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float u, float v, float r, float g, float b, float a, int light,
                            float nx, float ny, float nz) {
        vc.addVertex(pose.pose(), x, y, 0.0f).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, nx, ny, nz);
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath("airwar", "textures/effect/" + name + ".png");
    }

    // ------------------------------------------------------------------------------------------------------------
    // Shader packs: the smoke, fire and sparks are drawn in the HUD pass (after the pack's composite), projected with the real
    // camera, so the pack cannot make them transparent. Terrain hides them through a ray cast per 6-block cell (refreshed every 5 ticks).
    // ------------------------------------------------------------------------------------------------------------
    private static final HashMap<Long, Boolean> HUD_VIS = new HashMap<>();
    private static long hudVisStamp = Long.MIN_VALUE;

    private static boolean hudVisible(Minecraft mc, Vec3 cp, Pt p) {
        long stamp = mc.level.getGameTime() / 5L;
        if (stamp != hudVisStamp) {
            HUD_VIS.clear();
            hudVisStamp = stamp;
        }
        long key = ((long) Math.floor(p.x / 6.0) * 73856093L) ^ ((long) Math.floor(p.y / 6.0) * 19349663L) ^ ((long) Math.floor(p.z / 6.0) * 83492791L);
        Boolean v = HUD_VIS.get(key);
        if (v == null) {
            Vec3 to = new Vec3(p.x, p.y + 1.5, p.z);
            v = cp.distanceToSqr(to) < 16.0 || mc.level.clip(new net.minecraft.world.level.ClipContext(cp, to, net.minecraft.world.level.ClipContext.Block.VISUAL,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player)).getType() != net.minecraft.world.phys.HitResult.Type.BLOCK;
            HUD_VIS.put(key, v);
        }
        return v;
    }

    private static com.mojang.blaze3d.vertex.BufferBuilder hudBegin(ResourceLocation tex) {
        RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, tex);
        com.mojang.blaze3d.vertex.BufferBuilder bb = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
        return bb;
    }

    private static void hudEnd(com.mojang.blaze3d.vertex.BufferBuilder bb) {
        if (bb == null) {
            return;
        }
        com.mojang.blaze3d.vertex.MeshData mesh = bb.build();
        if (mesh != null) com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
    }

    private static void hudQuad(com.mojang.blaze3d.vertex.BufferBuilder bb, float sx, float sy, float rad, float roll, float u0, float v0, float u1, float v1,
                                float r, float g, float b, float a) {
        float rr = (float) Math.toRadians(roll);
        float cs = Mth.cos(rr) * rad, sn = Mth.sin(rr) * rad;
        // corners: bottom-left, bottom-right, top-right, top-left (the order the GUI itself uses)
        bb.addVertex(sx + (-cs - sn), sy + (-sn + cs), 0f).setUv(u0, v1).setColor(r, g, b, a);
        bb.addVertex(sx + (cs - sn), sy + (sn + cs), 0f).setUv(u1, v1).setColor(r, g, b, a);
        bb.addVertex(sx + (cs + sn), sy + (sn - cs), 0f).setUv(u1, v0).setColor(r, g, b, a);
        bb.addVertex(sx + (-cs + sn), sy + (-sn - cs), 0f).setUv(u0, v0).setColor(r, g, b, a);
    }

    public static void renderHud(net.minecraft.client.gui.GuiGraphics gfx, float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (PARTS.isEmpty() || mc.level == null || mc.player == null) {
            return;
        }
        Vec3 cp = mc.gameRenderer.getMainCamera().getPosition();
        float w = gfx.guiWidth(), h = gfx.guiHeight();
        double maxSq = MAX_DRAW_DIST * MAX_DRAW_DIST;
        List<Pt> smoke = SMOKE_DRAW;
        smoke.clear();
        List<Pt> addv = ADD_DRAW;
        addv.clear();
        for (Pt p : PARTS) {
            if (p.delay > 0) {
                continue;
            }
            double dx = p.x - cp.x, dy = p.y - cp.y, dz = p.z - cp.z;
            p.camDist = dx * dx + dy * dy + dz * dz;
            if (p.camDist > maxSq) {
                continue;
            }
            if (p.type == T_SMOKE) {
                smoke.add(p);
            } else if (p.type != T_SPHERE && p.type != T_CORE && p.type != T_GROUND && p.type != T_RING
                    && !(p.type == T_BLOOM && Math.max(p.size0, p.size1) > 1.5f)) {
                addv.add(p); // the ball itself (sphere / core / big bloom) is BlastGlow; flat ground discs / rings cannot be billboards
            }
        }
        if (smoke.isEmpty() && addv.isEmpty()) {
            return;
        }
        gfx.flush();
        RenderSystem.enableBlend();
        RenderSystem.disableDepthTest();
        float[] o = new float[4];

        if (!smoke.isEmpty()) {
            smoke.sort((a, b) -> Double.compare(b.camDist, a.camDist));
            RenderSystem.defaultBlendFunc();
            com.mojang.blaze3d.vertex.BufferBuilder bb = hudBegin(SMOKE);
            for (Pt p : smoke) {
                float t = (p.age + pt) / p.life;
                float a = p.blast
                        ? p.alpha * smooth(t / 0.14f) * (1f - smooth((t - 0.4f) / 0.6f))
                        : p.alpha * smooth(t / Math.max(p.fin, 0.12f)) * (float) Math.pow(Math.max(0f, 1f - t), 1.35);
                if (a < 0.01f) {
                    continue;
                }
                float size = Mth.lerp(1f - (1f - t) * (1f - t), p.size0, p.size1) * farK(p);
                double x = Mth.lerp((double) pt, p.px, p.x), y = Mth.lerp((double) pt, p.py, p.y), z = Mth.lerp((double) pt, p.pz, p.z);
                if (!BlastGlow.project(x, y, z, cp, w, h, o)) {
                    continue;
                }
                float rad = size * o[3];
                if (rad < 0.6f || o[0] < -rad || o[0] > w + rad || o[1] < -rad || o[1] > h + rad || !hudVisible(mc, cp, p)) {
                    continue;
                }
                a *= smooth((o[2] - size * 0.4f) / Math.max(size * 0.9f, 0.5f)); // camera inside the puff: fade it out
                float roll = Mth.lerp(pt, p.prot, p.rot);
                float u0 = (p.variant & 1) * 0.5f, v0 = (p.variant >> 1) * 0.5f;
                float cr = p.r, cg = p.g, cb = p.b;
                float lum = p.light == 0xF000F0 ? 1f : 0.7f; // no world lighting in the HUD pass: a fixed stand-in
                if (p.blast) {
                    float hh = p.heat * Mth.clamp(1f - t / Math.max(p.heatEnd, 0.01f), 0f, 1f);
                    if (hh > 0.02f) {
                        cr = Mth.lerp(hh * 0.55f, cr, 1.0f);
                        cg = Mth.lerp(hh * 0.75f, cg, 0.66f);
                        cb = Mth.lerp(hh * 0.9f, cb, 0.30f);
                        lum = 1f;
                    }
                }
                hudQuad(bb, o[0], o[1], rad, roll, u0, v0, u0 + 0.5f, v0 + 0.5f, cr * lum, cg * lum, cb * lum, Math.min(a, 1f));
            }
            hudEnd(bb);
            // launch smoke lit orange from inside (same as the world pass)
            bb = hudBegin(SMOKE);
            for (Pt p : smoke) {
                if (p.blast) {
                    continue;
                }
                float t = (p.age + pt) / p.life;
                float hh = p.heat * Mth.clamp(1f - t / Math.max(p.heatEnd, 0.01f), 0f, 1f);
                if (hh < 0.04f) {
                    continue;
                }
                float a = hh * 0.75f * smooth(t / 0.08f) * p.alpha;
                float size = Mth.lerp(1f - (1f - t) * (1f - t), p.size0, p.size1) * 0.92f * farK(p);
                double x = Mth.lerp((double) pt, p.px, p.x), y = Mth.lerp((double) pt, p.py, p.y), z = Mth.lerp((double) pt, p.pz, p.z);
                if (!BlastGlow.project(x, y, z, cp, w, h, o)) {
                    continue;
                }
                float rad = size * o[3];
                if (rad < 0.6f || o[0] < -rad || o[0] > w + rad || o[1] < -rad || o[1] > h + rad || !hudVisible(mc, cp, p)) {
                    continue;
                }
                a *= smooth((o[2] - size * 0.4f) / Math.max(size * 0.9f, 0.5f));
                float u0 = (p.variant & 1) * 0.5f, v0 = (p.variant >> 1) * 0.5f;
                hudQuad(bb, o[0], o[1], rad, Mth.lerp(pt, p.prot, p.rot), u0, v0, u0 + 0.5f, v0 + 0.5f, 1.0f, 0.36f + 0.16f * hh, 0.08f, Math.min(a, 1f));
            }
            hudEnd(bb);
        }

        if (!addv.isEmpty()) {
            for (Pt p : addv) {
                p.key = layerKey(p);
            }
            addv.sort((a, b) -> Double.compare(a.key, b.key));
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
            ResourceLocation cur = null;
            com.mojang.blaze3d.vertex.BufferBuilder bb = null;
            for (Pt p : addv) {
                float t = (p.age + pt) / p.life;
                float size = Mth.lerp((float) Math.sqrt(Math.max(0f, t)), p.size0, p.size1) * farK(p);
                float roll = Mth.lerp(pt, p.prot, p.rot);
                double x = Mth.lerp((double) pt, p.px, p.x), y = Mth.lerp((double) pt, p.py, p.y), z = Mth.lerp((double) pt, p.pz, p.z);
                float r, g, b, a;
                ResourceLocation tex;
                switch (p.type) {
                    case T_FIRE -> {
                        float[] c = fireRamp(t);
                        r = c[0]; g = c[1]; b = c[2];
                        a = p.alpha * smooth(t / 0.05f) * (float) Math.pow(Math.max(0f, 1f - t), 0.8);
                        tex = FIRE[p.variant & 3];
                    }
                    case T_GLOW -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = GLOW;
                    }
                    case T_BLOOM -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = GLOW_ADD;
                    }
                    case T_EMBER -> {
                        float[] c = fireRamp(t);
                        r = c[0]; g = c[1]; b = c[2];
                        a = p.alpha * smooth(t / 0.05f) * (float) Math.pow(Math.max(0f, 1f - t), 0.8);
                        tex = FIRE_ADD[p.variant & 3];
                    }
                    case T_ORANGE -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = ORANGE;
                    }
                    default -> {
                        r = p.r; g = p.g; b = p.b;
                        a = p.alpha * smooth(t / Math.max(p.fin, 0.001f)) * (float) Math.pow(Math.max(0f, 1f - t), p.fade);
                        tex = FLASH;
                    }
                }
                if (p.type == T_GLOW || p.type == T_ORANGE || p.type == T_FLASH) {
                    g *= 0.88f;
                    b *= 0.68f;
                }
                if (a < 0.01f || !BlastGlow.project(x, y, z, cp, w, h, o)) {
                    continue;
                }
                float rad = size * o[3];
                if (rad < 0.5f || o[0] < -rad || o[0] > w + rad || o[1] < -rad || o[1] > h + rad || !hudVisible(mc, cp, p)) {
                    continue;
                }
                a *= smooth((o[2] - size * 0.4f) / Math.max(size * 0.9f, 0.5f));
                if (tex != cur) {
                    hudEnd(bb);
                    bb = hudBegin(tex);
                    cur = tex;
                }
                hudQuad(bb, o[0], o[1], rad, roll, 0f, 0f, 1f, 1f, r, g, b, Math.min(a, 1f));
            }
            hudEnd(bb);
        }
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.enableDepthTest();
    }
}
