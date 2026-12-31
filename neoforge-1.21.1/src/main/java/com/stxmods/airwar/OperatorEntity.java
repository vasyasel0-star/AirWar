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
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER, Optional.empty());
    }

    public UUID owner() { return entityData.get(OWNER).orElse(null); }

    void setOwner(ServerPlayer p) {
        entityData.set(OWNER, Optional.of(p.getUUID()));
        setCustomName(p.getName());
        setCustomNameVisible(true);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack worn = p.getItemBySlot(slot);
            // a copied totem would save the stand-in without using up the real one
            if (!worn.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) setItemSlot(slot, worn.copy());
        }
        getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(p.getMaxHealth());
        setHealth(p.getHealth());
        mirrored = getHealth();
    }

    /** The health copied last; a drop below it means something wrote to the stand-in directly. */
    private float mirrored = -1;

    private final ItemStack[] equipment = new ItemStack[EquipmentSlot.values().length];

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
        ServerPlayer owner = level().isClientSide || owner() == null ? null
                : level().getServer().getPlayerList().getPlayer(owner());
        if (owner != null && !isRemoved() && Body.isBodyOf(owner, this) && !owner.isCreative()
                && mirrored >= 0 && getHealth() < mirrored - 0.01f) {
            // some mods lower health without calling hurt(): pass that on too
            owner.setHealth(getHealth());
            mirrored = getHealth();
            if (getHealth() <= 0) {
                die(damageSources().generic());
                return;
            }
        }
        super.tick();
        if (level().isClientSide || isRemoved()) return;
        ServerPlayer p = owner() == null ? null : level().getServer().getPlayerList().getPlayer(owner());
        if (p == null || !Body.isBodyOf(p, this)) {
            discard();
            return;
        }
        if (getHealth() != p.getHealth() && !isDeadOrDying()) setHealth(p.getHealth()); // hunger regen and potions
        mirrored = getHealth();
        if (tickCount % 20 == 0) {
            // monsters must see the operator here, not the invisible player up in the drone
            for (Monster m : level().getEntitiesOfClass(Monster.class, getBoundingBox().inflate(16))) {
                if (m.getTarget() == null && m.hasLineOfSight(this)) m.setTarget(this);
            }
        }
    }

    /** The stand-in takes the hits with the player's armour; the player's health follows. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || owner() == null) return false;
        ServerPlayer p = level().getServer().getPlayerList().getPlayer(owner());
        if (p == null || !Body.isBodyOf(p, this) || p.isCreative() || p.isSpectator()) return false;
        boolean hurt = super.hurt(source, amount);
        if (hurt && !isDeadOrDying()) {
            p.setHealth(getHealth());
            mirrored = getHealth();
            p.playNotifySound(net.minecraft.sounds.SoundEvents.PLAYER_HURT, net.minecraft.sounds.SoundSource.PLAYERS, 1f, 1f);
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("msg.airwar.body_hurt",
                    (int) Math.ceil(getHealth())), true);
        }
        return hurt;
    }

    /** The body was killed: the player returns to it and dies there, so his things drop on the spot. */
    @Override
    public void die(DamageSource source) {
        if (level().isClientSide || owner() == null) return;
        ServerPlayer p = level().getServer().getPlayerList().getPlayer(owner());
        if (p == null || !Body.isBodyOf(p, this)) return;
        Body.exit(p);
        p.hurt(source, Float.MAX_VALUE);
        if (p.isAlive() && p.getHealth() > 1.5f) p.kill(); // a totem leaves half a heart and counts
    }
}
