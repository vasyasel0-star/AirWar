package com.stxmods.airwar;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** Grenade dropped by a drone, explodes on impact. */
public class GrenadeEntity extends ThrowableItemProjectile {
    public float power = 2.5f;

    public GrenadeEntity(EntityType<? extends GrenadeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item getDefaultItem() { return Items.GUNPOWDER; }

    @Override
    protected boolean canHitEntity(Entity e) {
        return !(e instanceof DroneEntity || e instanceof DroneHitPart) && super.canHitEntity(e);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide) {
            if (level() instanceof net.minecraft.server.level.ServerLevel server) { // flash, fireball and smoke
                Net.toNear(server, getX(), getY(), getZ(), new Net.Boom(getX(), getY(), getZ(), Math.max(power, 6f), -1, 0, 0, 0, false));
                server.playSound(null, getX(), getY(), getZ(), AirWar.SND_BOOM.get(), net.minecraft.sounds.SoundSource.BLOCKS, 8f, 1f);
            }
            level().explode(this, getX(), getY(), getZ(), power, Level.ExplosionInteraction.TNT);
            if (level() instanceof net.minecraft.server.level.ServerLevel server) {
                com.stxmods.airwar.compat.SbwCompat.damageVehicles(server, position(), power, this);
            }
            discard();
        }
    }
}
