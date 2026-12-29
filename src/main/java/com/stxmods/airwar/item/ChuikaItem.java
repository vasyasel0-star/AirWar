package com.stxmods.airwar.item;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.*;

/**
 * "Chuika" handheld drone detector.
 * - Passively alerts with a chime when a new flying drone enters a 200m radius.
 * - Right-click performs an active scan reporting nearest drone type, distance, and direction.
 */
public class ChuikaItem extends Item {
    public static final double RANGE = 200.0;
    private static final Map<UUID, Set<UUID>> SEEN = new WeakHashMap<>();

    public ChuikaItem(Properties props) {
        super(props);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 20 != 0) return;

        AABB box = new AABB(sp.blockPosition()).inflate(RANGE);
        List<DroneEntity> nearby = level.getEntitiesOfClass(DroneEntity.class, box,
                d -> d.isAlive() && (d.isPiloted() || d.getDeltaMovement().horizontalDistanceSqr() > 0.02));

        Set<UUID> prev = SEEN.computeIfAbsent(sp.getUUID(), k -> new HashSet<>());
        Set<UUID> now = new HashSet<>();
        boolean isNew = false;
        DroneEntity closest = null;
        double bestDistSq = Double.MAX_VALUE;
        for (DroneEntity d : nearby) {
            now.add(d.getUUID());
            if (!prev.contains(d.getUUID()) && !d.ownedBy(sp.getUUID())) isNew = true;
            double ds = d.distanceToSqr(sp);
            if (ds < bestDistSq) {
                bestDistSq = ds;
                closest = d;
            }
        }
        prev.clear();
        prev.addAll(now);

        if (isNew && closest != null) {
            int dist = (int) Math.sqrt(bestDistSq);
            sp.playNotifySound(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0f, 1.45f);
            sp.displayClientMessage(Component.translatable("item.airwar.chuika.alert",
                    Component.translatable("item.airwar." + closest.droneType().id), dist), true);
        }
    }

    /** Set by the client. */
    public static Runnable clientOpener = () -> {};

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) clientOpener.run();
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
