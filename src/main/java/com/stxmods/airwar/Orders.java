package com.stxmods.airwar;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Server side of the tablet and the target designator. */
public final class Orders {
    public static final int SAVE = 0, LAUNCH = 1, CONTROL = 2, CANCEL = 3;
    /** Target height that means "whatever the ground is there". */
    public static final int GROUND = -1000;

    public static DroneEntity linked(ServerPlayer p, ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.hasUUID(RemoteItem.KEY)) return null;
        if (p.serverLevel().getEntity(tag.getUUID(RemoteItem.KEY)) instanceof DroneEntity d && d.isAlive()) return d;
        if (tag.contains("Last")) {
            // the drone is far away: load its chunk, the next click will find it
            ChunkPos chunk = new ChunkPos(BlockPos.of(tag.getLong("Last")));
            p.serverLevel().getChunkSource().addRegionTicket(TICKET, chunk, 2, chunk);
        }
        return null;
    }

    private static final TicketType<ChunkPos> TICKET = TicketType.create("airwar_find", Comparator.comparingLong(ChunkPos::toLong), 200);

    /** Writes the drone's position into the remotes linked to it. */
    static void remember(ServerPlayer p, DroneEntity d) {
        for (ItemStack s : p.getInventory().items) mark(s, d);
        for (ItemStack s : p.getInventory().offhand) mark(s, d);
    }

    private static void mark(ItemStack s, DroneEntity d) {
        CompoundTag tag = s.getTag();
        if (tag != null && tag.hasUUID(RemoteItem.KEY) && tag.getUUID(RemoteItem.KEY).equals(d.getUUID())) {
            tag.putLong("Last", d.blockPosition().asLong());
        }
    }

    public static void saveTarget(ItemStack stack, BlockPos pos) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putLong("Target", pos.asLong());
        ListTag old = tag.getList("History", Tag.TAG_LONG);
        ListTag list = new ListTag();
        list.add(LongTag.valueOf(pos.asLong()));
        for (Tag t : old) {
            if (list.size() < 6 && ((LongTag) t).getAsLong() != pos.asLong()) list.add(t);
        }
        tag.put("History", list);
    }

    public static void open(ServerPlayer p, InteractionHand hand, boolean designator, BlockPos aimed) {
        ItemStack stack = p.getItemInHand(hand);
        CompoundTag tag = stack.getOrCreateTag();
        DroneEntity d = linked(p, stack);
        List<BlockPos> history = new ArrayList<>();
        for (Tag t : tag.getList("History", Tag.TAG_LONG)) history.add(BlockPos.of(((LongTag) t).getAsLong()));
        BlockPos target = aimed != null ? aimed : tag.contains("Target") ? BlockPos.of(tag.getLong("Target")) : null;
        Net.toPlayer(p, new Net.Open(designator, hand == InteractionHand.OFF_HAND, d != null,
                d == null ? 0 : d.droneType().ordinal(), d == null ? 0 : d.getX(), d == null ? 0 : d.getZ(), target, history));
    }

    static void handle(ServerPlayer p, Net.Order m) {
        if (p == null) return;
        ItemStack stack = p.getItemInHand(m.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!stack.is(AirWar.REMOTE.get()) && !stack.is(AirWar.DESIGNATOR.get())) return;
        BlockPos pos = m.pos();
        if (pos != null && !p.level().getWorldBorder().isWithinBounds(pos)) return;
        if (pos != null && (m.action() == SAVE || m.action() == LAUNCH)) saveTarget(stack, pos);
        if (m.action() == SAVE) return;
        DroneEntity d = linked(p, stack);
        if (d == null) {
            p.displayClientMessage(Component.translatable("msg.airwar.no_signal"), true);
            return;
        }
        if (d.isPiloted() && !d.isPilot(p) && d.isManual()) {
            p.displayClientMessage(Component.translatable("msg.airwar.busy"), true);
        } else if (m.action() == LAUNCH && pos != null) {
            d.startAuto(p, pos);
        } else if (m.action() == CANCEL) {
            d.cancelAuto();
        } else if (m.action() == CONTROL && stack.is(AirWar.REMOTE.get())) {
            d.startPilot(p);
        }
    }
}
