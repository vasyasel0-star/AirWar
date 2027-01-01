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
@net.neoforged.fml.common.EventBusSubscriber(modid = AirWar.ID)
public final class Orders {
    public static final int SAVE = 0, LAUNCH = 1, CONTROL = 2, CANCEL = 3, NEXT = 4, LAND = 5, SELECT = 6, HOME = 7, HOME_SELECTED = 8;
    /** Target height that means "whatever the ground is there". */
    public static final int GROUND = -1000;

    public static DroneEntity linked(ServerPlayer p, ItemStack stack) {
        CompoundTag tag = Data.get(stack);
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

    private static final String LIST = "Drones";
    private static final int MAX_LINKED = 8;

    /** Adds the drone to the remote's list and selects it. */
    static void link(ItemStack stack, DroneEntity d) {
        CompoundTag tag = Data.orNew(stack);
        ListTag list = tag.getList(LIST, Tag.TAG_COMPOUND);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.getCompound(i).getUUID("Id").equals(d.getUUID())) list.remove(i);
        }
        while (list.size() >= MAX_LINKED) list.remove(0);
        CompoundTag entry = new CompoundTag();
        entry.putUUID("Id", d.getUUID());
        entry.putString("Kind", d.droneType().id);
        entry.putLong("Last", d.blockPosition().asLong());
        list.add(entry);
        tag.put(LIST, list);
        tag.putUUID(RemoteItem.KEY, d.getUUID());
        tag.putLong("Last", d.blockPosition().asLong());
        Data.set(stack, tag);
    }

    /** Removes a destroyed or picked up drone from the player's remotes. */
    static void forget(ServerPlayer p, DroneEntity d) {
        for (ItemStack s : p.getInventory().items) unlink(s, d);
        for (ItemStack s : p.getInventory().offhand) unlink(s, d);
    }

    private static void unlink(ItemStack s, DroneEntity d) {
        CompoundTag tag = Data.get(s);
        if (tag == null) return;
        ListTag list = tag.getList(LIST, Tag.TAG_COMPOUND);
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.getCompound(i).getUUID("Id").equals(d.getUUID())) list.remove(i);
        }
        if (tag.hasUUID(RemoteItem.KEY) && tag.getUUID(RemoteItem.KEY).equals(d.getUUID())) {
            tag.remove(RemoteItem.KEY);
            tag.remove("Last");
        }
        Data.set(s, tag);
    }

    private static void next(ServerPlayer p, ItemStack stack) {
        CompoundTag tag = Data.orNew(stack);
        ListTag list = tag.getList(LIST, Tag.TAG_COMPOUND);
        if (list.isEmpty()) {
            p.displayClientMessage(Component.translatable("msg.airwar.no_signal"), true);
            return;
        }
        int index = -1;
        for (int i = 0; i < list.size(); i++) {
            if (tag.hasUUID(RemoteItem.KEY) && list.getCompound(i).getUUID("Id").equals(tag.getUUID(RemoteItem.KEY))) index = i;
        }
        index = (index + 1) % list.size();
        CompoundTag entry = list.getCompound(index);
        tag.putUUID(RemoteItem.KEY, entry.getUUID("Id"));
        tag.putLong("Last", entry.getLong("Last"));
        Data.set(stack, tag);
        DroneEntity d = linked(p, stack);
        BlockPos at = d != null ? d.blockPosition() : BlockPos.of(entry.getLong("Last"));
        int dist = (int) Math.sqrt(p.blockPosition().distSqr(at));
        p.displayClientMessage(Component.translatable(d != null ? "msg.airwar.selected" : "msg.airwar.selected_far",
                index + 1, list.size(), Component.translatable("item.airwar." + entry.getString("Kind")),
                dist, at.getX(), at.getY(), at.getZ()), true);
    }

    /** Right click with an empty remote: take the nearest free drone within 32 blocks. */
    static DroneEntity linkNearest(ServerPlayer p, ItemStack stack) {
        DroneEntity best = null;
        for (DroneEntity d : p.serverLevel().getEntitiesOfClass(DroneEntity.class, p.getBoundingBox().inflate(32),
                e -> e.isAlive() && !e.isPiloted() && e.mayLink(p.getUUID()))) {
            if (best == null || d.distanceToSqr(p) < best.distanceToSqr(p)) best = d;
        }
        if (best != null) {
            link(stack, best);
            p.displayClientMessage(Component.translatable("msg.airwar.linked",
                    Component.translatable("item.airwar." + best.droneType().id)), true);
        }
        return best;
    }

    /** Writes the drone's position into the remotes linked to it. */
    static void remember(ServerPlayer p, DroneEntity d) {
        for (ItemStack s : p.getInventory().items) mark(s, d);
        for (ItemStack s : p.getInventory().offhand) mark(s, d);
    }

    private static void mark(ItemStack s, DroneEntity d) {
        CompoundTag tag = Data.get(s);
        if (tag != null && tag.hasUUID(RemoteItem.KEY) && tag.getUUID(RemoteItem.KEY).equals(d.getUUID())) {
            tag.putLong("Last", d.blockPosition().asLong());
        }
        if (tag != null) {
            for (Tag t : tag.getList(LIST, Tag.TAG_COMPOUND)) {
                CompoundTag entry = (CompoundTag) t;
                if (entry.getUUID("Id").equals(d.getUUID())) entry.putLong("Last", d.blockPosition().asLong());
            }
            Data.set(s, tag);
        }
    }

    public static void saveTarget(ItemStack stack, BlockPos pos) {
        CompoundTag tag = Data.orNew(stack);
        tag.putLong("Target", pos.asLong());
        ListTag old = tag.getList("History", Tag.TAG_LONG);
        ListTag list = new ListTag();
        list.add(LongTag.valueOf(pos.asLong()));
        for (Tag t : old) {
            if (list.size() < 6 && ((LongTag) t).getAsLong() != pos.asLong()) list.add(t);
        }
        tag.put("History", list);
        Data.set(stack, tag);
    }

    public static void open(ServerPlayer p, InteractionHand hand, boolean designator, BlockPos aimed) {
        ItemStack stack = p.getItemInHand(hand);
        CompoundTag tag = Data.orNew(stack);
        DroneEntity d = linked(p, stack);
        List<BlockPos> history = new ArrayList<>();
        for (Tag t : tag.getList("History", Tag.TAG_LONG)) history.add(BlockPos.of(((LongTag) t).getAsLong()));
        BlockPos target = aimed != null ? aimed : tag.contains("Target") ? BlockPos.of(tag.getLong("Target")) : null;
        Net.toPlayer(p, new Net.Open(designator, hand == InteractionHand.OFF_HAND, d != null,
                d == null ? 0 : d.droneType().ordinal(), d == null ? 0 : d.getX(), d == null ? 0 : d.getZ(), target, history,
                Mission.load(tag.getCompound("Mission")), d == null ? null : d.home() == null ? d.blockPosition() : d.home(),
                d == null ? 0 : d.fuel()));
    }

    static void picker(ServerPlayer p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        List<Net.Entry> out = new ArrayList<>();
        for (Tag t : Data.orNew(stack).getList(LIST, Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) t;
            BlockPos at = BlockPos.of(entry.getLong("Last"));
            int state = 2;
            if (p.serverLevel().getEntity(entry.getUUID("Id")) instanceof DroneEntity d && d.isAlive()) {
                at = d.blockPosition();
                state = d.grounded() ? 0 : 1;
            }
            out.add(new Net.Entry(entry.getString("Kind"), state, (int) Math.sqrt(p.blockPosition().distSqr(at))));
        }
        Net.toPlayer(p, new Net.Picker(hand == InteractionHand.OFF_HAND, out));
    }

    private static boolean select(ItemStack stack, int index) {
        CompoundTag tag = Data.orNew(stack);
        ListTag list = tag.getList(LIST, Tag.TAG_COMPOUND);
        if (index < 0 || index >= list.size()) return false;
        tag.putUUID(RemoteItem.KEY, list.getCompound(index).getUUID("Id"));
        tag.putLong("Last", list.getCompound(index).getLong("Last"));
        Data.set(stack, tag);
        return true;
    }

    static void mission(ServerPlayer p, Net.Plan m) {
        if (p == null) return;
        ItemStack stack = p.getItemInHand(m.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!stack.is(AirWar.REMOTE.get())) return;
        for (BlockPos pos : m.mission().points()) if (!p.level().getWorldBorder().isWithinBounds(pos)) return;
        CompoundTag data = Data.orNew(stack);
        data.put("Mission", m.mission().save());
        Data.set(stack, data);
        if (!m.start()) return;
        DroneEntity d = linked(p, stack);
        if (d == null) p.displayClientMessage(Component.translatable("msg.airwar.no_signal"), true);
        else if (d.isManual() && !d.isPilot(p)) p.displayClientMessage(Component.translatable("msg.airwar.busy"), true);
        else d.startMission(p, m.mission());
    }

    private record Waiting(Net.Order order, long until) {}
    private static final java.util.Map<java.util.UUID, Waiting> WAITING = new java.util.HashMap<>();

    /** An order still waiting for a far drone must not carry over to the next world. */
    @net.neoforged.bus.api.SubscribeEvent
    public static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) {
        WAITING.remove(e.getEntity().getUUID());
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void retry(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Waiting w = WAITING.get(p.getUUID());
        if (w == null || p.tickCount % 5 != 0) return;
        ItemStack stack = p.getItemInHand(w.order().offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (p.level().getGameTime() > w.until()) {
            WAITING.remove(p.getUUID());
            p.displayClientMessage(Component.translatable("msg.airwar.no_signal"), true);
        } else if (stack.is(AirWar.REMOTE.get()) && linked(p, stack) != null) {
            WAITING.remove(p.getUUID());
            handle(p, w.order());
        }
    }

    static void handle(ServerPlayer p, Net.Order m) {
        if (p == null) return;
        ItemStack stack = p.getItemInHand(m.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!stack.is(AirWar.REMOTE.get()) && !stack.is(AirWar.DESIGNATOR.get())) return;
        if (m.action() == NEXT) {
            if (stack.is(AirWar.REMOTE.get())) next(p, stack);
            return;
        }
        BlockPos pos = m.pos();
        if ((m.action() == SELECT || m.action() == HOME) && stack.is(AirWar.REMOTE.get())) {
            if (pos == null || !select(stack, pos.getX())) return;
            InteractionHand hand = m.offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            DroneEntity d = linked(p, stack);
            if (d == null) {
                WAITING.put(p.getUUID(), new Waiting(m, p.level().getGameTime() + 100));
                p.displayClientMessage(Component.translatable("msg.airwar.searching"), true);
            } else if (m.action() == SELECT) open(p, hand, false, null);
            else if (d.isManual() && !d.isPilot(p)) p.displayClientMessage(Component.translatable("msg.airwar.busy"), true);
            else d.returnHome(p);
            return;
        }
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
            d.startMission(p, Mission.defaults(List.of(pos)));
        } else if (m.action() == HOME_SELECTED) {
            d.returnHome(p);
        } else if (m.action() == LAND) {
            d.startLanding(p);
        } else if (m.action() == CANCEL) {
            d.cancelAuto(p);
        } else if (m.action() == CONTROL && stack.is(AirWar.REMOTE.get())) {
            d.startPilot(p);
        }
    }
}
