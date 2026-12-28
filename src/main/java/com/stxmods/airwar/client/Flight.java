package com.stxmods.airwar.client;

import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.DroneType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Flight model. Body axes: forward +Z, up +Y, right -X. Units: metres and seconds.
 * Upgraded for AirWar 0.5.0 Standalone: smoother, more realistic acro with optional
 * Angle/Stabilizer assist, ground effect cushion, expo throttle curve, and propwash feel.
 */
public final class Flight {
    private static final float G = 9.81f, DT = 0.05f, CRASH = 8.0f;
    private static final int SUB = 5;

    /** Sticks, -1..1. Positive: climb/forward, pitch nose down, roll right, yaw right. */
    public record Input(float forward, float side, float lift, float yaw, float mouseX, float mouseY) {}

    public final Quaternionf q = new Quaternionf();
    private final Vector3f vel = new Vector3f();
    public float throttle, speed;
    public boolean acro, assist, launched, crashed;
    public float jamDrag = 1f;
    private float motor, stickRoll, stickPitch;
    private float angVelYaw, angVelPitch, angVelRoll;
    private float propwash;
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
    public float propwash() { return propwash; }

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
                Mth.cos(r) * in.forward - Mth.sin(r) * in.side).mul(16f * jamDrag);
        vel.lerp(want, 0.20f);
        q.rotationYXZ(-r, camPitch * Mth.DEG_TO_RAD, 0);
        throttle = in.lift > 0 ? 0.8f : in.lift < 0 ? 0.25f : 0.45f;
        propwash = 0f;
    }

    /** Betaflight-like rate curve: gentle centre for precision, fast flips at full stick. */
    private static float rate(float s) {
        float a = Math.abs(s);
        float curved = 0.25f * s + 0.75f * s * a * a;
        return (float) Math.toRadians((120 * s + 250 * curved) * Settings.sensitivity);
    }

    /**
     * Gentle expo throttle curve centered around hover thrust so altitude control in acro
     * feels natural and far less twitchy.
     */
    private static float shapedThrust(float raw, float hoverRatio) {
        float d = raw - hoverRatio;
        float shaped = hoverRatio + d * (0.55f + 0.45f * Math.abs(d) / Math.max(0.1f, Math.max(hoverRatio, 1f - hoverRatio)));
        return Mth.clamp(shaped, 0f, 1.0f);
    }

    /** Distance above nearest solid block below (up to 3m), for ground-effect cushion. */
    private static float groundClearance(DroneEntity d) {
        BlockPos base = d.blockPosition();
        for (int dy = 0; dy <= 3; dy++) {
            BlockPos check = base.below(dy);
            if (!d.level().getBlockState(check).getCollisionShape(d.level(), check).isEmpty()) {
                return Math.max(0f, (float) (d.getY() - (check.getY() + 1.0)));
            }
        }
        return 3f;
    }

    /**
     * Realistic FPV quad physics with optional Angle/Stabilizer assist (H key):
     * - Sticks drive angular velocity with subtle rotational inertia (feels weighty, not robotic)
     * - Air drag is stronger perpendicular to the rotor disc
     * - Ground effect adds slight extra lift close to terrain
     * - Propwash adds subtle oscillation when descending fast into your own wake
     */
    private void acro(DroneEntity d, DroneType t, Input in) {
        float thrustRatio = Math.max(1.2f, t.thrust);
        float hover = Mth.clamp(1f / thrustRatio, 0.15f, 0.65f);

        // W/S control throttle; Space gives a brief vertical boost / easy hover nudge
        float thrStep = in.forward * 0.028f + in.lift * 0.018f;
        throttle = Mth.clamp(throttle + thrStep, 0f, 1f);
        // Gentle deadzone snap near hover if user releases throttle briefly while Space isn't held
        if (Math.abs(in.forward) < 0.01f && Math.abs(in.lift) < 0.01f && Math.abs(throttle - hover) < 0.018f) {
            throttle = Mth.lerp(0.12f, throttle, hover);
        }

        // Spring-loaded virtual right stick on the mouse (easier to center and hold angles)
        stickRoll = Mth.clamp(stickRoll * 0.72f + in.mouseX * 0.0045f, -1f, 1f);
        stickPitch = Mth.clamp(stickPitch * 0.72f - in.mouseY * 0.0045f, -1f, 1f);
        if (Math.abs(in.mouseX) < 0.01f && Math.abs(stickRoll) < 0.015f) stickRoll = 0f;
        if (Math.abs(in.mouseY) < 0.01f && Math.abs(stickPitch) < 0.015f) stickPitch = 0f;

        float rollCmd = Mth.clamp(stickRoll + in.side, -1f, 1f);
        float pitchCmd = stickPitch;
        float yawCmd = in.yaw;

        // Optional Angle/Acro-Trainer assist: gently pulls pitch/roll back toward level when sticks center
        if (assist) {
            Vector3f e = q.getEulerAnglesYXZ(new Vector3f());
            float curPitch = e.x;
            float curRoll = e.z;
            float targetPitch = -pitchCmd * (float) Math.toRadians(52);
            float targetRoll = rollCmd * (float) Math.toRadians(52);
            float kp = 5.2f;
            float assistPitch = Mth.clamp((curPitch - targetPitch) * kp, -1f, 1f);
            float assistRoll = Mth.clamp((targetRoll - curRoll) * kp, -1f, 1f);
            // Blend: when stick is released, smoothly self-level; when moving, stay responsive
            float pBlend = Math.max(0.35f, 1f - Math.abs(pitchCmd));
            float rBlend = Math.max(0.35f, 1f - Math.abs(rollCmd));
            pitchCmd = Mth.lerp(pBlend * 0.75f, pitchCmd, assistPitch);
            rollCmd = Mth.lerp(rBlend * 0.75f, rollCmd, assistRoll);
        }

        boolean resting = d.onGround() && throttle < 0.08f;
        float clearance = groundClearance(d);
        float groundEffect = clearance < 1.5f ? 1f + (1.5f - clearance) / 1.5f * 0.16f : 1f;

        // Subtle propwash when descending faster than 3.5 m/s with low horizontal speed
        float horizSpd = (float) Math.hypot(vel.x, vel.z);
        float targetWash = (vel.y < -3.5f && horizSpd < 7f) ? Mth.clamp((-vel.y - 3.5f) / 8f, 0f, 1f) : 0f;
        propwash = Mth.lerp(0.18f, propwash, targetWash);

        float shaped = shapedThrust(throttle, hover);
        float h = DT / SUB;
        for (int i = 0; i < SUB; i++) {
            if (!resting) {
                float wantYaw = -rate(yawCmd) * 0.65f;
                float wantPitch = rate(pitchCmd);
                float wantRoll = rate(rollCmd);
                // First-order rotational response (smooth, weighty inertia)
                float resp = Math.min(1f, h / 0.032f);
                angVelYaw += (wantYaw - angVelYaw) * resp;
                angVelPitch += (wantPitch - angVelPitch) * resp;
                angVelRoll += (wantRoll - angVelRoll) * resp;
                // Tiny propwash wobble
                float washNoise = propwash * 0.35f * Mth.sin((d.tickCount * SUB + i) * 1.9f);
                q.rotateY(angVelYaw * h)
                        .rotateX((angVelPitch + washNoise) * h)
                        .rotateZ((angVelRoll - washNoise * 0.7f) * h)
                        .normalize();
            } else {
                angVelYaw = angVelPitch = angVelRoll = 0f;
            }
            // Motor spool curve: faster spin-up, realistic spin-down
            float tau = shaped > motor ? 0.045f : 0.075f;
            motor += (shaped - motor) * Math.min(1f, h / tau);

            float effThrust = motor * thrustRatio * G * groundEffect * jamDrag;
            Vector3f a = q.transform(new Vector3f(0, effThrust, 0));
            a.y -= G;

            // Air drag in body axes (stronger across propeller plane + slight translational lift boost)
            Vector3f local = q.transformInverse(new Vector3f(vel));
            float s = local.length();
            float transLift = horizSpd > 2f ? Math.min(1.6f, horizSpd * 0.08f) : 0f;
            a.y += transLift;
            local.mul(-0.020f * s - 0.14f, -0.058f * s - 0.32f, -0.020f * s - 0.14f);
            a.add(q.transform(local));
            vel.add(a.mul(h));
        }

        if (resting) {
            vel.x *= 0.45f;
            vel.z *= 0.45f;
            if (vel.y < 0) vel.y = 0;
        }
    }

    /** Fixed wing: always pulls forward, W/S change speed. */
    private void plane(DroneEntity d, DroneType t, Input in) {
        if (!launched) {
            vel.zero();
            if (in.forward <= 0) return;
            launched = true;
            speed = t.minSpeed;
            d.setXRot(-18);
            d.setPos(d.getX(), d.getY() + 1.2, d.getZ());
        }
        speed = Mth.clamp(speed + in.forward * 8f * DT, t.minSpeed, t.maxSpeed) * Mth.lerp(0.5f, 1f, jamDrag);
        speed = Math.max(t.minSpeed * 0.85f, speed);
        float turn = Mth.clamp(in.side + in.mouseX * 0.02f, -1, 1);
        float climb = Mth.clamp(in.lift + in.mouseY * 0.04f, -1, 1);
        float yaw = d.getYRot() + turn * t.turnRate * DT;
        float pitch = Mth.clamp(d.getXRot() - climb * t.turnRate * DT, -65, 72);
        float roll = Mth.lerp(0.15f, d.roll, turn * 38f);
        q.rotationYXZ(-yaw * Mth.DEG_TO_RAD, pitch * Mth.DEG_TO_RAD, roll * Mth.DEG_TO_RAD);
        q.transform(vel.set(0, 0, speed));
        throttle = Mth.clamp(speed / t.maxSpeed, 0f, 1f);
        propwash = 0f;
    }

    private void move(DroneEntity d) {
        if (launched || d.droneType().quad) age++;
        Vec3 want = new Vec3(vel.x * DT, vel.y * DT, vel.z * DT);
        Vec3 before = d.position();
        if (!d.level().hasChunk((int) Math.floor(before.x + want.x) >> 4, (int) Math.floor(before.z + want.z) >> 4)) return;
        d.move(MoverType.SELF, want);
        Vec3 lost = want.subtract(d.position().subtract(before));
        if (lost.lengthSqr() > 1e-8) {
            float impact = (float) (lost.length() / DT);
            if (age > 15 && impact > CRASH) crashed = true;
            if (Math.abs(lost.x) > 1e-4) vel.x = 0;
            if (Math.abs(lost.y) > 1e-4) vel.y = 0;
            if (Math.abs(lost.z) > 1e-4) vel.z = 0;
        }
        d.setDeltaMovement(vel.x * DT, vel.y * DT, vel.z * DT);
    }
}
