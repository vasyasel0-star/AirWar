package com.stxmods.airwar.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneType;
import com.stxmods.airwar.Net;
import com.stxmods.airwar.Orders;
import com.stxmods.airwar.client.ui.FlatButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Full-size tactical remote map & pre-flight tablet styled after the user's RemoteMapScreen.
 * Responsive 200..380px map, 256x256 terrain cache, zoom 1..32, range rings, drone/player markers,
 * dashed route line, coordinate input, clickable recent target history, and settings tab.
 */
public class TabletScreen extends Screen {
    private static final int TEX_SIZE = 256;
    private static final int[] ZOOMS = {1, 2, 4, 8, 16, 32};

    private static final int COL_BG = 0xEA101216;
    private static final int COL_PANEL = 0xF016191E;
    private static final int COL_BORDER = 0xFF2F5478;
    private static final int COL_ACCENT = 0xFF5AA9FF;
    private static final int COL_OK = 0xFF38E58C;
    private static final int COL_WARN = 0xFFFFC845;
    private static final int COL_ERR = 0xFFFF5555;
    private static final int COL_MUTED = 0xFF8B93A0;
    private static final int COL_TEXT = 0xFFE6EAF0;

    private static final Map<Long, Integer> SEEN = new HashMap<>();
    private static ClientLevel seenLevel;

    /** Waypoints, kept while the game runs. */
    private static final java.util.List<BlockPos> ROUTE = new java.util.ArrayList<>();
    private static final int MAX_POINTS = 16;
    private static boolean seeded;
    private int selected = -1, dragPoint = -1;
    private final Net.Open data;
    public int centerX, centerZ;
    public BlockPos marker;
    public boolean hasDrone;
    public double droneX, droneZ;

    private int zoomIdx = 1;
    private int mapSize = 256;
    private int mapX, mapY, leftX, rightX, panelW = 128;
    private int tab = 0; // 0 = map, 1 = settings
    private int age;
    private double dragged, restX, restZ;
    private boolean ru;

    private DynamicTexture texture;
    private ResourceLocation textureId;
    private EditBox coordBox;

    public TabletScreen(Net.Open data) {
        super(Component.translatable("screen.airwar.map.title"));
        this.data = data;
        this.marker = data.target();
        this.hasDrone = data.linked();
        this.droneX = data.droneX();
        this.droneZ = data.droneZ();
    }

    public int mapLeft() { return mapX; }
    public int mapTop() { return mapY; }

    private int bpp() { return ZOOMS[Mth.clamp(zoomIdx, 0, ZOOMS.length - 1)]; }
    private String t(String r, String e) { return ru ? r : e; }

    private void computeLayout() {
        int topHud = 28;
        int bottomBar = 20;
        panelW = Mth.clamp((width - 260) / 2, 112, 148);
        int availW = width - panelW * 2 - 32;
        int availH = height - topHud - bottomBar - 8;
        mapSize = Mth.clamp(Math.min(availW, availH), 192, 380);
        int totalW = panelW * 2 + mapSize + 16;
        leftX = Math.max(8, (width - totalW) / 2);
        mapX = leftX + panelW + 8;
        rightX = mapX + mapSize + 8;
        mapY = topHud + Math.max(0, (availH - mapSize) / 2);
    }

    public BlockPos toWorld(int mx, int my) {
        int px = mx - mapX, py = my - mapY;
        if (px < 0 || py < 0 || px >= mapSize || py >= mapSize) return null;
        int tx = (int) Math.round((px / (double) mapSize) * TEX_SIZE);
        int ty = (int) Math.round((py / (double) mapSize) * TEX_SIZE);
        int x = centerX + (tx - TEX_SIZE / 2) * bpp();
        int z = centerZ + (ty - TEX_SIZE / 2) * bpp();
        ClientLevel level = minecraft.level;
        int y = level != null && level.hasChunk(x >> 4, z >> 4)
                ? level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1 : Orders.GROUND;
        return new BlockPos(x, y, z);
    }

    private int worldToScreenX(double wx) {
        double tx = TEX_SIZE / 2.0 + (wx - centerX) / (double) bpp();
        return mapX + (int) Math.round(tx * mapSize / (double) TEX_SIZE);
    }

    private int worldToScreenY(double wz) {
        double ty = TEX_SIZE / 2.0 + (wz - centerZ) / (double) bpp();
        return mapY + (int) Math.round(ty * mapSize / (double) TEX_SIZE);
    }

    @Override
    protected void init() {
        try {
            ru = minecraft != null && minecraft.getLanguageManager().getSelected().startsWith("ru");
        } catch (Throwable ignored) {
            ru = true;
        }
        if (seenLevel != minecraft.level) {
            SEEN.clear();
            ROUTE.clear();
            seeded = false;
            seenLevel = minecraft.level;
        }
        computeLayout();
        if (!seeded && ROUTE.isEmpty() && data.target() != null) ROUTE.add(data.target());
        seeded = true;
        if (selected < 0 || selected >= ROUTE.size()) selected = ROUTE.size() - 1;
        marker = selected < 0 ? null : ROUTE.get(selected);
        if (texture == null) {
            centerX = hasDrone ? (int) droneX : minecraft.player.getBlockX();
            centerZ = hasDrone ? (int) droneZ : minecraft.player.getBlockZ();
            texture = new DynamicTexture(TEX_SIZE, TEX_SIZE, false);
            textureId = minecraft.getTextureManager().register("airwar_tactical_map", texture);
            redraw();
        }

        // Top tab switcher
        addRenderableWidget(FlatButton.flat(Component.literal(t("КАРТА", "MAP")), b -> {
            tab = 0; rebuildWidgets();
        }).bounds(width / 2 - 88, 5, 84, 18).build());
        addRenderableWidget(FlatButton.flat(Component.literal(t("НАСТРОЙКИ", "SETTINGS")), b -> {
            tab = 1; rebuildWidgets();
        }).bounds(width / 2 + 4, 5, 84, 18).build());

        if (tab == 1) {
            int sx = width / 2 - 110;
            int sy = height / 2 - 58;
            addRenderableWidget(FlatButton.flat(Component.literal("−"), b -> change(-0.1f, 0)).bounds(sx + 130, sy, 36, 18).build());
            addRenderableWidget(FlatButton.flat(Component.literal("+"), b -> change(0.1f, 0)).bounds(sx + 172, sy, 36, 18).build());
            addRenderableWidget(FlatButton.flat(Component.literal("−"), b -> change(0, -5)).bounds(sx + 130, sy + 28, 36, 18).build());
            addRenderableWidget(FlatButton.flat(Component.literal("+"), b -> change(0, 5)).bounds(sx + 172, sy + 28, 36, 18).build());
            addRenderableWidget(FlatButton.flat(Component.literal(t("ПЕРЕКЛ.", "TOGGLE")), b -> {
                Settings.acroAssist = !Settings.acroAssist; Settings.save();
            }).bounds(sx + 130, sy + 56, 78, 18).build());
            addRenderableWidget(FlatButton.flat(Component.literal(t("ЦВЕТ", "COLOR")), b -> {
                Settings.hudTheme = (Settings.hudTheme + 1) & 3; Settings.save();
            }).bounds(sx + 130, sy + 84, 78, 18).build());
            addRenderableWidget(FlatButton.flat(Component.literal(t("ПОДСКАЗКИ", "HINTS")), b -> {
                Settings.showHints = !Settings.showHints; Settings.save();
            }).bounds(sx + 130, sy + 112, 78, 18).build());
            return;
        }

        // Left panel controls
        int lx = leftX + 6;
        int lw = panelW - 12;
        int ly = mapY + 18;
        int half = lw / 2 - 1;
        button(t("ПУСК", "LAUNCH"), lx, ly, lw, this::launch);
        button(t("УПРАВЛЯТЬ", "CONTROL"), lx, ly + 17, lw, () -> order(Orders.CONTROL));
        button(t("ПОСАДКА", "LAND"), lx, ly + 34, lw, () -> order(Orders.LAND));
        button(t("ОТМЕНА ЦЕЛИ", "CANCEL"), lx, ly + 51, lw, () -> order(Orders.CANCEL));
        button(t("УДАЛИТЬ ТОЧКУ", "DELETE POINT"), lx, ly + 68, lw, () -> removePoint(selected));
        button(t("ОЧИСТИТЬ ВСЁ", "CLEAR ALL"), lx, ly + 85, lw, () -> {
            ROUTE.clear();
            select(-1);
        });
        button(t("СОХРАНИТЬ", "SAVE"), lx, ly + 102, lw, () -> order(Orders.SAVE));
        button(t("КО МНЕ", "TO ME"), lx, ly + 119, half, () -> {
            centerX = minecraft.player.getBlockX();
            centerZ = minecraft.player.getBlockZ();
            redraw();
        });
        if (hasDrone) {
            button(t("К ДРОНУ", "DRONE"), lx + half + 2, ly + 119, half, () -> {
                centerX = (int) droneX;
                centerZ = (int) droneZ;
                redraw();
            });
        }

        // Coordinate input (X Z)
        coordBox = new EditBox(font, lx, mapY + 165, lw, 14, Component.literal("X Z"));
        coordBox.setMaxLength(32);
        if (marker != null) coordBox.setValue(marker.getX() + " " + marker.getZ());
        addRenderableWidget(coordBox);
        addRenderableWidget(FlatButton.flat(Component.literal(t("ПЕРЕЙТИ", "SET")), b -> applyCoords()).bounds(lx, mapY + 181, lw, 14).build());

        // Right panel: zoom + clickable recent targets
        int rx = rightX + 6;
        int rw = panelW - 12;
        addRenderableWidget(FlatButton.flat(Component.literal("+"), b -> { zoomIdx = Math.max(0, zoomIdx - 1); redraw(); }).bounds(rx, mapY + 66, rw / 2 - 2, 16).build());
        addRenderableWidget(FlatButton.flat(Component.literal("−"), b -> { zoomIdx = Math.min(ZOOMS.length - 1, zoomIdx + 1); redraw(); }).bounds(rx + rw / 2 + 2, mapY + 66, rw / 2 - 2, 16).build());

        List<BlockPos> hist = data.history();
        int hy = mapY + 104;
        for (int i = 0; i < Math.min(5, hist.size()); i++) {
            BlockPos hp = hist.get(i);
            String label = hp.getX() + ", " + hp.getZ();
            addRenderableWidget(FlatButton.flat(Component.literal(label), b -> {
                addPoint(hp);
                centerX = hp.getX();
                centerZ = hp.getZ();
                redraw();
            }).bounds(rx, hy + i * 18, rw, 16).build());
        }
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(FlatButton.flat(Component.literal(label), b -> action.run()).bounds(x, y, w, 16).build());
    }

    private void addPoint(BlockPos p) {
        if (p != null && ROUTE.size() < MAX_POINTS) {
            ROUTE.add(p);
            select(ROUTE.size() - 1);
        }
    }

    private void removePoint(int i) {
        if (i < 0 || i >= ROUTE.size()) return;
        ROUTE.remove(i);
        select(Math.min(i, ROUTE.size() - 1));
    }

    private void select(int i) {
        selected = i;
        marker = i < 0 ? null : ROUTE.get(i);
        if (coordBox != null) coordBox.setValue(marker == null ? "" : marker.getX() + " " + marker.getZ());
    }

    /** Index of the pin under the cursor, or -1. */
    private int pointAt(double mx, double my) {
        for (int i = ROUTE.size() - 1; i >= 0; i--) {
            if (Math.abs(worldToScreenX(ROUTE.get(i).getX()) - mx) <= 6 && Math.abs(worldToScreenY(ROUTE.get(i).getZ()) - my) <= 6) return i;
        }
        return -1;
    }

    /** One point is a direct flight, several are flown in order; the last one is the target. */
    private void launch() {
        if (ROUTE.isEmpty()) return;
        if (ROUTE.size() == 1) {
            Net.toServer(new Net.Order(data.offhand(), Orders.LAUNCH, ROUTE.get(0)));
        } else {
            Net.toServer(new Net.Order(data.offhand(), Orders.SAVE, ROUTE.get(ROUTE.size() - 1)));
            Net.toServer(new Net.Route(data.offhand(), java.util.List.copyOf(ROUTE)));
        }
    }

    private void applyCoords() {
        if (coordBox == null) return;
        String[] parts = coordBox.getValue().trim().replace(",", " ").split("\\s+");
        if (parts.length < 2) return;
        try {
            int x = Integer.parseInt(parts[0]);
            int z = Integer.parseInt(parts[1]);
            ClientLevel level = minecraft.level;
            int y = level != null && level.hasChunk(x >> 4, z >> 4)
                    ? level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1 : Orders.GROUND;
            addPoint(new BlockPos(x, y, z));
            centerX = x;
            centerZ = z;
            redraw();
        } catch (NumberFormatException ignored) {}
    }

    private void change(float sens, int tilt) {
        Settings.sensitivity = Mth.clamp(Settings.sensitivity + sens, 0.3f, 2.5f);
        Settings.cameraTilt = Mth.clamp(Settings.cameraTilt + tilt, 0, 45);
        Settings.save();
    }

    private void order(int action) {
        if (action == Orders.SAVE && marker == null) return;
        Net.toServer(new Net.Order(data.offhand(), action, marker));
        if (action == Orders.CONTROL) onClose();
    }

    private void redraw() {
        ClientLevel level = minecraft.level;
        if (level == null || texture == null) return;
        NativeImage image = texture.getPixels();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int step = bpp();
        for (int px = 0; px < TEX_SIZE; px++) {
            int previous = 0;
            for (int py = 0; py < TEX_SIZE; py++) {
                int x = centerX + (px - TEX_SIZE / 2) * step;
                int z = centerZ + (py - TEX_SIZE / 2) * step;
                long key = BlockPos.asLong(x, 0, z);
                if (level.hasChunk(x >> 4, z >> 4)) {
                    int h = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                    pos.set(x, h, z);
                    int rgb = level.getBlockState(pos).getMapColor(level, pos).col;
                    int shade = h > previous ? 255 : h < previous ? 185 : 225;
                    previous = h;
                    int r = (rgb >> 16 & 255) * shade / 255;
                    int gr = (rgb >> 8 & 255) * shade / 255;
                    int b = (rgb & 255) * shade / 255;
                    SEEN.put(key, 0xFF000000 | b << 16 | gr << 8 | r);
                }
                image.setPixelRGBA(px, py, SEEN.getOrDefault(key, 0xFF10151C));
            }
        }
        texture.upload();
    }

    @Override
    public void tick() {
        if (tab == 0 && ++age % 25 == 0) redraw();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, COL_BG);
        if (tab == 1) {
            int sx = width / 2 - 124;
            int sy = height / 2 - 82;
            g.fill(sx, sy, sx + 248, sy + 172, COL_PANEL);
            g.renderOutline(sx, sy, 248, 172, COL_BORDER);
            g.fill(sx, sy, sx + 248, sy + 2, COL_ACCENT);
            g.drawString(font, t("Чувств. акро:", "Acro sens:") + " " + Math.round(Settings.sensitivity * 100) + "%", sx + 14, sy + 29, COL_TEXT);
            g.drawString(font, t("Наклон FPV:", "FPV tilt:") + " " + Settings.cameraTilt + "°", sx + 14, sy + 57, COL_TEXT);
            g.drawString(font, t("Angle Assist:", "Angle Assist:") + " " + (Settings.acroAssist ? t("ВКЛ", "ON") : t("ВЫКЛ", "OFF")), sx + 14, sy + 85, COL_TEXT);
            g.drawString(font, t("Цвет HUD:", "HUD color:") + " " + Component.translatable(Settings.hudThemeKey()).getString(), sx + 14, sy + 113, Settings.hudColor());
            g.drawString(font, t("Подсказки:", "Hints:") + " " + (Settings.showHints ? t("ВКЛ", "ON") : t("ВЫКЛ", "OFF")), sx + 14, sy + 141, COL_TEXT);
            super.render(g, mx, my, pt);
            return;
        }

        // Left & Right panels
        g.fill(leftX, mapY, leftX + panelW, mapY + mapSize, COL_PANEL);
        g.renderOutline(leftX, mapY, panelW, mapSize, COL_BORDER);
        g.fill(leftX, mapY, leftX + panelW, mapY + 2, COL_ACCENT);
        g.drawString(font, t("УПРАВЛЕНИЕ", "ACTIONS"), leftX + 6, mapY + 6, COL_ACCENT);
        g.drawString(font, t("КООРД. (X Z)", "COORDS (X Z)"), leftX + 6, mapY + 155, COL_MUTED);

        g.fill(rightX, mapY, rightX + panelW, mapY + mapSize, COL_PANEL);
        g.renderOutline(rightX, mapY, panelW, mapSize, COL_BORDER);
        g.fill(rightX, mapY, rightX + panelW, mapY + 2, hasDrone ? COL_OK : COL_ERR);
        String dName = hasDrone ? Component.translatable("item.airwar." + DroneType.byIndex(data.type()).id).getString() : t("НЕТ СВЯЗИ", "NO LINK");
        g.drawString(font, dName, rightX + 6, mapY + 6, hasDrone ? COL_OK : COL_ERR);
        if (hasDrone) {
            g.drawString(font, "X " + (int) droneX + "  Z " + (int) droneZ, rightX + 6, mapY + 20, COL_TEXT);
            int dist = (int) Math.hypot(droneX - minecraft.player.getX(), droneZ - minecraft.player.getZ());
            g.drawString(font, t("Дист.: ", "Dist: ") + dist + "m", rightX + 6, mapY + 32, COL_MUTED);
        }
        g.drawString(font, t("МАСШТАБ 1:", "ZOOM 1:") + bpp(), rightX + 6, mapY + 54, COL_WARN);
        g.drawString(font, t("ЦЕЛИ:", "TARGETS:"), rightX + 6, mapY + 91, COL_ACCENT);

        // Full-size tactical map frame
        g.fill(mapX - 2, mapY - 2, mapX + mapSize + 2, mapY + mapSize + 2, COL_BORDER);
        if (textureId != null) {
            g.blit(textureId, mapX, mapY, 0, 0, mapSize, mapSize, mapSize, mapSize);
        }

        // Map grid ticks & cardinal labels
        g.drawCenteredString(font, "N", mapX + mapSize / 2, mapY + 4, COL_WARN);
        g.drawCenteredString(font, "S", mapX + mapSize / 2, mapY + mapSize - 11, COL_MUTED);
        g.drawString(font, "W", mapX + 4, mapY + mapSize / 2 - 4, COL_MUTED);
        g.drawString(font, "E", mapX + mapSize - 9, mapY + mapSize / 2 - 4, COL_MUTED);

        g.enableScissor(mapX, mapY, mapX + mapSize, mapY + mapSize);
        int px = worldToScreenX(minecraft.player.getX());
        int py = worldToScreenY(minecraft.player.getZ());
        ring(g, px, py, 36);
        ring(g, px, py, 72);

        // Route: solid line from the drone (or the player) through the numbered pins
        int sx0 = hasDrone ? worldToScreenX(droneX) : px;
        int sy0 = hasDrone ? worldToScreenY(droneZ) : py;
        int lastX = sx0, lastY = sy0;
        for (int i = 0; i < ROUTE.size(); i++) {
            int wx = worldToScreenX(ROUTE.get(i).getX()), wy = worldToScreenY(ROUTE.get(i).getZ());
            line(g, lastX, lastY, wx, wy, i == 0 ? 0x99FFC845 : COL_ACCENT);
            lastX = wx;
            lastY = wy;
        }
        for (int i = 0; i < ROUTE.size(); i++) {
            int wx = worldToScreenX(ROUTE.get(i).getX()), wy = worldToScreenY(ROUTE.get(i).getZ());
            boolean last = i == ROUTE.size() - 1;
            if (i == selected) g.renderOutline(wx - 7, wy - 7, 15, 15, 0xFFFFFFFF);
            g.fill(wx - 5, wy - 5, wx + 6, wy + 6, 0xFF0A1118);
            g.fill(wx - 4, wy - 4, wx + 5, wy + 5, last ? COL_ERR : COL_ACCENT);
            g.drawString(font, String.valueOf(i + 1), wx + 9, wy - 4, COL_TEXT, true);
        }

        // Drone marker (green square)
        if (hasDrone) {
            g.fill(sx0 - 3, sy0 - 3, sx0 + 4, sy0 + 4, COL_OK);
            g.fill(sx0 - 1, sy0 - 1, sx0 + 2, sy0 + 2, 0xFF000000);
        }

        // Player arrow (cyan)
        double yaw = Math.toRadians(minecraft.player.getYRot());
        double fx = -Math.sin(yaw), fy = Math.cos(yaw);
        for (int back = 0; back <= 7; back++) {
            for (int side = -back / 2; side <= back / 2; side++) {
                int along = 4 - back;
                g.fill(px + (int) Math.round(fx * along - fy * side), py + (int) Math.round(fy * along + fx * side),
                        px + (int) Math.round(fx * along - fy * side) + 1, py + (int) Math.round(fy * along + fx * side) + 1, 0xFF5CE1FF);
            }
        }

        // Cursor crosshair
        BlockPos cur = toWorld(mx, my);
        if (cur != null) {
            g.fill(mapX, my, mapX + mapSize, my + 1, 0x44FFFFFF);
            g.fill(mx, mapY, mx + 1, mapY + mapSize, 0x44FFFFFF);
        }
        g.disableScissor();

        // Bottom status strip
        String footer = cur != null
                ? cur.getX() + " " + cur.getY() + " " + cur.getZ()
                : t("ЛКМ — поставить / тащить точку | ПКМ по точке — удалить | Колёсико — масштаб", "LMB: place / drag point | RMB on point: delete | Wheel: zoom");
        g.drawCenteredString(font, footer, width / 2, height - 13, cur != null ? COL_TEXT : COL_MUTED);

        super.render(g, mx, my, pt);
    }

    private void ring(GuiGraphics g, int cx, int cy, int r) {
        int steps = r * 4;
        for (int i = 0; i < steps; i++) {
            double a = Math.PI * 2 * i / steps;
            int x = cx + (int) Math.round(Math.cos(a) * r);
            int y = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(x, y, x + 1, y + 1, 0x555AA9FF);
        }
    }

    private void line(GuiGraphics g, int x0, int y0, int x1, int y1, int col) {
        int steps = Math.min(600, Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)));
        for (int i = 0; i <= steps && steps > 0; i++) {
            int x = x0 + (x1 - x0) * i / steps;
            int y = y0 + (y1 - y0) * i / steps;
            g.fill(x, y, x + 2, y + 2, col);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        dragged = 0;
        dragPoint = -1;
        if (tab == 0 && button == 0 && toWorld((int) mx, (int) my) != null) {
            dragPoint = pointAt(mx, my);
            if (dragPoint >= 0) {
                select(dragPoint);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (tab != 0 || toWorld((int) mx, (int) my) == null) return super.mouseDragged(mx, my, button, dx, dy);
        dragged += Math.abs(dx) + Math.abs(dy);
        if (dragPoint >= 0 && dragPoint < ROUTE.size()) {
            ROUTE.set(dragPoint, toWorld((int) mx, (int) my));
            select(dragPoint);
            return true;
        }
        double scale = bpp() * (TEX_SIZE / (double) mapSize);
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
        if (dragPoint >= 0) {
            dragPoint = -1;
            return true;
        }
        if (tab == 0 && p != null && dragged < 4) {
            if (button == 0) addPoint(p);
            if (button == 1) removePoint(pointAt(mx, my));
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (tab == 0) {
            zoomIdx = Mth.clamp(zoomIdx + (delta > 0 ? -1 : 1), 0, ZOOMS.length - 1);
            redraw();
            return true;
        }
        return super.mouseScrolled(mx, my, delta);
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
