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
    public boolean acro, launched, crashed;
    public float jamDrag = 1f;
    private int age;
    private boolean flare, righting;
    /** Ticks after a wheeled take-off during which touching the ground is forgiven. */
    private int liftoff;
    /** Direction the plane is actually moving: it lags behind the nose, that is its inertia. */
    private Vector3f path;
    /** Take-off rotation on the wheels (radians of nose up), pitch rate in the air, fall speed off an edge. */
    private float rotate, pitchRate, fall;

    public Flight(DroneEntity d) {
        q.rotationYXZ((float) Math.toRadians(-d.getYRot()), (float) Math.toRadians(d.getXRot()), 0);
        Vec3 m = d.getDeltaMovement().scale(20);
        vel.set((float) m.x, (float) m.y, (float) m.z);
        plane = !d.droneType().quad;
        if (plane) {
            q.rotationYXZ((float) Math.toRadians(-d.getYRot()), (float) Math.toRadians(d.getXRot()), (float) Math.toRadians(d.roll));
            throttle = d.throttle();
            if (!d.grounded() && m.length() > 1) {
                launched = true;
                speed = (float) m.length();
            }
        }
        before.set(attitude());
    }

    public Vector3f velocity() { return vel; }

    /** Full orientation as drawn: the attitude plus the lean of the current turn. */
    Quaternionf attitude() {
        Quaternionf out = new Quaternionf(q);
        if (plane) out.rotateZ((float) Math.toRadians(bank));
        return out;
    }
    private boolean plane;
    /** Orientation at the start of this tick: the camera moves between it and the current one every frame. */
    private final Quaternionf before = new Quaternionf();

    Quaternionf view(float partial) {
        return new Quaternionf(before).slerp(attitude(), partial);
    }

    /** Visual lean of the arcade camera in degrees. */
    private float bank, nod, nodO;
    public float nod(float partial) { return acro ? 0 : Mth.lerp(partial, nodO, nod); }

    public void tick(DroneEntity d, Input in) {
        before.set(attitude());
        DroneType t = d.droneType();
        plane = !t.quad;
        if (!t.quad) plane(d, t, in);
        else if (acro) acro(d, t, in);
        else arcade(d, t, in);
        // holding Shift near the ground gives a soft touchdown
        if (t.quad && in.lift < 0) {
            double h = height(d, 6);
            if (h < 4) vel.y = Math.max(vel.y, -(float) Math.max(1.2, h * 1.5));
        }
        move(d);
        Vector3f e = attitude().getEulerAnglesYXZ(new Vector3f());
        d.setYRot((float) -Math.toDegrees(e.y));
        d.setXRot((float) Math.toDegrees(e.x));
        d.roll = (float) Math.toDegrees(e.z);
        nodO = nod;
        if (t.quad && !acro) {
            bank += (in.side * 6f - bank) * 0.18f;
            nod += (in.forward * 3.5f - nod) * 0.18f;
            d.roll = bank;
        }
    }

    /** Precise flying for gaps: held sprint key. */
    public boolean slow;

    /**
     * Arcade quad. The momentum turns together with the nose and sideways drift dies quickly, so the
     * drone goes where it looks. It gathers speed gently and stops in a few metres.
     */
    private void arcade(DroneEntity d, DroneType t, Input in) {
        // arcade: above 60% of top speed the turn gets heavier; how much is the pilot's choice in the settings.
        // Extra mouse movement is dropped, not saved up.
        float wanted = in.mouseX * 0.15f + in.yaw * 4f;
        float pace = (float) Math.sqrt(vel.x * vel.x + vel.z * vel.z) / t.maxSpeed;
        float heavy = Mth.clamp((pace - 0.6f) / 0.4f, 0f, 1f);
        if (heavy > 0f && Settings.arcadeTurn > 0) {
            float limit = 300f / Settings.arcadeTurn / heavy; // degrees a tick
            wanted = Mth.clamp(wanted, -limit, limit);
        }
        float yaw = d.getYRot() + wanted;
        float camPitch = Mth.clamp(d.getXRot() + in.mouseY * 0.15f, -89, 89);
        float r = yaw * Mth.DEG_TO_RAD;
        float turn = Mth.wrapDegrees(yaw - d.getYRot()) * 0.9f * Mth.DEG_TO_RAD;
        float c = Mth.cos(turn), sn = Mth.sin(turn);
        vel.set(vel.x * c - vel.z * sn, vel.y, vel.x * sn + vel.z * c);

        float top = t.maxSpeed * (slow ? 0.3f : 1f) * jamDrag;
        float forward = in.forward > 0 ? in.forward : in.forward * 0.6f;
        float side = in.side * 0.55f;
        float wx = (-Mth.sin(r) * forward - Mth.cos(r) * side) * top;
        float wz = (Mth.cos(r) * forward - Mth.sin(r) * side) * top;
        float want = (float) Math.sqrt(wx * wx + wz * wz);
        boolean interceptor = t == DroneType.STRIZH; // spools up more slowly, brakes well
        if (want > 0.01f) {
            float ux = wx / want, uz = wz / want;
            float along = vel.x * ux + vel.z * uz;
            float sx = (vel.x - ux * along) * 0.7f, sz = (vel.z - uz * along) * 0.7f;
            float gain = interceptor ? 7f : Mth.lerp(Mth.clamp(along / want, 0f, 1f), 8f, 14f);
            float brake = interceptor ? 18f : 24f;
            along += Mth.clamp(want - along, -brake * DT, (along < 0 ? brake : gain) * DT);
            vel.x = ux * along + sx;
            vel.z = uz * along + sz;
        } else {
            float keep = interceptor ? 0.9f : 0.84f;
            vel.x *= keep;
            vel.z *= keep;
        }
        float climb = Math.min(9f, t.maxSpeed * 0.4f) * (slow ? 0.45f : 1f);
        vel.y += Mth.clamp((in.lift * climb - vel.y) * 0.22f, -18f * DT, 18f * DT);
        q.rotationYXZ(-r, camPitch * Mth.DEG_TO_RAD, 0);
        throttle += (load(t, in.lift) - throttle) * 0.25f;
    }

    /** How hard the rotors work in arcade mode. */
    private float load(DroneType t, float lift) {
        float flat = (float) Math.sqrt(vel.x * vel.x + vel.z * vel.z);
        return Mth.clamp(0.42f + lift * 0.4f + flat / t.maxSpeed * 0.4f, 0f, 1f);
    }

    /** While the autopilot flies: read speed and throttle from the drone's motion. */
    void observe(DroneEntity d) {
        DroneType t = d.droneType();
        vel.set((float) (d.getX() - d.xo) * 20, (float) (d.getY() - d.yo) * 20, (float) (d.getZ() - d.zo) * 20);
        speed = vel.length();
        stalling = false;
        launched = speed > 1;
        throttle = t.quad ? (speed > 0.2f || !d.onGround() ? load(t, Mth.clamp(vel.y / 4, -1, 1)) : 0)
                : d.throttle();
    }

    /** The player takes the sticks from the autopilot. */
    void resume(DroneEntity d) {
        q.rotationYXZ((float) Math.toRadians(-d.getYRot()), (float) Math.toRadians(d.getXRot()), 0);
        if (launched) age = 16;
        path = null;
        rotate = fall = pitchRate = 0;
        if (!launched && d.droneType().wheeled()) speed = (float) d.getDeltaMovement().length() * 20; // taken over while rolling
        bank = 0;
        before.set(attitude());
        if (!d.droneType().quad) throttle = d.throttle();
    }

    /* Acro: the sticks set rotation, thrust acts along the drone's own up axis, the rest is gravity and drag. */
    private static final float ACRO_G = 12f;
    private double pendingRoll, pendingPitch, yawRate, wRamp;
    private float thrustLag;
    private float yawDir;

    /** thrust/weight, pitch-roll rate (deg/tick), yaw rate (deg/tick) */
    private static float[] spec(DroneType t) {
        return switch (t) {
            case FPV_SCOUT -> new float[]{5.0f, 24f, 11f};
            case FPV_7 -> new float[]{3.4f, 24f, 11f};
            case VAMPIRE -> new float[]{1.9f, 14f, 7f};
            default -> new float[]{2.8f, 21f, 10f};
        };
    }

    /** Mouse and A/D yaw, every rendered frame. dx, dy in degrees, dt in seconds. */
    public void look(DroneType t, float dx, float dy, float dt) {
        if (dt <= 0 || crashed) return;
        float[] s = spec(t);
        double sens = Settings.sensitivity;
        pendingRoll += dx * sens * 0.8;
        pendingPitch -= dy * sens * 0.8;
        // the frame catches up with the stick after a moment: rotational inertia
        double k = 1 - Math.exp(-dt / 0.08), limit = s[1] * 20 * dt;
        double roll = Mth.clamp(pendingRoll * k, -limit, limit);
        double pitch = Mth.clamp(pendingPitch * k, -limit, limit);
        pendingRoll = Mth.clamp(pendingRoll - roll, -90, 90);
        pendingPitch = Mth.clamp(pendingPitch - pitch, -90, 90);

        float bankNow = (float) Math.sin(q.getEulerAnglesYXZ(new Vector3f()).z);
        double wantYaw = (yawDir + bankNow * 0.35) * s[2] * 20;
        yawRate += (wantYaw - yawRate) * (1 - Math.exp(-dt / 0.15));

        q.rotateY((float) Math.toRadians(-yawRate * dt))
                .rotateX((float) Math.toRadians(pitch))
                .rotateZ((float) Math.toRadians(roll))
                .normalize();
    }

    /** Space/Shift = more/less throttle, W = gas, S = air brake, no keys = close to hover. */
    private void acro(DroneEntity d, DroneType t, Input in) {
        float twr = spec(t)[0];
        yawDir = Math.max(-1, Math.min(1, in.yaw));
        Vector3f up = q.transform(new Vector3f(0, 1, 0));
        float hover = 1f / twr;
        float want = up.y > 0.1f ? hover / Math.max(up.y, 0.6f) : 0.08f;
        if (in.lift > 0) want += hover * 0.9f;
        else if (in.lift < 0) want -= hover * 0.8f;
        else if (up.y > 0.5f) want -= vel.y * 1.1f / (twr * ACRO_G);
        if (in.forward > 0) want += hover * 0.25f;
        want = Mth.clamp(want, 0, 1);
        thrustLag += (want - thrustLag) * 0.35f;
        throttle = thrustLag;

        float thrust = thrustLag * twr * ACRO_G * jamDrag;
        float vmax = t.maxSpeed * 1.2f;
        float drag = 0.25f + Math.max(0.006f, (18f - 0.25f * vmax) / (vmax * vmax)) * vel.length();
        float ax = up.x * thrust - vel.x * drag;
        float ay = up.y * thrust - ACRO_G - vel.y * drag;
        float az = up.z * thrust - vel.z * drag;

        wRamp = in.forward > 0 ? Math.min(1, wRamp + 0.05) : 0;
        if (wRamp > 0) {
            Vector3f nose = q.transform(new Vector3f(0, 0, 1));
            float flat = (float) Math.sqrt(nose.x * nose.x + nose.z * nose.z);
            if (flat > 0.1f) {
                ax += nose.x / flat * 5f * (float) wRamp;
                az += nose.z / flat * 5f * (float) wRamp;
            }
        }
        vel.add(ax * DT, ay * DT, az * DT);
        if (in.forward < 0) {
            vel.x *= 0.93f;
            vel.z *= 0.93f;
        }
        if (d.onGround() && in.lift <= 0 && in.forward <= 0) {
            throttle = thrustLag = 0;
            vel.x *= 0.5f;
            vel.z *= 0.5f;
            if (vel.y < 0) vel.y = 0;
        }
    }

    /** Fixed wing: W/S adjust speed, A/D bank & turn, Space/Shift climb/descend cleanly. */
    /** Too slow for the wings: the nose drops and the plane sinks. */
    public boolean stalling;

    private void plane(DroneEntity d, DroneType t, Input in) {
        // the throttle is a lever: it stays where it was left; only wheeled planes can shut the engine down
        float lever = Mth.clamp(throttle + in.forward * 0.6f * DT, t.wheeled() ? 0f : 0.2f, 1f);
        stalling = false;
        if (!launched && t.wheeled()) {
            roll(d, t, in);
            return;
        }
        if (!launched) { // off the launcher; once down it needs a launcher again
            vel.zero();
            throttle = 0;
            if (in.forward <= 0 || age > 0) return;
            launched = true;
            speed = t.minSpeed;
            throttle = 0.8f;
            path = null;
            d.setXRot(-18);
            d.setPos(d.getX(), d.getY() + 1.2, d.getZ());
            lever = throttle;
        }
        throttle = lever;
        // throttle back close to the ground: the plane flares and lands
        Vector3f nose = q.transform(new Vector3f(0, 0, 1)), top = q.transform(new Vector3f(0, 1, 0));
        float dip = (float) Math.toDegrees(Math.asin(Mth.clamp(-nose.y, -1f, 1f)));
        if (in.forward > 0 || throttle >= 0.25f) flare = false;
        else if (speed <= t.minSpeed * 1.2f && top.y > 0.5f && dip > -5 && dip < 25 && height(d, 8) < 6) flare = true;
        if (flare) {
            boolean down = d.onGround();
            speed = down ? Math.max(0, speed - 8f * DT) : Math.max(t.minSpeed * 0.4f, speed - 3f * DT);
            float yawNow = d.getYRot() + in.side * t.turnRate * (down ? 1.5f : 0.8f) * DT * Math.min(1, speed / 3);
            q.rotationYXZ(-yawNow * Mth.DEG_TO_RAD, (down ? 0 : -5) * Mth.DEG_TO_RAD, 0);
            bank = 0;
            path = null;
            vel.set(-Mth.sin(yawNow * Mth.DEG_TO_RAD) * speed, down ? -1f : -1.8f, Mth.cos(yawNow * Mth.DEG_TO_RAD) * speed);
            if (down && speed <= 0.5f) {
                launched = flare = false;
                speed = 0;
                vel.zero();
            }
            return;
        }
        // engine and drag change the speed slowly (the plane has weight); climbing costs it, diving and
        // pulling hard turns give it back or take it away
        if (path == null) path = new Vector3f(nose);
        speed += Mth.clamp(throttle * t.maxSpeed - speed, -2.5f * DT, 4f * DT);
        speed -= (path.y * 9f + Math.abs(Mth.sin(bank * Mth.DEG_TO_RAD)) * 2f) * DT;
        speed = Mth.clamp(speed, 0f, t.maxSpeed * 1.15f);
        float wing = Mth.clamp(speed / (t.minSpeed * 0.85f), 0f, 1f);
        stalling = wing < 1f;
        float grip = Math.max(0.25f, wing);
        float turn = Mth.clamp(in.side, -1, 1);
        float climb = Mth.clamp(-in.lift + in.mouseY * 0.04f, -1, 1);
        // A/D roll the plane first, and it is the bank that turns it; the elevator also takes a moment
        bank = Mth.lerp(0.12f, bank, turn * 40f);
        pitchRate = Mth.lerp(0.22f, pitchRate, climb * t.turnRate * 1.6f * grip);
        float heading = Mth.sin(bank * Mth.DEG_TO_RAD) / Mth.sin(40f * Mth.DEG_TO_RAD)
                * t.turnRate * 1.4f * grip * DT * Mth.DEG_TO_RAD;
        if (top.y > 0.5f || righting) q.premul(new Quaternionf().rotationY(-heading));
        else q.rotateY(-heading);
        q.rotateX(pitchRate * DT * Mth.DEG_TO_RAD);
        if (wing < 1f) { // the nose falls towards the ground
            Vector3f axis = new Vector3f(nose).cross(0, -1, 0);
            if (axis.lengthSquared() > 1e-4f) {
                q.premul(new Quaternionf().rotationAxis((1 - wing) * 55f * DT * Mth.DEG_TO_RAD, axis.normalize()));
            }
        }
        // hands off the turn: a plane that is right way up levels its wings
        Vector3f e = q.getEulerAnglesYXZ(new Vector3f());
        if (turn == 0 && climb == 0 && top.y > 0.5f && Math.abs(e.x) < 1f) q.rotationYXZ(e.y, e.x, e.z * 0.92f);
        righting = DroneEntity.rightSelf(q, righting, Math.abs(climb) > 0.2f, 70f * DT * Mth.DEG_TO_RAD);
        q.normalize();
        // the flight path follows the nose with a short delay, longer when there is little air over the wings
        Vector3f aim = q.transform(new Vector3f(0, 0, 1));
        path.lerp(aim, 1f - (float) Math.exp(-DT * 6f * grip));
        if (path.lengthSquared() < 1e-4f) path.set(aim);
        path.normalize();
        vel.set(path).mul(speed);
        vel.y -= (1 - wing * wing) * 14f;
    }

    /**
     * On the wheels: the engine pulls the plane along the ground, S brakes, A/D steer the front wheel.
     * At take-off speed Space lifts the nose (a little later it lifts by itself), and only then it flies.
     */
    private void roll(DroneEntity d, DroneType t, Input in) {
        flare = false;
        path = null;
        bank = 0;
        throttle = Mth.clamp(throttle + in.forward * 0.6f * DT, 0f, 1f);
        float brake = in.forward < 0 ? 12f : 3f;
        speed = Math.max(0, speed + Mth.clamp(throttle * t.maxSpeed - speed, -brake * DT, t.minSpeed * 0.5f * DT));
        speed = Math.min(speed, t.minSpeed * 1.35f);
        float steer = Math.min(1f, speed / 3f) * Mth.lerp(Mth.clamp(speed / t.minSpeed, 0f, 1f), 1f, 0.35f);
        float heading = d.getYRot() + in.side * t.turnRate * 1.5f * DT * steer;
        boolean pull = speed >= t.minSpeed && (in.lift > 0 || speed >= t.minSpeed * 1.25f);
        rotate = Mth.clamp(rotate + (pull ? 18f : -30f) * DT, 0f, 11f);
        q.rotationYXZ(-heading * Mth.DEG_TO_RAD, -rotate * Mth.DEG_TO_RAD, 0);

        boolean ground = d.grounded();
        fall = ground ? 0f : fall + 9f * DT; // rolled off an edge
        vel.set(-Mth.sin(heading * Mth.DEG_TO_RAD) * speed, -1f - fall, Mth.cos(heading * Mth.DEG_TO_RAD) * speed);
        if (pull && rotate >= 8f || !ground && fall > 2f && speed >= t.minSpeed * 0.85f) {
            launched = true;
            liftoff = 30;
            fall = 0;
            rotate = 0;
            pitchRate = 0;
            vel.y = Mth.sin(11f * Mth.DEG_TO_RAD) * speed;
        }
    }

    private static double height(DroneEntity d, double max) {
        Vec3 from = d.position();
        var hit = d.level().clip(new ClipContext(from, from.add(0, -max, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, d));
        return hit.getType() == HitResult.Type.MISS ? max : from.y - hit.getLocation().y;
    }

    /** Only a blocked speed above 25 km/h sets the drone off; slower touches and landings do not. */
    private static boolean crashes(Vec3 lost) {
        return lost.length() / DT > DroneType.CRASH_SPEED;
    }

    private void move(DroneEntity d) {
        if (launched || d.droneType().quad) age++;
        Vec3 want = new Vec3(vel.x * DT, vel.y * DT, vel.z * DT);
        Vec3 before = d.position();
        if (!d.level().hasChunk((int) Math.floor(before.x + want.x) >> 4, (int) Math.floor(before.z + want.z) >> 4)) return;
        d.move(MoverType.SELF, want);
        Vec3 got = d.position().subtract(before);
        Vec3 lost = want.subtract(got);
        // rolling up onto a slab or snow is a step, not a hit
        if (want.y <= 0 && got.y > want.y + 0.05 && d.droneType().wheeled()) lost = new Vec3(lost.x, 0, lost.z);
        if (lost.lengthSqr() > 1e-8) {
            boolean ground = liftoff == 0 && want.y < 0 && got.y - want.y > 1e-4; // flying or rolling into the ground
            if (age > 15 && (crashes(lost) || ground && want.length() / DT > d.droneType().groundLimit())) crashed = true;
            if (Math.abs(lost.x) > 1e-4) vel.x = 0;
            if (Math.abs(lost.y) > 1e-4) vel.y = 0;
            if (Math.abs(lost.z) > 1e-4) vel.z = 0;
        }
        if (d.droneType().wheeled() && launched) wheels(d, want);
        d.setDeltaMovement(vel.x * DT, vel.y * DT, vel.z * DT);
    }

    /** The touch decides: slow, gentle, wings level and nose not down is a landing, anything else a crash. */
    private void wheels(DroneEntity d, Vec3 want) {
        if (liftoff > 0) {
            liftoff--;
            return;
        }
        if (age <= 15 || !d.grounded()) return;
        DroneType t = d.droneType();
        Vector3f nose = q.transform(new Vector3f(0, 0, 1)), top = q.transform(new Vector3f(0, 1, 0));
        if (speed > t.minSpeed * 1.3f          // too fast
                || -want.y / DT > 5            // coming down too hard
                || top.y < 0.94f               // on a side or on the back
                || Math.abs(bank) > 20f        // wings not level
                || nose.y < -0.14f) {          // nose down more than 8 degrees
            crashed = true;
            return;
        }
        // down on the wheels: from here it rolls, brakes and may take off again
        launched = flare = false;
        path = null;
        bank = rotate = pitchRate = fall = 0;
        Vector3f e = q.getEulerAnglesYXZ(new Vector3f());
        q.rotationY(e.y);
        vel.y = 0;
    }
}
