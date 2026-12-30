package com.stxmods.airwar.block;

import com.stxmods.airwar.AirWar;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The assembly bench: a 5x5 grid and one output. */
public class BenchMenu extends AbstractContainerMenu {
    public static final int CELLS = BenchRecipes.SIDE * BenchRecipes.SIDE, RESULT = CELLS;
    public static final int GRID_X = 117, GRID_Y = 19, RESULT_X = 240, RESULT_Y = 55, INV_X = 117, INV_Y = 118;
    private static final int INV_START = CELLS + 1, INV_END = INV_START + 36;

    private final SimpleContainer grid = new SimpleContainer(CELLS);
    private final ResultContainer result = new ResultContainer();
    private final ContainerLevelAccess access;

    public BenchMenu(int id, Inventory inventory) { this(id, inventory, ContainerLevelAccess.NULL); }

    public BenchMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(AirWar.BENCH_MENU.get(), id);
        this.access = access;
        grid.addListener(this::slotsChanged);
        for (int i = 0; i < CELLS; i++) {
            addSlot(new Slot(grid, i, GRID_X + i % 5 * 18, GRID_Y + i / 5 * 18));
        }
        addSlot(new Slot(result, 0, RESULT_X, RESULT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }

            @Override
            public void onTake(Player player, ItemStack stack) {
                for (int i = 0; i < CELLS; i++) grid.removeItem(i, 1);
                super.onTake(player, stack);
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, 9 + row * 9 + col, INV_X + col * 18, INV_Y + row * 18));
        }
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, INV_X + col * 18, INV_Y + 58));
    }

    @Override
    public void slotsChanged(Container container) {
        result.setItem(0, BenchRecipes.match(grid));
        broadcastChanges();
    }

    /** A click in the recipe list: lay that recipe out from the player's inventory. */
    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (index < 0 || index >= BenchRecipes.all().size()) return false;
        if (player.level().isClientSide) return true;
        BenchRecipes.Recipe r = BenchRecipes.all().get(index);
        clearContainer(player, grid);
        int ox = (BenchRecipes.SIDE - r.width()) / 2, oy = (BenchRecipes.SIDE - r.height()) / 2;
        boolean missing = false;
        for (int y = 0; y < r.height(); y++) {
            for (int x = 0; x < r.width(); x++) {
                if (r.at(x, y) == null) continue;
                int from = player.getInventory().findSlotMatchingItem(new ItemStack(r.at(x, y)));
                if (from < 0) missing = true;
                else grid.setItem((oy + y) * BenchRecipes.SIDE + ox + x, player.getInventory().removeItem(from, 1));
            }
        }
        if (missing) player.displayClientMessage(Component.translatable("msg.airwar.bench.missing"), true);
        slotsChanged(grid);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), copy = stack.copy();
        if (index == RESULT) {
            if (!moveItemStackTo(stack, INV_START, INV_END, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, copy);
        } else if (index < CELLS) {
            if (!moveItemStackTo(stack, INV_START, INV_END, false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, CELLS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        if (index == RESULT && !stack.isEmpty()) player.drop(stack, false);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) { return stillValid(access, player, AirWar.BENCH.get()); }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, grid));
    }
}
