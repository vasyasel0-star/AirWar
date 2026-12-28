package com.stxmods.airwar.client;

import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.DroneType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Flight model. Body axes: forward +Z, up +Y, right -X. Units: metres and seconds. */
public final class Flight {
    private static final float G = 9.81f, DT = 0.05f, CRASH = 7f;
    private static final int SUB = 5;

    /** Sticks, -1..1. Positive: climb/forward, pitch nose down, roll right, yaw right. */
    public record Input(float forward, float side, float lift, float yaw, float mouseX, float mouseY) {}

    public final Quaternionf q = new Quaternionf();
    private final Vector3f vel = new Vector3f();
    public float throttle, speed;
    public boolean acro, launched, crashed;
    private float motor, stickRoll, stickPitch;
    private int age;

    public Flight(DroneEntity d) {
        q.rotationYXZ((float) Math.toRadians(-d.getYRot()), (float) Math.toRadians(d.getXRot()), 0);
        Vec3 m = d.getDeltaMovement().scale(20);
        vel.set((float) m.x, (float) m.y, (float) m.z);
        // reconnecting to a plane that is already flying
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

    /** Creative-like: hangs in the air, goes where you push. */
    private void arcade(DroneEntity d, Input in) {
        float yaw = d.getYRot() + in.mouseX * 0.15f + in.yaw * 4f;
        float camPitch = Mth.clamp(d.getXRot() + in.mouseY * 0.15f, -89, 89);
        float r = yaw * Mth.DEG_TO_RAD;
        Vector3f want = new Vector3f(
                -Mth.sin(r) * in.forward - Mth.cos(r) * in.side,
                in.lift,
                Mth.cos(r) * in.forward - Mth.sin(r) * in.side).mul(16f);
        vel.lerp(want, 0.18f);
        q.rotationYXZ(-r, camPitch * Mth.DEG_TO_RAD, 0);
        throttle = in.lift > 0 ? 0.8f : 0.4f;
    }

    /** Betaflight-like rate curve: soft in the centre, about 670 deg/s at full stick. */
    private static float rate(float s) {
        return (float) Math.toRadians((110 * s + 210 * s * s * s) * Settings.sensitivity);
    }

    /** Real quad: sticks set rotation speed, thrust goes only along the drone's "up". */
    private void acro(DroneEntity d, DroneType t, Input in) {
        throttle = Mth.clamp(throttle + in.forward * 0.035f, 0, 1);
        // the mouse works as a spring-loaded right stick
        stickRoll = Mth.clamp(stickRoll * 0.75f + in.mouseX * 0.005f, -1, 1);
        stickPitch = Mth.clamp(stickPitch * 0.75f - in.mouseY * 0.005f, -1, 1);
        float roll = Mth.clamp(stickRoll + in.side, -1, 1);
        boolean resting = d.onGround() && throttle < 0.08f;
        float h = DT / SUB;
        for (int i = 0; i < SUB; i++) {
            if (!resting) {
                q.rotateY(-rate(in.yaw) * 0.6f * h).rotateX(rate(stickPitch) * h).rotateZ(rate(roll) * h).normalize();
            }
            motor += (throttle - motor) * Math.min(1, h / 0.06f);
            Vector3f a = q.transform(new Vector3f(0, motor * t.thrust * G, 0));
            a.y -= G;
            // air drag in body axes, stronger through the propeller plane
            Vector3f local = q.transformInverse(new Vector3f(vel));
            float s = local.length();
            local.mul(-0.022f * s - 0.15f, -0.055f * s - 0.3f, -0.022f * s - 0.15f);
            a.add(q.transform(local));
            vel.add(a.mul(h));
        }
        if (resting) {
            vel.x *= 0.5f;
            vel.z *= 0.5f;
        }
    }

    /** Fixed wing: always pulls forward, W/S change speed. */
    private void plane(DroneEntity d, DroneType t, Input in) {
        if (!launched) {
            vel.zero();
            if (in.forward <= 0) return;
            launched = true; // catapult start
            speed = t.minSpeed;
            d.setXRot(-18);
            d.setPos(d.getX(), d.getY() + 1.2, d.getZ());
        }
        speed = Mth.clamp(speed + in.forward * 8f * DT, t.minSpeed, t.maxSpeed);
        float turn = Mth.clamp(in.side + in.mouseX * 0.02f, -1, 1);
        float climb = Mth.clamp(in.lift + in.mouseY * 0.04f, -1, 1); // mouse forward = nose down
        float yaw = d.getYRot() + turn * t.turnRate * DT;
        float pitch = Mth.clamp(d.getXRot() - climb * t.turnRate * DT, -60, 70);
        float roll = Mth.lerp(0.15f, d.roll, turn * 35f);
        q.rotationYXZ(-yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD, roll * Mth.DEG_TO_RAD);
        q.transform(vel.set(0, 0, speed));
        throttle = speed / t.maxSpeed;
    }

    private void move(DroneEntity d) {
        if (launched || d.droneType().quad) age++;
        Vec3 want = new Vec3(vel.x * DT, vel.y * DT, vel.z * DT);
        Vec3 before = d.position();
        // never fly into a part of the world that has not arrived yet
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
