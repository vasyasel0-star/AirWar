package com.stxmods.airwar;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** The operator's body while he is in the drone camera. Any damage to it goes to the player. */
public class OperatorEntity extends LivingEntity {
    private static final EntityDataAccessor<Optional<UUID>> OWNER =
            SynchedEntityData.defineId(OperatorEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    public OperatorEntity(EntityType<? extends OperatorEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return LivingEntity.createLivingAttributes();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(OWNER, Optional.empty());
    }

    public UUID owner() { return entityData.get(OWNER).orElse(null); }

    void setOwner(ServerPlayer p) {
        entityData.set(OWNER, Optional.of(p.getUUID()));
        setCustomName(p.getName());
        setCustomNameVisible(true);
        for (EquipmentSlot slot : EquipmentSlot.values()) setItemSlot(slot, p.getItemBySlot(slot).copy());
    }

    private final ItemStack[] equipment = new ItemStack[6];

    @Override
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        ItemStack s = equipment == null ? null : equipment[slot.ordinal()];
        return s == null ? ItemStack.EMPTY : s;
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) { equipment[slot.ordinal()] = stack; }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return List.of(getItemBySlot(EquipmentSlot.FEET), getItemBySlot(EquipmentSlot.LEGS),
                getItemBySlot(EquipmentSlot.CHEST), getItemBySlot(EquipmentSlot.HEAD));
    }

    @Override
    public HumanoidArm getMainArm() { return HumanoidArm.RIGHT; }

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || isRemoved()) return;
        ServerPlayer p = owner() == null ? null : level().getServer().getPlayerList().getPlayer(owner());
        if (p == null || !Body.isBodyOf(p, this)) {
            discard();
        } else if (tickCount % 20 == 0) {
            // monsters must see the operator here, not the invisible player up in the drone
            for (Monster m : level().getEntitiesOfClass(Monster.class, getBoundingBox().inflate(16))) {
                if (m.getTarget() == null && m.hasLineOfSight(this)) m.setTarget(this);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || owner() == null) return false;
        ServerPlayer p = level().getServer().getPlayerList().getPlayer(owner());
        if (p == null || !Body.isBodyOf(p, this) || p.isCreative()) return false;
        Body.exit(p); // back into the body first, so that death drops everything here
        return p.hurt(source, amount);
    }
}
