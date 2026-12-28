package com.stxmods.airwar.client;

import com.stxmods.airwar.Net;
import com.stxmods.airwar.block.BenchRecipes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Workbench: every recipe as an icon, the cost in the tooltip, click to build. */
final class BenchScreen extends Screen {
    private static final int COLS = 10, CELL = 22;
    private final BlockPos bench;
    private int left, top, rows;

    BenchScreen(BlockPos bench) {
        super(Component.translatable("block.airwar.assembly_bench"));
        this.bench = bench;
    }

    @Override
    protected void init() {
        rows = (BenchRecipes.all().size() + COLS - 1) / COLS;
        left = (width - COLS * CELL) / 2;
        top = Math.max(26, (height - rows * CELL) / 2);
    }

    private int at(double mx, double my) {
        if (mx < left || my < top || mx >= left + COLS * CELL) return -1;
        int i = (int) ((my - top) / CELL) * COLS + (int) ((mx - left) / CELL);
        return i < BenchRecipes.all().size() ? i : -1;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.fill(left - 8, top - 22, left + COLS * CELL + 8, top + rows * CELL + 8, 0xF016181D);
        g.fill(left - 8, top - 22, left + COLS * CELL + 8, top - 21, 0xFFFFFFFF);
        g.drawCenteredString(font, title, width / 2, top - 14, 0xFFF2F4F6);
        int hover = at(mx, my);
        for (int i = 0; i < BenchRecipes.all().size(); i++) {
            int x = left + i % COLS * CELL, y = top + i / COLS * CELL;
            g.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, i == hover ? 0xFF3A3E46 : 0xFF0C0E11);
            ItemStack out = BenchRecipes.all().get(i).result();
            g.renderItem(out, x + 3, y + 3);
            g.renderItemDecorations(font, out, x + 3, y + 3);
        }
        if (hover < 0) return;
        BenchRecipes.Recipe recipe = BenchRecipes.all().get(hover);
        List<Component> lines = new ArrayList<>();
        lines.add(recipe.result().getHoverName());
        for (ItemStack need : recipe.cost()) {
            int have = BenchRecipes.count(minecraft.player.getInventory(), need.getItem());
            boolean ok = minecraft.player.isCreative() || have >= need.getCount();
            lines.add(Component.literal(need.getCount() + " x ").append(need.getHoverName()).append("  (" + have + ")")
                    .withStyle(ok ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        g.renderComponentTooltip(font, lines, mx, my);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = at(mx, my);
        if (button == 0 && i >= 0) {
            Net.toServer(new Net.Craft(bench, i));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
