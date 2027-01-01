package com.stxmods.airwar.client;

import com.stxmods.airwar.DroneType;
import com.stxmods.airwar.Mission;
import net.minecraft.client.gui.components.Button;
import java.util.ArrayList;
import com.mojang.blaze3d.platform.NativeImage;
import com.stxmods.airwar.AirWar;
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

/** The remote's autopilot panel: launch and task on the left, map in the middle, flight numbers on the right. */
public class TabletScreen extends Screen {
    private static final int TEX_SIZE = 256;
    private static final int[] ZOOMS = {1, 2, 4, 8, 16};
    private static int PANEL = 0xF016181D, EDGE = 0xFF77797D, TEXT = 0xFFF2F4F6, MUTED = 0xFF8B9099, OK = 0xFF38E58C, BAD = 0xFFFF5555;

    private static final Map<Long, Integer> SEEN = new HashMap<>();
    private static ClientLevel seenLevel;

    private final Net.Open data;
    private final List<BlockPos> route = new ArrayList<>();
    private int altitude, speed, radius, homeAlt;
    private boolean homeOnLost;

    public int centerX, centerZ;
    public boolean hasDrone;
    public double droneX, droneZ;

    private int zoomIdx = 1, selected = -1, dragPoint = -1, age;
    private int mapSize, mapX, mapY, leftX, rightX, panelW;
    private double restX, restZ;
    private boolean ru, centred;
    private DynamicTexture texture;
    private ResourceLocation textureId;
    private EditBox coordBox;

    public TabletScreen(Net.Open data) {
        super(Component.translatable("screen.airwar.map.title"));
        this.data = data;
        this.hasDrone = data.linked();
        this.droneX = data.droneX();
        this.droneZ = data.droneZ();
        Mission m = data.mission();
        route.addAll(m.points());
        if (data.target() != null && route.isEmpty()) route.add(data.target());
        altitude = m.altitude();
        speed = m.speed();
        radius = m.radius();
        homeAlt = m.homeAlt();
        homeOnLost = m.homeOnLost();
    }

    private Mission mission() {
        boolean drop = hasDrone && type().dropper();
        int end = hasDrone && type().oneWay() ? Mission.ONCE : Mission.HOME;
        return new Mission(route, altitude, speed, radius, homeAlt, homeOnLost, drop, end);
    }

    private DroneType type() { return DroneType.byIndex(data.kind()); }
    private int bpp() { return ZOOMS[zoomIdx]; }
    private String t(String r, String e) { return ru ? r : e; }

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

    @Override
    protected void init() {
        ru = minecraft.getLanguageManager().getSelected().startsWith("ru");
        if (seenLevel != minecraft.level) {
            SEEN.clear();
            seenLevel = minecraft.level;
        }
        panelW = 115;
        mapSize = Mth.clamp(Math.min(width - panelW * 2 - 24, height - 56), 100, 420);
        leftX = Math.max(2, (width - panelW * 2 - mapSize - 16) / 2);
        mapX = leftX + panelW + 8;
        rightX = mapX + mapSize + 8;
        mapY = 32;
        if (!centred) {
            centred = true;
            centerX = hasDrone ? (int) droneX : minecraft.player.getBlockX();
            centerZ = hasDrone ? (int) droneZ : minecraft.player.getBlockZ();
        }
        if (texture == null) {
            texture = new DynamicTexture(TEX_SIZE, TEX_SIZE, false);
            textureId = minecraft.getTextureManager().register("airwar_tactical_map", texture);
        }
        redraw();

        int right = rightX + panelW;
        button(t("Сохранить", "Save"), right - 62, 7, 58, 18, () -> send(false));

        int x = leftX + 6, w = panelW - 12, half = w / 2 - 2, y = mapY + 15;
        button(t("Старт автопилота", "Start autopilot"), x, y, w, 16, () -> send(true)).active = hasDrone && !route.isEmpty();
        button(t("Камера / управление", "Camera / control"), x, y + 18, w, 16, () -> {
            order(Orders.CONTROL);
            onClose();
        }).active = hasDrone;
        button(t("Удалить", "Delete"), x, y + 96, half, 16, () -> remove(selected));
        button(t("Очистить", "Clear"), x + half + 4, y + 96, half, 16, () -> {
            route.clear();
            selected = -1;
            rebuildWidgets();
        });
        button(t("Домой", "Home"), x, y + 126, half, 16, () -> order(Orders.HOME_SELECTED)).active = hasDrone && !type().oneWay();
        button(t("Посадка", "Land"), x + half + 4, y + 126, half, 16, () -> order(Orders.LAND)).active = hasDrone && !type().oneWay();

        int rx = rightX + 6;
        stepper(rx, mapY + 24, w, () -> altitude = Mth.clamp(altitude - 10, 10, 200), () -> altitude = Mth.clamp(altitude + 10, 10, 200));
        stepper(rx, mapY + 51, w, () -> speed = Mth.clamp(speed - 10, 40, 100), () -> speed = Mth.clamp(speed + 10, 40, 100));
        stepper(rx, mapY + 78, w, () -> radius = Mth.clamp(radius - 4, 12, 80), () -> radius = Mth.clamp(radius + 4, 12, 80));
        stepper(rx, mapY + 105, w, () -> homeAlt = Mth.clamp(homeAlt - 5, 10, 200), () -> homeAlt = Mth.clamp(homeAlt + 5, 10, 200));
        button(homeOnLost ? t("Нет связи: домой", "No link: home") : t("Нет связи: дальше", "No link: go on"), rx, mapY + 124, w, 16, () -> {
            homeOnLost = !homeOnLost;
            rebuildWidgets();
        });
        String typed = coordBox == null ? "" : coordBox.getValue();
        coordBox = new EditBox(font, rx + 1, mapY + 143, w - 2, 14, Component.literal("x y z"));
        coordBox.setMaxLength(40);
        coordBox.setHint(Component.literal("x y z"));
        coordBox.setValue(typed);
        addRenderableWidget(coordBox);
        button(t("Добавить точку", "Add point"), rx, mapY + 160, w, 16, this::addTyped);
    }

    private Button button(String label, int x, int y, int w, int h, Runnable action) {
        return addRenderableWidget(FlatButton.flat(Component.literal(label), b -> action.run()).bounds(x, y, w, h).build());
    }

    private void stepper(int x, int y, int w, Runnable less, Runnable more) {
        button("-", x, y, 16, 15, () -> { less.run(); rebuildWidgets(); });
        button("+", x + w - 16, y, 16, 15, () -> { more.run(); rebuildWidgets(); });
    }

    private void send(boolean start) {
        Net.toServer(new Net.Plan(data.offhand(), mission(), start));
    }

    private void order(int action) {
        Net.toServer(new Net.Order(data.offhand(), action, null));
    }

    private void add(BlockPos p) {
        if (p == null || route.size() >= Mission.MAX_POINTS) return;
        route.add(p);
        selected = route.size() - 1;
        rebuildWidgets();
    }

    private void remove(int i) {
        if (i < 0 || i >= route.size()) return;
        route.remove(i);
        selected = Math.min(i, route.size() - 1);
        rebuildWidgets();
    }

    /** "x z" or "x y z". */
    private void addTyped() {
        String[] parts = coordBox.getValue().trim().split("[\\s,]+");
        if (parts.length < 2) return;
        try {
            int x = Integer.parseInt(parts[0]);
            int z = Integer.parseInt(parts[parts.length - 1]);
            int y = parts.length > 2 ? Integer.parseInt(parts[1]) : surface(x, z);
            centerX = x;
            centerZ = z;
            add(new BlockPos(x, y, z));
        } catch (NumberFormatException ignored) {
            // the text stays in the box for the player to fix
        }
    }

    private int surface(int x, int z) {
        return minecraft.level.hasChunk(x >> 4, z >> 4)
                ? minecraft.level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1 : Orders.GROUND;
    }

    private int sx(double wx) { return mapX + (int) Math.round((TEX_SIZE / 2.0 + (wx - centerX) / bpp()) * mapSize / TEX_SIZE); }
    private int sy(double wz) { return mapY + (int) Math.round((TEX_SIZE / 2.0 + (wz - centerZ) / bpp()) * mapSize / TEX_SIZE); }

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
        if (++age % 25 == 0) redraw();
    }

    private double length() {
        if (route.isEmpty()) return 0;
        BlockPos home = data.home() != null ? data.home() : minecraft.player.blockPosition();
        double x = hasDrone ? droneX : home.getX(), z = hasDrone ? droneZ : home.getZ(), sum = 0;
        for (BlockPos p : route) {
            sum += Math.hypot(p.getX() - x, p.getZ() - z);
            x = p.getX();
            z = p.getZ();
        }
        boolean strike = hasDrone && type().oneWay();
        return strike ? sum : sum + Math.hypot(home.getX() - x, home.getZ() - z);
    }

    private void frame(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, EDGE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, PANEL);
    }

    private void section(GuiGraphics g, String name, int y) {
        g.drawString(font, name, leftX + 6, y, TEXT);
        g.fill(leftX + 10 + font.width(name), y + 4, leftX + panelW - 6, y + 5, EDGE);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        EDGE = Theme.tint(0xFF77797D);
        TEXT = Theme.tint(0xFFF2F4F6);
        MUTED = Theme.tint(0xFF8B9099);
        renderTransparentBackground(g);
        int total = rightX + panelW - leftX, ph = Math.max(mapSize, 180);
        g.fill(leftX, 3, leftX + total, 30, PANEL);
        double path = length();
        double metresPerSecond = hasDrone ? type().maxSpeed * speed / 100.0 * 0.85 : 0;
        int seconds = metresPerSecond > 0 ? (int) (path / metresPerSecond) : 0;
        g.drawString(font, String.format(t("Точки: %d/%d  Путь: %d м  Время: %02d:%02d", "Points: %d/%d  Path: %d m  Time: %02d:%02d"),
                route.size(), Mission.MAX_POINTS, (int) path, seconds / 60, seconds % 60), leftX + 8, 8, TEXT);
        if (hasDrone) {
            double tank = (type().quad ? 720 : 1500) * data.fuel() / (0.5 + 0.5 * speed * speed / 10000.0);
            boolean enough = tank >= seconds && data.fuel() > 0;
            g.drawString(font, (enough ? t("Топливо: хватает", "Fuel: enough") : t("Топливо: не хватает", "Fuel: not enough"))
                    + " (" + Math.round(data.fuel() * 100) + "%)", leftX + 8, 19, enough ? OK : BAD);
        } else {
            g.drawString(font, t("Нет связи с дроном", "No link to the drone"), leftX + 8, 19, BAD);
        }

        frame(g, leftX, mapY, panelW, ph);
        frame(g, rightX, mapY, panelW, ph);
        section(g, t("Запуск", "Launch"), mapY + 4);
        section(g, t("Задание", "Task"), mapY + 52);
        // what happens on the route is fixed by the drone type
        String[] task = !hasDrone ? new String[]{"-", ""}
                : type().dropper() ? new String[]{t("Сброс в точках", "Drop at points"), t("потом домой", "then home")}
                : type().oneWay() ? new String[]{t("Пикирование", "Dive"), t("в последнюю точку", "on the last point")}
                : new String[]{t("Облёт точек", "Fly the points"), t("потом домой", "then home")};
        g.drawString(font, task[0], leftX + 6, mapY + 66, OK);
        g.drawString(font, task[1], leftX + 6, mapY + 77, MUTED);
        section(g, t("Маршрут", "Route"), mapY + 100);
        section(g, t("Полёт", "Flight"), mapY + 130);

        g.drawString(font, t("АВТОПИЛОТ", "AUTOPILOT"), rightX + 6, mapY + 5, TEXT);
        String[] names = {t("Высота полёта (м)", "Altitude (m)"), t("Скорость (%)", "Speed (%)"),
                t("Радиус (м)", "Turn radius (m)"), t("Высота домой (м)", "Return height (m)")};
        String[] values = {altitude + t(" м", " m"), speed + "%", radius + t(" м", " m"), homeAlt + t(" м", " m")};
        for (int i = 0; i < 4; i++) {
            g.drawString(font, names[i], rightX + 6, mapY + 15 + i * 27, TEXT);
            g.drawCenteredString(font, values[i], rightX + panelW / 2, mapY + 28 + i * 27, MUTED);
        }

        g.fill(mapX - 2, mapY - 2, mapX + mapSize + 2, mapY + mapSize + 2, EDGE);
        g.blit(textureId, mapX, mapY, 0, 0, mapSize, mapSize, mapSize, mapSize);
        g.enableScissor(mapX, mapY, mapX + mapSize, mapY + mapSize);
        grid(g);
        if (data.home() != null) {
            int hx = sx(data.home().getX()), hy = sy(data.home().getZ());
            g.renderOutline(hx - 5, hy - 5, 11, 11, OK);
            g.drawString(font, "H", hx + 7, hy - 4, OK);
        }
        int lastX = hasDrone ? sx(droneX) : sx(minecraft.player.getX()), lastY = hasDrone ? sy(droneZ) : sy(minecraft.player.getZ());
        for (BlockPos p : route) {
            line(g, lastX, lastY, sx(p.getX()), sy(p.getZ()), 0xFFFFC845);
            lastX = sx(p.getX());
            lastY = sy(p.getZ());
        }
        for (int i = 0; i < route.size(); i++) {
            int wx = sx(route.get(i).getX()), wy = sy(route.get(i).getZ());
            g.fill(wx - 4, wy - 4, wx + 5, wy + 5, i == selected ? 0xFFFFFFFF : 0xFF101010);
            g.fill(wx - 3, wy - 3, wx + 4, wy + 4, i == route.size() - 1 ? BAD : 0xFFFFC845);
            g.drawString(font, String.valueOf(i + 1), wx + 7, wy - 4, TEXT);
        }
        if (hasDrone) g.fill(sx(droneX) - 3, sy(droneZ) - 3, sx(droneX) + 4, sy(droneZ) + 4, 0xFF2196F3);
        int px = sx(minecraft.player.getX()), py = sy(minecraft.player.getZ());
        g.fill(px - 2, py - 2, px + 3, py + 3, 0xFF5CE1FF);
        int cx = mapX + mapSize - 20, cy = mapY + 20;
        g.fill(cx - 14, cy - 15, cx + 15, cy + 16, 0x90101418);
        g.drawCenteredString(font, "N", cx, cy - 13, BAD);
        g.drawCenteredString(font, "S", cx, cy + 6, TEXT);
        g.drawString(font, "W", cx - 12, cy - 3, TEXT);
        g.drawString(font, "E", cx + 7, cy - 3, TEXT);
        BlockPos cur = toWorld(mx, my);
        if (cur != null) g.drawString(font, cur.getX() + " " + cur.getZ(), mapX + 4, mapY + mapSize - 11, 0xFF101010, false);
        g.disableScissor();

        Hints.draw(g, Math.min(height - 24, mapY + ph - 6), null, Component.literal(t(
                "ЛКМ: точка / тянуть | Shift+ЛКМ: удалить | ПКМ: карта | Колесо: зум",
                "LMB: point / drag | Shift+LMB: delete | RMB: pan | Wheel: zoom")));
        super.render(g, mx, my, pt);
    }

    private void grid(GuiGraphics g) {
        int step = 64 * Math.max(1, bpp() / 2), span = TEX_SIZE / 2 * bpp();
        for (int x = Math.floorDiv(centerX - span, step) * step; x <= centerX + span; x += step) {
            g.fill(sx(x), mapY, sx(x) + 1, mapY + mapSize, 0x305AA9FF);
            g.drawString(font, String.valueOf(x), sx(x) + 2, mapY + 2, 0xFF3A6EA5, false);
        }
        for (int z = Math.floorDiv(centerZ - span, step) * step; z <= centerZ + span; z += step) {
            g.fill(mapX, sy(z), mapX + mapSize, sy(z) + 1, 0x305AA9FF);
            g.drawString(font, String.valueOf(z), mapX + 2, sy(z) + 2, 0xFF3A6EA5, false);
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

    /** Index of the point under the cursor, or -1. */
    private int pointAt(double mx, double my) {
        for (int i = route.size() - 1; i >= 0; i--) {
            if (Math.abs(sx(route.get(i).getX()) - mx) <= 6 && Math.abs(sy(route.get(i).getZ()) - my) <= 6) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        dragPoint = -1;
        BlockPos at = toWorld((int) mx, (int) my);
        if (at == null) return super.mouseClicked(mx, my, button);
        setFocused(null);
        if (button == 0) {
            int hit = pointAt(mx, my);
            if (hasShiftDown()) {
                remove(hit);
            } else if (hit >= 0) {
                selected = hit;
                dragPoint = hit;
            } else {
                add(at);
                dragPoint = route.size() - 1;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        BlockPos at = toWorld((int) mx, (int) my);
        if (at == null) return super.mouseDragged(mx, my, button, dx, dy);
        if (button == 0) {
            if (dragPoint >= 0 && dragPoint < route.size()) route.set(dragPoint, at);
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
        dragPoint = -1;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sideways, double delta) {
        zoomIdx = Mth.clamp(zoomIdx + (delta > 0 ? -1 : 1), 0, ZOOMS.length - 1);
        redraw();
        return true;
    }

    @Override
    public void onClose() {
        send(false);
        super.onClose();
    }

    @Override
    public void removed() {
        if (textureId != null) minecraft.getTextureManager().release(textureId);
        texture = null;
        textureId = null;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    /** The screen dims the world itself; vanilla's blur would be painted over the panel. */
    @Override
    public void renderBackground(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float partial) {}
}
