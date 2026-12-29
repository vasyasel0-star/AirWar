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
    protected Item getDefaultItem() { return Items.FIRE_CHARGE; }

    @Override
    protected boolean canHitEntity(Entity e) {
        return !(e instanceof DroneEntity) && super.canHitEntity(e);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide) {
            level().explode(this, getX(), getY(), getZ(), power, Level.ExplosionInteraction.TNT);
            discard();
        }
    }
}
