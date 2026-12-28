package com.stxmods.airwar.block;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** What the workbench can build. The same list is used by the screen and by the server. */
public final class BenchRecipes {
    public record Recipe(ItemStack result, List<ItemStack> cost) {}

    private static List<Recipe> list;

    public static List<Recipe> all() {
        if (list == null) list = build();
        return list;
    }

    private static Recipe of(Item result, int count, Object... cost) {
        List<ItemStack> need = new ArrayList<>();
        for (int i = 0; i < cost.length; i += 2) need.add(new ItemStack((Item) cost[i], (Integer) cost[i + 1]));
        return new Recipe(new ItemStack(result, count), need);
    }

    private static List<Recipe> build() {
        List<Recipe> r = new ArrayList<>();
        r.add(of(AirWar.REMOTE.get(), 1, Items.IRON_INGOT, 4, Items.REDSTONE, 4, Items.GLASS_PANE, 1));
        r.add(of(AirWar.FUEL.get(), 2, Items.IRON_INGOT, 1, Items.COAL, 3));
        r.add(of(AirWar.CHUIKA.get(), 1, Items.IRON_INGOT, 3, Items.REDSTONE, 3, Items.COPPER_INGOT, 2));
        r.add(of(AirWar.DESIGNATOR.get(), 1, Items.IRON_INGOT, 3, Items.REDSTONE, 2, Items.GLASS, 2));
        r.add(of(AirWar.DRONE_NET_WALL_ITEM.get(), 8, Items.STRING, 8, Items.IRON_NUGGET, 1));
        r.add(of(AirWar.DRONE_NET_ITEM.get(), 8, Items.STRING, 8, Items.IRON_NUGGET, 2));
        r.add(of(AirWar.RADAR_ITEM.get(), 1, Items.IRON_INGOT, 8, Items.REDSTONE, 6, Items.GOLD_INGOT, 2));
        r.add(of(AirWar.SIGNAL_JAMMER_ITEM.get(), 1, Items.IRON_INGOT, 6, Items.REDSTONE, 8, Items.COPPER_INGOT, 4));
        r.add(of(AirWar.LAUNCHER_ITEM.get(), 1, Items.IRON_INGOT, 8, Items.PISTON, 1));
        r.add(of(AirWar.HEAVY_ITEM.get(), 1, Items.IRON_INGOT, 16, Items.PISTON, 2));
        for (DroneType t : DroneType.values()) {
            int size = t.quad ? 1 : t.warhead >= 7 ? 3 : 2;
            List<Object> cost = new ArrayList<>(List.of(Items.IRON_INGOT, 3 * size, Items.REDSTONE, 2 * size, Items.COPPER_INGOT, 2 * size));
            if (t.warhead > 0) cost.addAll(List.of(Items.GUNPOWDER, Math.round(t.warhead)));
            else cost.addAll(List.of(Items.GLASS, 2));
            r.add(of(AirWar.DRONES.get(t).get(), 1, cost.toArray()));
        }
        return r;
    }

    public static int count(Inventory inv, Item item) {
        int n = 0;
        for (ItemStack s : inv.items) if (s.is(item)) n += s.getCount();
        return n;
    }

    public static void craft(ServerPlayer p, BlockPos bench, int index) {
        if (p == null || index < 0 || index >= all().size() || p.distanceToSqr(bench.getCenter()) > 64) return;
        if (!p.level().hasChunkAt(bench) || !(p.level().getBlockState(bench).getBlock() instanceof BenchBlock)) return;
        Recipe recipe = all().get(index);
        if (!p.isCreative()) {
            for (ItemStack need : recipe.cost()) {
                if (count(p.getInventory(), need.getItem()) < need.getCount()) {
                    p.displayClientMessage(Component.translatable("msg.airwar.bench.missing"), true);
                    return;
                }
            }
            for (ItemStack need : recipe.cost()) {
                int left = need.getCount();
                for (ItemStack s : p.getInventory().items) {
                    if (left > 0 && s.is(need.getItem())) {
                        int take = Math.min(left, s.getCount());
                        s.shrink(take);
                        left -= take;
                    }
                }
            }
        }
        ItemStack out = recipe.result().copy();
        if (!p.getInventory().add(out)) p.drop(out, false);
        p.level().playSound(null, bench, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5f, 1.4f);
    }
}
