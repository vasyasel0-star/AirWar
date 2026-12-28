package com.stxmods.airwar.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.Net;
import com.stxmods.airwar.Orders;
import com.stxmods.airwar.client.ui.FlatButton;
import com.stxmods.airwar.client.ui.TabletMap;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.Map;

/** Map tablet: put a mark, send the drone there, or take the sticks. */
public class TabletScreen extends Screen {
    private static final int SIZE = 192;
    /** Terrain seen so far, so that it stays on the map after the chunk unloads. */
    private static final Map<Long, Integer> SEEN = new HashMap<>();
    private static ClientLevel seenLevel;

    private final Net.Open data;
    public int centerX, centerZ;
    public BlockPos marker;
    public boolean hasDrone;
    public double droneX, droneZ;
    private int scale = 2, age;
    private double dragged, restX, restZ;
    private int tab;
    private DynamicTexture texture;
    private ResourceLocation textureId;

    public TabletScreen(Net.Open data) {
        super(Component.translatable("screen.airwar.map.title"));
        this.data = data;
        this.marker = data.target();
        this.hasDrone = data.linked();
        this.droneX = data.droneX();
        this.droneZ = data.droneZ();
    }

    public int mapLeft() { return (width - SIZE) / 2 - 50; }
    public int mapTop() { return Math.max(56, (height - SIZE) / 2 - 8); }

    public BlockPos toWorld(int mx, int my) {
        int px = mx - mapLeft(), py = my - mapTop();
        if (px < 0 || py < 0 || px >= SIZE || py >= SIZE) return null;
        int x = centerX + (px - SIZE / 2) * scale, z = centerZ + (py - SIZE / 2) * scale;
        ClientLevel level = minecraft.level;
        int y = level.hasChunk(x >> 4, z >> 4) ? level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1 : Orders.GROUND;
        return new BlockPos(x, y, z);
    }

    @Override
    protected void init() {
        if (seenLevel != minecraft.level) {
            SEEN.clear();
            seenLevel = minecraft.level;
        }
        if (texture == null) {
            centerX = minecraft.player.getBlockX();
            centerZ = minecraft.player.getBlockZ();
            texture = new DynamicTexture(SIZE, SIZE, false);
            textureId = minecraft.getTextureManager().register("airwar_map", texture);
            redraw();
        }
        String[] tabs = {"screen.airwar.tab.map", "screen.airwar.tab.drone", "screen.airwar.tab.settings"};
        for (int i = 0; i < tabs.length; i++) {
            int n = i;
            button(mapLeft() + i * 102, 4, tabs[i], () -> {
                tab = n;
                rebuildWidgets();
            });
        }
        int x = mapLeft() + SIZE + 14, y = mapTop();
        if (tab == 1) {
            button(mapLeft(), y + 90, "screen.airwar.map.control", () -> order(Orders.CONTROL));
            button(mapLeft() + 104, y + 90, "screen.airwar.map.cancel", () -> order(Orders.CANCEL));
            return;
        }
        if (tab == 2) {
            button(x - 100, y + 10, "screen.airwar.minus", () -> change(-0.1f, 0));
            button(x + 4, y + 10, "screen.airwar.plus", () -> change(0.1f, 0));
            button(x - 100, y + 50, "screen.airwar.minus", () -> change(0, -5));
            button(x + 4, y + 50, "screen.airwar.plus", () -> change(0, 5));
            button(x - 100, y + 90, "screen.airwar.toggle", () -> {
                Settings.acroAssist = !Settings.acroAssist;
                Settings.save();
            });
            button(x - 100, y + 130, "screen.airwar.theme.next", () -> {
                Settings.hudTheme = (Settings.hudTheme + 1) & 3;
                Settings.save();
            });
            return;
        }
        button(x, y, "screen.airwar.map.launch", () -> order(Orders.LAUNCH));
        button(x, y + 24, "screen.airwar.map.control", () -> order(Orders.CONTROL));
        button(x, y + 48, "screen.airwar.map.cancel", () -> order(Orders.CANCEL));
        button(x, y + 72, "screen.airwar.map.save", () -> order(Orders.SAVE));
        button(x, y + 96, "screen.airwar.map.center", () -> {
            centerX = minecraft.player.getBlockX();
            centerZ = minecraft.player.getBlockZ();
            redraw();
        });
    }

    private void button(int x, int y, String key, Runnable run) {
        addRenderableWidget(FlatButton.flat(Component.translatable(key), b -> run.run()).bounds(x, y, 100, 20).build());
    }

    private void change(float sensitivity, int tilt) {
        Settings.sensitivity = Math.max(0.3f, Math.min(2f, Settings.sensitivity + sensitivity));
        Settings.cameraTilt = Math.max(0, Math.min(45, Settings.cameraTilt + tilt));
        Settings.save();
    }

    private void order(int action) {
        if (action == Orders.LAUNCH && marker == null) return;
        Net.toServer(new Net.Order(data.offhand(), action, marker));
        if (action == Orders.CONTROL) onClose();
    }

    private void redraw() {
        ClientLevel level = minecraft.level;
        NativeImage image = texture.getPixels();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int px = 0; px < SIZE; px++) {
            int previous = 0;
            for (int py = 0; py < SIZE; py++) {
                int x = centerX + (px - SIZE / 2) * scale, z = centerZ + (py - SIZE / 2) * scale;
                long key = BlockPos.asLong(x, 0, z);
                if (level.hasChunk(x >> 4, z >> 4)) {
                    int h = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                    pos.set(x, h, z);
                    int rgb = level.getBlockState(pos).getMapColor(level, pos).col;
                    int shade = h > previous ? 255 : h < previous ? 180 : 220;
                    previous = h;
                    int r = (rgb >> 16 & 255) * shade / 255, g = (rgb >> 8 & 255) * shade / 255, b = (rgb & 255) * shade / 255;
                    SEEN.put(key, 0xFF000000 | b << 16 | g << 8 | r); // the image wants ABGR
                }
                image.setPixelRGBA(px, py, SEEN.getOrDefault(key, 0xFF14181A));
            }
        }
        texture.upload();
    }

    @Override
    public void tick() {
        if (++age % 20 == 0) redraw();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        if (tab != 0) {
            g.fill(mapLeft() - 10, mapTop() - 16, mapLeft() + SIZE + 124, mapTop() + SIZE + 8, 0xF0181D20);
            if (tab == 1) {
                com.stxmods.airwar.DroneType t = com.stxmods.airwar.DroneType.byIndex(data.type());
                if (data.linked()) {
                    line(g, 0, Component.translatable("item.airwar." + t.id));
                    line(g, 1, Component.translatable(t.quad ? "airwar.section.fpv" : t.warhead > 0 ? "airwar.section.strike" : "airwar.section.recon"));
                    line(g, 2, Component.literal("X " + (int) droneX + "  Z " + (int) droneZ));
                } else {
                    line(g, 0, Component.translatable("msg.airwar.not_linked"));
                }
            } else {
                line(g, 0, Component.translatable("screen.airwar.sensitivity", Math.round(Settings.sensitivity * 100)));
                g.drawString(font, Component.translatable("screen.airwar.tilt", Settings.cameraTilt), mapLeft(), mapTop() + 40, 0xFFD9E2C5);
                g.drawString(font, Component.translatable(Settings.acroAssist ? "screen.airwar.assist.on" : "screen.airwar.assist.off"), mapLeft(), mapTop() + 80, 0xFFD9E2C5);
                g.drawString(font, Component.translatable("screen.airwar.theme", Component.translatable(Settings.hudThemeKey())), mapLeft(), mapTop() + 120, Settings.hudColor());
            }
            super.render(g, mx, my, pt);
            return;
        }
        TabletMap.draw(g, font, this, textureId, scale, mx, my);
        String name = data.linked() ? "item.airwar." + com.stxmods.airwar.DroneType.byIndex(data.type()).id : "msg.airwar.not_linked";
        g.drawString(font, Component.translatable(name), mapLeft() + SIZE + 14, mapTop() - 12, 0xFF39FF88);
        super.render(g, mx, my, pt);
    }

    private void line(GuiGraphics g, int n, Component text) {
        g.drawString(font, text, mapLeft(), mapTop() + n * 14, 0xFFD9E2C5);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        dragged = 0;
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (tab != 0 || toWorld((int) mx, (int) my) == null) return super.mouseDragged(mx, my, button, dx, dy);
        dragged += Math.abs(dx) + Math.abs(dy);
        restX -= dx * scale;
        restZ -= dy * scale;
        centerX += (int) restX;
        centerZ += (int) restZ;
        restX -= (int) restX;
        restZ -= (int) restZ;
        redraw();
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        BlockPos p = toWorld((int) mx, (int) my);
        if (tab == 0 && p != null && dragged < 3 && button == 0) marker = p;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        scale = Math.max(1, Math.min(16, delta > 0 ? scale / 2 : scale * 2));
        redraw();
        return true;
    }

    @Override
    public void removed() {
        if (textureId != null) minecraft.getTextureManager().release(textureId);
        texture = null;
        textureId = null;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
