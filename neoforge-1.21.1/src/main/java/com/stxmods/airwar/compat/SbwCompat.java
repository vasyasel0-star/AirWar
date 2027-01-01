package com.stxmods.airwar.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Method;

/**
 * SuperbWarfare armour soaks almost all of a normal explosion, so drone blasts damage its vehicles directly.
 * Reflection only: the mod works with or without SuperbWarfare.
 */
public final class SbwCompat {
    private static final String PACKAGE = "com.atsuishio.superbwarfare";
    /** Vehicle health taken per point of warhead power at the centre of the blast. */
    private static final float DAMAGE_PER_POWER = 60f;
    private static final float RADIUS_PER_POWER = 1.8f;

    private SbwCompat() {
    }

    public static void damageVehicles(ServerLevel level, Vec3 at, float power, Entity source) {
        if (power <= 0) return;
        double radius = Math.max(4.0, power * RADIUS_PER_POWER);
        AABB area = new AABB(at, at).inflate(radius);
        for (Entity e : level.getEntitiesOfClass(Entity.class, area, SbwCompat::isVehicle)) {
            AABB box = e.getBoundingBox();
            double dx = Math.max(Math.max(box.minX - at.x, 0), at.x - box.maxX);
            double dy = Math.max(Math.max(box.minY - at.y, 0), at.y - box.maxY);
            double dz = Math.max(Math.max(box.minZ - at.z, 0), at.z - box.maxZ);
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist > radius) continue;
            apply(level, e, (float) (power * DAMAGE_PER_POWER * (1.0 - 0.7 * dist / radius)), source);
        }
    }

    private static boolean isVehicle(Entity e) {
        if (!e.getClass().getName().startsWith(PACKAGE)) return false;
        for (Class<?> c = e.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getSimpleName().equals("VehicleEntity")) return true;
        }
        return false;
    }

    private static void apply(ServerLevel level, Entity vehicle, float damage, Entity source) {
        try {
            Method get = vehicle.getClass().getMethod("getHealth");
            float before = ((Number) get.invoke(vehicle)).floatValue();
            // goes through the vehicle's own handling first: attacker is remembered, hit effects play
            vehicle.hurt(level.damageSources().explosion(source, null), damage);
            if (!vehicle.isAlive()) return;
            float after = ((Number) get.invoke(vehicle)).floatValue();
            if (after > before - damage * 0.5f) { // armour took most of it
                after = before - damage;
                vehicle.getClass().getMethod("setHealth", float.class).invoke(vehicle, after);
            }
            if (before > 0 && after <= 0 && vehicle.isAlive()) {
                vehicle.getClass().getMethod("destroy").invoke(vehicle);
            }
        } catch (ReflectiveOperationException ex) {
            System.err.println("[AirWar] SuperbWarfare vehicle damage failed: " + ex);
        }
    }
}
