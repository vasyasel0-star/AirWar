package com.stxmods.airwar.client;

import com.stxmods.airwar.block.BenchMenu;
import com.stxmods.airwar.block.BenchRecipes;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Recipe list on the left (click lays it out), the 5x5 grid, the output and the inventory. */
final class BenchScreen extends AbstractContainerScreen<BenchMenu> {
    private static final int ROWS = 8;
    private static int page, selected = -1;

    BenchScreen(BenchMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 286;
        imageHeight = 200;
    }

    @Override
    protected void init() {
        super.init();
        int count = BenchRecipes.all().size(), pages = (count + ROWS - 1) / ROWS;
        page = Math.floorMod(page, pages);
        for (int row = 0; row < ROWS && page * ROWS + row < count; row++) {
            int index = page * ROWS + row;
            Component name = BenchRecipes.all().get(index).result().getHoverName();
            addRenderableWidget(Button.builder(name, b -> {
                selected = index;
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, index);
            }).bounds(leftPos + 6, topPos + 18 + row * 19, 104, 18).build());
        }
        addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1)).bounds(leftPos + 6, topPos + 176, 30, 18).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1)).bounds(leftPos + 80, topPos + 176, 30, 18).build());
    }

    private void turn(int by) {
        page += by;
        rebuildWidgets();
    }

    /** The ingredient the chosen recipe wants in this cell, for empty cells. */
    private Item ghost(int cell) {
        if (selected < 0 || selected >= BenchRecipes.all().size() || menu.getSlot(cell).hasItem()) return null;
        BenchRecipes.Recipe r = BenchRecipes.all().get(selected);
        int x = cell % 5 - (5 - r.width()) / 2, y = cell / 5 - (5 - r.height()) / 2;
        return x < 0 || y < 0 || x >= r.width() || y >= r.height() ? null : r.at(x, y);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xF014181D);
        for (var slot : menu.slots) {
            g.fill(leftPos + slot.x - 1, topPos + slot.y - 1, leftPos + slot.x + 17, topPos + slot.y + 17, 0xFF4A5058);
            g.fill(leftPos + slot.x, topPos + slot.y, leftPos + slot.x + 16, topPos + slot.y + 16, 0xFF22272E);
        }
        for (int i = 0; i < BenchMenu.CELLS; i++) {
            Item item = ghost(i);
            if (item == null) continue;
            int x = leftPos + menu.getSlot(i).x, y = topPos + menu.getSlot(i).y;
            g.renderFakeItem(new ItemStack(item), x, y);
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            g.fill(x, y, x + 16, y + 16, 0x9022272E);
            g.pose().popPose();
        }
        g.drawString(font, "=>", leftPos + 216, topPos + 59, Theme.tint(0xFF9AA7AE));
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 6, Theme.tint(0xFFFFFFFF));
        int pages = (BenchRecipes.all().size() + ROWS - 1) / ROWS;
        g.drawCenteredString(font, (page + 1) + "/" + pages, 58, 181, Theme.tint(0xFF9AA7AE));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
        for (int i = 0; i < BenchMenu.CELLS; i++) { // what belongs in an empty cell
            Item item = ghost(i);
            if (item != null && isHovering(menu.getSlot(i).x, menu.getSlot(i).y, 16, 16, mouseX, mouseY)) {
                g.renderTooltip(font, new ItemStack(item).getHoverName(), mouseX, mouseY);
            }
        }
    }
}
