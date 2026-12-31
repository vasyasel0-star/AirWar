package com.stxmods.airwar;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * What bullets and clicks hit: a box the size of the model. The drone's own box stays small,
 * so that it still flies through narrow gaps. Bullets of other mods (TACZ, SuperbWarfare)
 * search the world for entity boxes and pass the damage on through this one.
 */
public class DroneHitPart extends PartEntity<DroneEntity> {
    DroneHitPart(DroneEntity drone) {
        super(drone);
        refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        DroneEntity d = getParent();
        if (d == null) return super.getDimensions(pose);
        DroneType t = d.droneType();
        return EntityDimensions.fixed(t.hitWidth(), t.hitHeight());
    }

    @Override
    public boolean isPickable() { return getParent().isAlive(); }

    @Override
    public boolean isAlive() { return getParent().isAlive(); }

    @Override
    public boolean hurt(DamageSource source, float amount) { return getParent().hurt(source, amount); }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) { return getParent().interact(player, hand); }

    @Override
    public boolean is(Entity other) { return this == other || getParent() == other; }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public boolean shouldBeSaved() { return false; }
}
