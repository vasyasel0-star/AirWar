package com.stxmods.airwar.client;

import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.DroneType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Flight model. Body axes: forward +Z, up +Y, right -X. Units: metres and seconds.
 * Fixed in 0.5.1:
 * - Eliminated numerical drag oscillation that caused screen lag/stutter on S / Shift
 * - S lowers throttle cleanly so the drone descends smoothly under gravity
 * - Shift directly descends vertically without stalling or fighting throttle
 * - Balanced, grippy damping so Acro carves cleanly without feeling slippery
 */
public final class Flight {
    private static final float G = 9.81f, DT = 0.05f;
    private static final int SUB = 5;

    public record Input(float forward, float side, float lift, float yaw, float mouseX, float mouseY) {}

    public final Quaternionf q = new Quaternionf();
    private final Vector3f vel = new Vector3f();
    public float throttle, speed;
    public boolean acro, assist, launched, crashed;
    public float jamDrag = 1f;
    private int age;
    private boolean flare;

    public Flight(DroneEntity d) {
        q.rotationYXZ((float) Math.toRadians(-d.getYRot()), (float) Math.toRadians(d.getXRot()), 0);
        Vec3 m = d.getDeltaMovement().scale(20);
        vel.set((float) m.x, (float) m.y, (float) m.z);
        assist = Settings.acroAssist;
        if (!d.droneType().quad && m.horizontalDistance() > 6) {
            launched = true;
            speed = (float) m.length();
        }
    }

    public Vector3f velocity() { return vel; }

    public void tick(DroneEntity d, Input in) {
        DroneType t = d.droneType();
        if (!t.quad) plane(d, t, in);
        else if (acro) acro(d, t, in);
        else arcade(d, t, in);
        // holding Shift near the ground gives a soft touchdown
        if (t.quad && in.lift < 0) {
            double h = height(d, 6);
            if (h < 4) vel.y = Math.max(vel.y, -(float) Math.max(1.2, h * 1.5));
        }
        move(d);
        Vector3f e = q.getEulerAnglesYXZ(new Vector3f());
        d.setYRot((float) -Math.toDegrees(e.y));
        d.setXRot((float) Math.toDegrees(e.x));
        d.roll = (float) Math.toDegrees(e.z);
    }

    /** Arcade quad: horizontal speed by type, climb and descent at half of it. */
    private void arcade(DroneEntity d, DroneType t, Input in) {
        float yaw = d.getYRot() + in.mouseX * 0.15f + in.yaw * 4f;
        float camPitch = Mth.clamp(d.getXRot() + in.mouseY * 0.15f, -89, 89);
        float r = yaw * Mth.DEG_TO_RAD;
        Vector3f want = new Vector3f(
                (-Mth.sin(r) * in.forward - Mth.cos(r) * in.side) * t.maxSpeed,
                in.lift * Math.min(12f, t.maxSpeed * 0.5f),
                (Mth.cos(r) * in.forward - Mth.sin(r) * in.side) * t.maxSpeed).mul(jamDrag);
        vel.lerp(want, 0.24f);
        q.rotationYXZ(-r, camPitch * Mth.DEG_TO_RAD, 0);
        throttle = in.lift > 0 ? 0.85f : in.lift < 0 ? 0.15f : 0.48f;
    }

    /*
     * Acro model by stx-mods. Velocity is kept in blocks per tick inside it.
     */
    private static final double TICK_G = 0.024525;
    private float thrustLag, yawFrac, wRamp;
    private double climb, mouseSpeedX, mouseSpeedY;
    private boolean forwardHeld;
    private int yawDir;

    /** thrust/weight, pitch-roll rate (deg/tick), yaw rate (deg/tick), cruise speed (blocks/tick) */
    private static float[] spec(DroneType t) {
        float cruise = t.maxSpeed * 1.2f / 20f;
        return switch (t) {
            case FPV_SCOUT -> new float[]{5.0f, 24f, 22f, cruise};
            case FPV_7 -> new float[]{3.2f, 24f, 22f, cruise};
            case VAMPIRE -> new float[]{1.8f, 18f, 16f, cruise};
            default -> new float[]{2.4f, 22f, 20f, cruise};
        };
    }

    /** Mouse and A/D yaw, every rendered frame. dx, dy in degrees, dt in seconds. */
    public void look(DroneType t, float dx, float dy, float dt) {
        if (dt <= 0 || crashed) return;
        float[] s = spec(t);
        double max = s[1] * 20 * 1.5;
        double boost = forwardHeld ? 1.135 : 1.0;
        double k = 1 - Math.exp(-Math.max(dt, 0.004) / 0.05);
        double sens = Settings.sensitivity;
        mouseSpeedX += (Math.abs(dx * sens) / Math.max(dt, 0.004) - mouseSpeedX) * k;
        mouseSpeedY += (Math.abs(dy * sens) / Math.max(dt, 0.004) - mouseSpeedY) * k;
        double roll = expo(dx * sens, mouseSpeedX, max);
        double pitch = expo(-dy * sens, mouseSpeedY, max);
        double limit = max * boost * dt;
        roll = Math.max(-limit, Math.min(limit, roll));
        pitch = Math.max(-limit, Math.min(limit, pitch));

        double yawTarget = yawDir;
        if (forwardHeld) yawTarget += Math.max(-1, Math.min(1, roll / limit));
        yawTarget = Math.max(-1, Math.min(1, yawTarget)) * 0.4 * boost;
        yawFrac += (float) ((yawTarget - yawFrac) * (1 - Math.exp(-dt / 0.14)));
        double yaw = yawFrac * s[2] * 20 * dt;

        q.rotateY((float) Math.toRadians(-yaw))
                .rotateX((float) Math.toRadians(pitch))
                .rotateZ((float) Math.toRadians(roll))
                .normalize();

        if (assist && Math.abs(dx) + Math.abs(dy) < 0.05f) {
            Vector3f e = q.getEulerAnglesYXZ(new Vector3f());
            float level = (float) Math.min(1, dt * 4);
            q.rotationYXZ(e.y, e.x * (1 - level), e.z * (1 - level));
        }
    }

    private static double expo(double d, double speed, double max) {
        double n = Math.min(2.0, speed / max);
        return d * (0.55 + 0.45 * n * n);
    }

    /** Space/Shift = climb/descend, W = push forward, S = brake, no key = hold altitude. */
    private void acro(DroneEntity d, DroneType t, Input in) {
        float[] s = spec(t);
        float twr = s[0];
        boolean up = in.lift > 0, down = in.lift < 0;
        forwardHeld = in.forward > 0;
        yawDir = (int) Math.signum(in.yaw);

        double vx = vel.x * DT, vy = vel.y * DT, vz = vel.z * DT;
        double ground = up ? spaceScale(d) : 0;
        thrustLag += (throttle - thrustLag) * (up ? 0.6f : 0.3f);
        double thrust = thrustLag * twr * TICK_G;
        if (up && t != DroneType.VAMPIRE) thrust *= 1.5 + 1.4 * ground;
        thrust *= jamDrag;

        Vector3f axis = q.transform(new Vector3f(0, 1, 0));
        double vmax = s[3] * 1.3;
        double drag = twr * TICK_G / (vmax * vmax) * Math.sqrt(vx * vx + vy * vy + vz * vz);
        double lift = up ? thrust * 0.5 * (1 - Math.max(0, Math.min(1, axis.y))) * ground : 0;
        double nx = vx + axis.x * thrust - vx * drag;
        double ny = vy + axis.y * thrust + lift - TICK_G - vy * drag;
        double nz = vz + axis.z * thrust - vz * drag;

        if (forwardHeld) {
            Vector3f push = q.transform(new Vector3f(0, 0.342f, 0.9397f));
            wRamp = Math.min(1f, wRamp + 0.05f);
            double p = twr * TICK_G * 0.4 * wRamp;
            nx += push.x * p;
            ny += push.y * p;
            nz += push.z * p;
            Vector3f nose = q.transform(new Vector3f(0, 0, 1));
            double speedNow = Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (speedNow > 0.02) {
                double tx = nose.x, ty = nose.y, tz = nose.z;
                double angle = Math.asin(Math.max(-1, Math.min(1, ty)));
                double flat = Math.sqrt(tx * tx + tz * tz);
                if (angle < 0 && flat > 0.001) {
                    double a2 = Math.min(0, angle + Math.toRadians(up ? 35 : 10));
                    tx = tx / flat * Math.cos(a2);
                    tz = tz / flat * Math.cos(a2);
                    ty = Math.sin(a2);
                }
                double k = 0.0667 * 0.5;
                double mx = nx / speedNow * (1 - k) + tx * k;
                double my = ny / speedNow * (1 - k) + ty * k;
                double mz = nz / speedNow * (1 - k) + tz * k;
                double len = Math.sqrt(mx * mx + my * my + mz * mz);
                nx = mx / len * speedNow;
                ny = my / len * speedNow;
                nz = mz / len * speedNow;
            }
        } else {
            wRamp = 0;
        }
        if (in.forward < 0) {
            nx *= 0.8;
            nz *= 0.8;
        }

        double want = up ? 1 : down ? -1 : 0;
        double target = want * (want > 0 ? 0.8 - 0.2 * ground : 0.22);
        climb += (target - climb) * (up ? 0.6 : 0.25);
        Vector3f nowUp = q.transform(new Vector3f(0, 1, 0));
        if (nowUp.y < 0.3f) {
            if (up && nowUp.y > 0) {
                throttle = 1f;
                thrustLag = Math.max(thrustLag, 0.6f);
            }
        } else {
            double boost = up ? 1.5 + 1.4 * ground : 1.0;
            double gain = (up ? 0.45 : 0.2) / TICK_G;
            float next = (float) Math.max(0, Math.min(1, (1.0 / nowUp.y + (climb - ny) * gain) / (twr * boost)));
            throttle = next;
            thrustLag = next;
        }

        if (d.onGround() && !up && !forwardHeld) {
            throttle = thrustLag = 0;
            nx *= 0.5;
            nz *= 0.5;
            if (ny < 0) ny = 0;
        }
        vel.set((float) (nx / DT), (float) (ny / DT), (float) (nz / DT));
    }

    /** 1 within 3 blocks of the ground, 0 above. */
    private static double spaceScale(DroneEntity d) {
        Vec3 from = d.position();
        var hit = d.level().clip(new ClipContext(from, from.add(0, -14, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, d));
        double height = hit.getType() == HitResult.Type.MISS ? 14 : from.y - hit.getLocation().y;
        return 1 - Math.max(0, Math.min(1, (height - 3) / 0.4));
    }

    /** Fixed wing: W/S adjust speed, A/D bank & turn, Space/Shift climb/descend cleanly. */
    private void plane(DroneEntity d, DroneType t, Input in) {
        if (!launched) {
            vel.zero();
            if (in.forward <= 0) return;
            launched = true;
            speed = t.minSpeed;
            d.setXRot(-18);
            d.setPos(d.getX(), d.getY() + 1.2, d.getZ());
        }
        // minimum throttle close to the ground: the plane flares and lands
        if (in.forward > 0) flare = false;
        else if (speed <= t.minSpeed * 0.86f && d.getXRot() > -5 && height(d, 10) < 8) flare = true;
        if (flare) {
            boolean down = d.onGround();
            speed = down ? Math.max(0, speed - 8f * DT) : Math.max(t.minSpeed * 0.4f, speed - 3f * DT);
            float yawNow = d.getYRot() + Mth.clamp(in.side + in.mouseX * 0.02f, -1, 1) * t.turnRate * 0.5f * DT;
            q.rotationYXZ(-yawNow * Mth.DEG_TO_RAD, (down ? 0 : -5) * Mth.DEG_TO_RAD, 0);
            vel.set(-Mth.sin(yawNow * Mth.DEG_TO_RAD) * speed, down ? -1f : -1.8f, Mth.cos(yawNow * Mth.DEG_TO_RAD) * speed);
            throttle = 0;
            if (down && speed <= 0.5f) {
                launched = flare = false;
                speed = 0;
                vel.zero();
            }
            return;
        }
        speed = Mth.clamp(speed + in.forward * 10f * DT, t.minSpeed * 0.85f, t.maxSpeed);
        float turn = Mth.clamp(in.side + in.mouseX * 0.02f, -1, 1);
        float climb = Mth.clamp(-in.lift + in.mouseY * 0.04f, -1, 1);
        float yaw = d.getYRot() + turn * t.turnRate * DT;
        float pitch = Mth.clamp(d.getXRot() + climb * t.turnRate * DT, -70, 75);
        float roll = Mth.lerp(0.16f, d.roll, turn * 38f);
        q.rotationYXZ(-yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD, roll * Mth.DEG_TO_RAD);
        q.transform(vel.set(0, 0, speed));
        throttle = Mth.clamp(speed / t.maxSpeed, 0f, 1f);
    }

    private static double height(DroneEntity d, double max) {
        Vec3 from = d.position();
        var hit = d.level().clip(new ClipContext(from, from.add(0, -max, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, d));
        return hit.getType() == HitResult.Type.MISS ? max : from.y - hit.getLocation().y;
    }

    /**
     * Impact limits in m/s. A strike drone goes off on almost any touch, reusable ones survive
     * light bumps. Coming down gently (a landing) is allowed for both.
     */
    private boolean crashes(DroneType t, Vec3 lost) {
        double side = Math.sqrt(lost.x * lost.x + lost.z * lost.z) / DT;
        double down = Math.max(0, -lost.y) / DT, up = Math.max(0, lost.y) / DT;
        double limit = t.oneWay() ? 2.5 : 5.0;
        double landing = t.quad ? (t.oneWay() ? 4.5 : 6.5) : flare || !t.oneWay() ? 6.0 : 1.5;
        return side > limit || up > limit || down > landing;
    }

    private void move(DroneEntity d) {
        if (launched || d.droneType().quad) age++;
        Vec3 want = new Vec3(vel.x * DT, vel.y * DT, vel.z * DT);
        Vec3 before = d.position();
        if (!d.level().hasChunk((int) Math.floor(before.x + want.x) >> 4, (int) Math.floor(before.z + want.z) >> 4)) return;
        d.move(MoverType.SELF, want);
        Vec3 lost = want.subtract(d.position().subtract(before));
        if (lost.lengthSqr() > 1e-8) {
            if (age > 15 && crashes(d.droneType(), lost)) crashed = true;
            if (Math.abs(lost.x) > 1e-4) vel.x = 0;
            if (Math.abs(lost.y) > 1e-4) vel.y = 0;
            if (Math.abs(lost.z) > 1e-4) vel.z = 0;
        }
        d.setDeltaMovement(vel.x * DT, vel.y * DT, vel.z * DT);
    }
}
