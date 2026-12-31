package com.stxmods.airwar;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Server side flight of one drone without a pilot: route, strike, drops, return and landing. */
final class Autopilot {
    enum Phase { ROLL, TAKEOFF, ROUTE, HOLD, DIVE, RETURN, LAND }

    private final DroneEntity d;
    final Mission mission;
    private final BlockPos home;
    private final double baseY;
    private Phase phase;
    private int leg, age;
    private double lastDist = Double.MAX_VALUE;
    private Vec3 holdAt;
    private boolean goingAround, landStraight;
    private double rolling;

    Autopilot(DroneEntity d, Mission mission, BlockPos home) {
        this.d = d;
        this.mission = mission;
        this.home = home;
        this.baseY = home.getY();
        this.phase = d.droneType().quad ? Phase.TAKEOFF : Phase.ROUTE;
        if (mission.points().isEmpty()) hold();
    }

    /** Wheeled take-off: a short run along the ground first. */
    void roll() {
        if (phase == Phase.ROUTE) phase = Phase.ROLL;
    }

    void goHome() {
        if (phase == Phase.RETURN || phase == Phase.LAND) return;
        phase = Phase.RETURN;
        lastDist = Double.MAX_VALUE;
    }

    void landHere() {
        phase = Phase.LAND;
        landStraight = true;
        holdAt = d.position();
    }

    void hold() {
        phase = Phase.HOLD;
        holdAt = d.position();
    }

    private double speed() { return d.droneType().maxSpeed * mission.speed() / 100.0 * 0.85 / 20.0; }

    void tick(ServerLevel level) {
        age++;
        d.setThrottle(phase == Phase.LAND ? 0.2f : 0.8f);
        switch (phase) {
            case ROLL -> takeOffRun(level);
            case TAKEOFF -> takeoff(level);
            case ROUTE -> route(level);
            case HOLD -> orbit(level);
            case DIVE -> dive(level);
            case RETURN -> back(level);
            case LAND -> land(level);
        }
    }

    private void takeoff(ServerLevel level) {
        double top = Math.min(baseY + mission.altitude(), level.getMaxBuildHeight() - 6);
        if (d.getY() >= top - 4 || age > 400) {
            phase = Phase.ROUTE;
            return;
        }
        apply(level, new Vec3(0, Mth.clamp((top - d.getY()) * 0.1, 0.15, 0.6), 0), 0);
    }

    private void takeOffRun(ServerLevel level) {
        double lift = d.droneType().minSpeed / 20.0;
        rolling = Math.min(lift, rolling + lift / 20); // about a second, half a dozen blocks
        float yaw = d.getYRot();
        boolean off = rolling >= lift;
        Vec3 v = new Vec3(-Math.sin(yaw * Mth.DEG_TO_RAD) * rolling, off ? 0.45 : -0.05,
                Math.cos(yaw * Mth.DEG_TO_RAD) * rolling);
        d.setXRot(off ? -12 : 0);
        d.setDeltaMovement(v);
        d.move(MoverType.SELF, v);
        if (d.horizontalCollision) {
            d.touchDown(level); // no room for the run
        } else if (off) {
            phase = Phase.ROUTE;
            age = 0;
        }
    }

    private Vec3 point(ServerLevel level, BlockPos p) {
        int y = p.getY();
        if (y == Orders.GROUND && level.hasChunk(p.getX() >> 4, p.getZ() >> 4)) {
            y = level.getHeight(Heightmap.Types.WORLD_SURFACE, p.getX(), p.getZ()) - 1;
        }
        return new Vec3(p.getX() + 0.5, y, p.getZ() + 0.5);
    }

    private void route(ServerLevel level) {
        DroneType t = d.droneType();
        Vec3 at = point(level, mission.points().get(leg));
        double dx = at.x - d.getX(), dz = at.z - d.getZ(), flat = Math.sqrt(dx * dx + dz * dz);
        boolean last = leg == mission.points().size() - 1;
        double height = baseY + mission.altitude();

        if (last && t.oneWay() && at.y != Orders.GROUND) {
            double start = Math.max(12, (d.getY() - at.y) * 1.3);
            double off = Math.abs(Mth.wrapDegrees(bearing(dx, dz) - d.getYRot()));
            if (goingAround) {
                if (flat > start + mission.radius() * 2) goingAround = false;
                cruise(level, d.getYRot(), height);
                return;
            }
            if (flat <= start) {
                if (t.quad || off < 35) phase = Phase.DIVE;
                else goingAround = true;
                return;
            }
        } else if (reached(flat, at)) {
            // droppers release on every point; everything that does not dive comes home after the last one
            if (t.dropper() && at.y != Orders.GROUND) d.dropOn(level, at);
            lastDist = Double.MAX_VALUE;
            if (!last) leg++;
            else goHome();
            return;
        }
        if (t.quad) hover(level, at.x, height, at.z);
        else cruise(level, bearing(dx, dz), height);
    }

    private boolean reached(double flat, Vec3 at) {
        if (d.droneType().quad) return flat < (d.droneType().dropper() ? 1.2 : 3);
        double reach = Math.max(8, speed() * 3);
        if (!d.droneType().dropper() && leg + 1 < mission.points().size()) {
            BlockPos next = mission.points().get(leg + 1);
            double turn = Math.abs(Mth.wrapDegrees(bearing(next.getX() + 0.5 - at.x, next.getZ() + 0.5 - at.z)
                    - bearing(at.x - d.getX(), at.z - d.getZ())));
            reach = Math.max(reach, Math.min(2, Math.tan(Math.toRadians(Math.min(turn, 130) / 2))) * mission.radius());
        }
        boolean passed = flat > lastDist && flat < mission.radius() * 2 + reach;
        lastDist = flat;
        return flat < reach || passed;
    }

    private void orbit(ServerLevel level) {
        if (d.droneType().quad) hover(level, holdAt.x, holdAt.y, holdAt.z);
        else circle(level, holdAt.x, holdAt.y, holdAt.z);
    }

    private void circle(ServerLevel level, double x, double height, double z) {
        double dx = x - d.getX(), dz = z - d.getZ(), flat = Math.sqrt(dx * dx + dz * dz);
        double offset = Mth.clamp(90 - (flat - mission.radius()) / mission.radius() * 60, 20, 150);
        cruise(level, (float) (bearing(dx, dz) - offset), height);
    }

    private void dive(ServerLevel level) {
        Vec3 at = point(level, mission.points().get(leg));
        Vec3 to = at.add(0, 0.5, 0).subtract(d.position());
        double step = speed() * 1.3;
        if (to.length() <= step) {
            d.setPos(at.x, at.y + 1, at.z);
            d.detonate();
            return;
        }
        apply(level, to.normalize().scale(step), 0);
    }

    private void back(ServerLevel level) {
        double x = home.getX() + 0.5, z = home.getZ() + 0.5;
        double dx = x - d.getX(), dz = z - d.getZ(), flat = Math.sqrt(dx * dx + dz * dz);
        double height = baseY + mission.homeAlt();
        if (flat < (d.droneType().quad ? 1.5 : mission.radius() + 6)) {
            if (d.droneType().landing() == DroneType.Landing.NONE) {
                phase = Phase.HOLD;
                holdAt = new Vec3(x, height, z);
                return;
            }
            phase = Phase.LAND;
            return;
        }
        if (d.droneType().quad) {
            if (d.getY() < height - 6 && flat > 8) apply(level, new Vec3(0, 0.5, 0), 0);
            else hover(level, x, height, z);
        } else {
            cruise(level, bearing(dx, dz), height);
        }
    }

    private void land(ServerLevel level) {
        double h = d.heightAboveGround(128);
        if (d.grounded()) {
            d.touchDown(level);
            return;
        }
        double x = landStraight ? holdAt.x : home.getX() + 0.5, z = landStraight ? holdAt.z : home.getZ() + 0.5;
        if (d.droneType().quad) {
            double down = Math.min(h, Mth.clamp(h * 0.08, 0.1, 0.6));
            apply(level, new Vec3(Mth.clamp((x - d.getX()) * 0.1, -0.3, 0.3), -down,
                    Mth.clamp((z - d.getZ()) * 0.1, -0.3, 0.3)), 0);
            return;
        }
        if (d.droneType().landing() == DroneType.Landing.PARACHUTE) {
            if (!d.chute()) {
                d.setChute(true);
                level.playSound(null, d.blockPosition(), AirWar.SND_CHUTE.get(), net.minecraft.sounds.SoundSource.NEUTRAL, 4f, 1f);
            }
            Vec3 drift = d.getDeltaMovement();
            Vec3 v = new Vec3(drift.x * 0.93, -Math.min(h, 0.2), drift.z * 0.93);
            d.setXRot(d.getXRot() * 0.85f);
            d.setAutoRoll(0);
            d.setDeltaMovement(v);
            d.move(MoverType.SELF, v);
            if (d.horizontalCollision) d.setDeltaMovement(0, v.y, 0);
            return;
        }
        double forward = Mth.clamp(h * 0.05 + 0.2, 0.2, speed() * 0.6);
        double down = Math.min(h, Mth.clamp(h * 0.05, 0.1, 0.4));
        float yaw = d.getYRot();
        float roll = 0;
        if (!landStraight && h > 6) {
            double dx = x - d.getX(), dz = z - d.getZ(), flat = Math.sqrt(dx * dx + dz * dz);
            float want = (float) (bearing(dx, dz) - Mth.clamp(90 - (flat - mission.radius()) * 3, 20, 150));
            float max = (float) Math.toDegrees(forward / mission.radius()) * 1.5f;
            float turn = Mth.clamp(Mth.wrapDegrees(want - yaw), -max, max);
            yaw += turn;
            roll = Mth.clamp(turn * 8, -30, 30);
        }
        d.setYRot(yaw);
        d.setXRot(h < 3 ? -5 : 6);
        Vec3 v = new Vec3(-Math.sin(yaw * Mth.DEG_TO_RAD) * forward, -down, Math.cos(yaw * Mth.DEG_TO_RAD) * forward);
        d.setAutoRoll(roll);
        d.setDeltaMovement(v);
        Vec3 from = d.position();
        d.move(MoverType.SELF, v);
        if (d.horizontalCollision) {
            if (h > 4 && d.hardImpact(v, from)) d.detonate();
            else d.touchDown(level);
        }
    }

    private void hover(ServerLevel level, double x, double y, double z) {
        double dx = x - d.getX(), dz = z - d.getZ(), flat = Math.sqrt(dx * dx + dz * dz);
        y = Math.min(Math.max(y, terrain(level, dx, dz)), level.getMaxBuildHeight() - 6);
        double go = Math.min(speed(), flat * 0.12);
        double vy = Mth.clamp((y - d.getY()) * 0.12, -0.45, 0.55);
        if (y - d.getY() > 6) go *= 0.25;
        Vec3 v = flat < 0.05 ? new Vec3(0, vy, 0) : new Vec3(dx / flat * go, vy, dz / flat * go);
        if (flat > 2) d.setYRot(d.getYRot() + Mth.clamp(Mth.wrapDegrees(bearing(dx, dz) - d.getYRot()), -9, 9));
        d.setXRot((float) (go / Math.max(0.01, speed()) * 12));
        apply(level, v, Float.NaN);
    }

    private void cruise(ServerLevel level, float want, double height) {
        double speed = speed();
        float max = (float) Math.min(d.droneType().turnRate / 20.0 * 1.2, Math.toDegrees(speed / mission.radius()));
        float turn = Mth.clamp(Mth.wrapDegrees(want - d.getYRot()), -max, max);
        float yaw = d.getYRot() + turn;
        double ahead = terrain(level, -Mth.sin(yaw * Mth.DEG_TO_RAD), Mth.cos(yaw * Mth.DEG_TO_RAD));
        height = Math.min(Math.max(height, ahead), level.getMaxBuildHeight() - 6);
        float pitch = Mth.clamp((float) (d.getY() - height) * 2.5f, -30, 28);
        pitch = d.getXRot() + Mth.clamp(pitch - d.getXRot(), -4, 4);
        double cos = Math.cos(pitch * Mth.DEG_TO_RAD);
        Vec3 v = new Vec3(-Math.sin(yaw * Mth.DEG_TO_RAD) * cos, -Math.sin(pitch * Mth.DEG_TO_RAD),
                Math.cos(yaw * Mth.DEG_TO_RAD) * cos).scale(speed);
        d.setYRot(yaw);
        d.setXRot(pitch);
        apply(level, v, max < 0.01f ? 0 : turn / max * 32);
    }

    private double terrain(ServerLevel level, double dx, double dz) {
        double len = Math.sqrt(dx * dx + dz * dz), top = level.getMinBuildHeight();
        if (len < 1e-3) return top;
        for (int s = 8; s <= 40; s += 8) {
            int x = Mth.floor(d.getX() + dx / len * s), z = Mth.floor(d.getZ() + dz / len * s);
            if (level.hasChunk(x >> 4, z >> 4)) top = Math.max(top, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) + 8);
        }
        return top;
    }

    private void apply(ServerLevel level, Vec3 v, float roll) {
        if (phase == Phase.DIVE) {
            d.setYRot(bearing(v.x, v.z));
            d.setXRot((float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
        }
        d.setAutoRoll(Float.isNaN(roll) ? 0 : roll);
        d.setDeltaMovement(v);
        Vec3 from = d.position();
        d.move(MoverType.SELF, v);
        if (d.caughtByNet(from, d.position())) return;
        if ((age > 20 || phase == Phase.DIVE) && (d.horizontalCollision || d.verticalCollision && phase != Phase.TAKEOFF)
                && d.hardImpact(v, from)) d.detonate();
    }

    private static float bearing(double dx, double dz) {
        return (float) Math.toDegrees(Math.atan2(-dx, dz));
    }
}
