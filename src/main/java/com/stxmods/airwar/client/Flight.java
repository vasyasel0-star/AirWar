package com.stxmods.airwar.client;

import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.DroneType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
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
    private static final float G = 9.81f, DT = 0.05f, CRASH = 8.0f;
    private static final int SUB = 5;

    public record Input(float forward, float side, float lift, float yaw, float mouseX, float mouseY) {}

    public final Quaternionf q = new Quaternionf();
    private final Vector3f vel = new Vector3f();
    public float throttle, speed;
    public boolean acro, assist, launched, crashed;
    public float jamDrag = 1f;
    private float motor, stickRoll, stickPitch;
    private int age;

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
        else arcade(d, in);
        move(d);
        Vector3f e = q.getEulerAnglesYXZ(new Vector3f());
        d.setYRot((float) -Math.toDegrees(e.y));
        d.setXRot((float) Math.toDegrees(e.x));
        d.roll = (float) Math.toDegrees(e.z);
    }

    /** Arcade quad: snappy horizontal speed (22 m/s), crisp vertical climb/descend (14 m/s). */
    private void arcade(DroneEntity d, Input in) {
        float yaw = d.getYRot() + in.mouseX * 0.15f + in.yaw * 4f;
        float camPitch = Mth.clamp(d.getXRot() + in.mouseY * 0.15f, -89, 89);
        float r = yaw * Mth.DEG_TO_RAD;
        Vector3f want = new Vector3f(
                (-Mth.sin(r) * in.forward - Mth.cos(r) * in.side) * 22f,
                in.lift * 14f,
                (Mth.cos(r) * in.forward - Mth.sin(r) * in.side) * 22f).mul(jamDrag);
        vel.lerp(want, 0.24f);
        q.rotationYXZ(-r, camPitch * Mth.DEG_TO_RAD, 0);
        throttle = in.lift > 0 ? 0.85f : in.lift < 0 ? 0.15f : 0.48f;
    }

    /** Crisp Betaflight-like rate curve. */
    private static float rate(float s) {
        return (float) Math.toRadians((115 * s + 215 * s * s * s) * Settings.sensitivity);
    }

    /**
     * Stable, grippy Acro physics:
     * - W/S adjusts throttle cleanly (S descends smoothly down to zero thrust)
     * - Shift forces smooth vertical descent even while moving forward
     * - Exponentially stable damping (never overshoots or stutters!)
     */
    private void acro(DroneEntity d, DroneType t, Input in) {
        float thrustRatio = Math.max(1.4f, t.thrust);
        throttle = Mth.clamp(throttle + in.forward * 0.04f, 0f, 1f);

        stickRoll = Mth.clamp(stickRoll * 0.68f + in.mouseX * 0.0048f, -1f, 1f);
        stickPitch = Mth.clamp(stickPitch * 0.68f - in.mouseY * 0.0048f, -1f, 1f);
        float roll = Mth.clamp(stickRoll + in.side, -1f, 1f);
        float pitch = stickPitch;

        if (assist) {
            Vector3f e = q.getEulerAnglesYXZ(new Vector3f());
            float targetPitch = -pitch * (float) Math.toRadians(48);
            float targetRoll = roll * (float) Math.toRadians(48);
            if (Math.abs(pitch) < 0.06f) pitch = Mth.clamp((e.x - targetPitch) * 4.5f, -1f, 1f);
            if (Math.abs(roll) < 0.06f) roll = Mth.clamp((targetRoll - e.z) * 4.5f, -1f, 1f);
        }

        boolean resting = d.onGround() && throttle < 0.08f && in.lift <= 0f;
        float h = DT / SUB;
        for (int i = 0; i < SUB; i++) {
            if (!resting) {
                q.rotateY(-rate(in.yaw) * 0.6f * h)
                        .rotateX(rate(pitch) * h)
                        .rotateZ(rate(roll) * h)
                        .normalize();
            }
            motor += (throttle - motor) * Math.min(1f, h / 0.038f);
            Vector3f a = q.transform(new Vector3f(0, motor * thrustRatio * G * jamDrag, 0));
            a.y -= G;
            if (in.lift < 0f) {
                // Smooth direct descent on Shift
                vel.y = Mth.lerp(0.18f, vel.y, -11.5f);
            } else if (in.lift > 0f) {
                // Smooth direct climb assist on Space
                a.y += 10.5f;
            }
            vel.add(a.mul(h));
            // Always-stable exponential damping (strong grip laterally, smooth free fall vertically)
            vel.x *= (float) Math.exp(-0.55f * h);
            vel.z *= (float) Math.exp(-0.55f * h);
            vel.y *= (float) Math.exp(-0.22f * h);
        }

        // Clamp max speed to keep movement & client chunks completely smooth
        float spd = vel.length();
        if (spd > 32f) vel.mul(32f / spd);

        if (resting) {
            vel.x *= 0.5f;
            vel.z *= 0.5f;
            if (vel.y < 0) vel.y = 0;
        }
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

    private void move(DroneEntity d) {
        if (launched || d.droneType().quad) age++;
        Vec3 want = new Vec3(vel.x * DT, vel.y * DT, vel.z * DT);
        Vec3 before = d.position();
        if (!d.level().hasChunk((int) Math.floor(before.x + want.x) >> 4, (int) Math.floor(before.z + want.z) >> 4)) return;
        d.move(MoverType.SELF, want);
        Vec3 lost = want.subtract(d.position().subtract(before));
        if (lost.lengthSqr() > 1e-8) {
            if (age > 15 && lost.length() / DT > CRASH) crashed = true;
            if (Math.abs(lost.x) > 1e-4) vel.x = 0;
            if (Math.abs(lost.y) > 1e-4) vel.y = 0;
            if (Math.abs(lost.z) > 1e-4) vel.z = 0;
        }
        d.setDeltaMovement(vel.x * DT, vel.y * DT, vel.z * DT);
    }
}
