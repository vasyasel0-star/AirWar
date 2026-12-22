/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client.screen;

import com.mojang.blaze3d.platform.NativeImage;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.screen.WorldMapScreen;
import com.rbxlu.airsystem.network.ModNetwork;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.rbxlu.airsystem.util.AirSystemConfig;
import com.stxmods.airwar.client.Theme;
import com.stxmods.airwar.util.RouteStore;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;

/**
 * Enhanced full-size tactical remote map & pre-flight autopilot planner (Forge 1.20.1).
 */
public class RemoteMapScreen extends WorldMapScreen {
    private static final int TEX_SIZE = 256;
    private static final int[] ZOOM_LEVELS = new int[]{1, 2, 4, 8, 16};

    private static final int COL_BG = 0xEA101216;
    private static final int COL_PANEL = 0xF016191E;
    private static final int COL_BORDER = 0xFF262B33;
    private static final int COL_ACCENT = 0xFF5AA9FF;
    private static final int COL_OK = 0xFF38E58C;
    private static final int COL_WARN = 0xFFFFC845;
    private static final int COL_ERR = 0xFFFF5555;
    private static final int COL_LOOP = 0xFFC084FC;
    private static final int COL_MUTED = 0xFF8B93A0;
    private static final int COL_TEXT = 0xFFE6EAF0;

    private static final Map<Integer, Deque<Vec3>> DRONE_TRAILS = new HashMap<>();

    private boolean requireTarget = true;
    private boolean routeLocked = false;
    private int dragIndex = -1;
    private boolean dragged = false;
    private Button launchButton;
    private Button manualButton;
    private int layerMode = 0; // 0=all, 1=route+range, 2=clean
    private int zoomIdx = 1;
    private int mapSize = 256;
    private int mapX;
    private int mapY;
    private int leftPanelX;
    private int rightPanelX;
    private int panelW = 128;

    private DynamicTexture bigTex;
    private ResourceLocation bigTexId;
    private boolean bigNeedsRebuild = true;
    private boolean panning = false;
    private double panMouseX;
    private double panMouseY;
    private int panStartX;
    private int panStartZ;

    private final List<BlockPos> waypoints = new ArrayList<>();
    private int selectedWp = -1;
    private RouteStore.AutopilotCfg cfg = new RouteStore.AutopilotCfg();

    private EditBox coordBox;
    private Button modeButton;
    private Button wpModeButton;
    private Button lockButton;
    private Button fsButton;
    private Button layerButton;
    private Button altLabelBtn;
    private final int[] sectionY = new int[4];
    private Button spdLabelBtn;
    private Button orbitLabelBtn;
    private Button rthLabelBtn;

    private long noticeUntil = 0L;
    private String noticeText = "";
    private int noticeColor = COL_OK;

    public RemoteMapScreen(InteractionHand hand) {
        super(hand);
    }

    private ItemStack remote() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p == null ? ItemStack.EMPTY : p.getItemInHand(this.hand);
    }

    private int bpp() {
        return ZOOM_LEVELS[Mth.clamp(this.zoomIdx, 0, ZOOM_LEVELS.length - 1)];
    }

    private void setNotice(String text, int color) {
        this.noticeText = text;
        this.noticeColor = color;
        this.noticeUntil = System.currentTimeMillis() + 2600L;
    }

    private void computeLayout() {
        int marginX = 8;
        int topHud = 30;
        int bottomBar = 24;
        this.panelW = Mth.clamp((this.width - 280) / 2, 114, 152);
        int availW = this.width - this.panelW * 2 - marginX * 4;
        int availH = this.height - topHud - bottomBar - 8;
        this.mapSize = Mth.clamp(Math.min(availW, availH), 192, 420);
        int totalW = this.panelW * 2 + this.mapSize + 16;
        this.leftPanelX = Math.max(marginX, (this.width - totalW) / 2);
        this.mapX = this.leftPanelX + this.panelW + 8;
        this.rightPanelX = this.mapX + this.mapSize + 8;
        this.mapY = topHud + Math.max(0, (availH - this.mapSize) / 2);
    }

    @Override
    public int mapLeft() {
        return this.mapX;
    }

    @Override
    public int mapTop() {
        return this.mapY;
    }

    private void loadFromItem() {
        try {
            ItemStack stack = this.remote();
            Boolean req = ModDataComponents.get(stack, ModDataComponents.REQUIRE_TARGET);
            if (req != null) {
                this.requireTarget = req;
            }
            this.cfg = RouteStore.getCfg(stack);
            this.waypoints.clear();
            this.waypoints.addAll(RouteStore.getWaypoints(stack));
            if (this.waypoints.isEmpty()) {
                ModDataComponents.TargetPoint tp = ModDataComponents.get(stack, ModDataComponents.TARGET_POINT);
                if (tp != null) {
                    this.waypoints.add(tp.pos());
                }
            }
            if (!this.waypoints.isEmpty()) {
                this.marker = this.waypoints.get(0);
                this.selectedWp = this.waypoints.size() - 1;
            }
            BlockPos pad = ModDataComponents.get(stack, ModDataComponents.LINKED_DRONE);
            if (pad != null) {
                this.cfg.home = pad;
            }
        } catch (Throwable ignored) {
        }
    }

    private void syncRoute() {
        ItemStack stack = this.remote();
        RouteStore.setWaypoints(stack, this.waypoints);
        if (!this.waypoints.isEmpty()) {
            this.marker = this.waypoints.get(0);
        } else {
            this.marker = null;
        }
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_ROUTE, BlockPos.ZERO, RouteStore.encodeWaypoints(this.waypoints)));
    }

    private void syncCfg() {
        ItemStack stack = this.remote();
        RouteStore.setCfg(stack, this.cfg);
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_AUTOPILOT_CFG, BlockPos.ZERO, this.cfg.encode()));
    }

    private Component modeLabel() {
        return Component.translatable(this.requireTarget ? "screen.airwar.map.mode_target" : "screen.airwar.map.mode_free");
    }

    private Component wpModeLabel() {
        return Component.literal(switch (this.cfg.routeMode) {
            case RouteStore.MODE_LOOP -> com.stxmods.airwar.client.ui.L.t("Конец: по кругу", "End: loop");
            case RouteStore.MODE_RTL -> com.stxmods.airwar.client.ui.L.t("Конец: домой", "End: go home");
            default -> com.stxmods.airwar.client.ui.L.t("Конец: один раз", "End: once");
        });
    }

    private Component fsLabel() {
        return Component.literal(switch (this.cfg.failsafe) {
            case RouteStore.FS_LOITER -> com.stxmods.airwar.client.ui.L.t("Нет связи: кружить", "Link lost: orbit");
            case RouteStore.FS_LAND -> com.stxmods.airwar.client.ui.L.t("Нет связи: сесть", "Link lost: land");
            default -> com.stxmods.airwar.client.ui.L.t("Нет связи: домой", "Link lost: home");
        });
    }

    private Component layerLabel() {
        return switch (this.layerMode) {
            case 1 -> Component.translatable("screen.airwar.ap.layer_route");
            case 2 -> Component.translatable("screen.airwar.ap.layer_clean");
            default -> Component.translatable("screen.airwar.ap.layer_all");
        };
    }

    @Override
    protected void init() {
        super.init();
        // Hide parent WorldMapScreen default buttons
        for (GuiEventListener child : this.children()) {
            if (child instanceof Button b) {
                b.visible = false;
                b.active = false;
            }
        }
        this.loadFromItem();
        this.computeLayout();

        if (this.bigTex == null && this.minecraft != null) {
            this.bigTex = new DynamicTexture(TEX_SIZE, TEX_SIZE, false);
            this.bigTexId = this.minecraft.getTextureManager().register("airwar_remote_tactical_map", this.bigTex);
        }
        this.bigNeedsRebuild = true;

        int lx = this.leftPanelX + 6;
        int lw = this.panelW - 12;
        int ly = this.mapY + 4;
        int bh = 16;
        int gap = 17;
        int halfW = (lw - 3) / 2;
        boolean inFlight = ModDataComponents.get(this.remote(), ModDataComponents.LINKED_FLIGHT) != null;

        this.sectionY[0] = ly;
        ly += 10;
        this.launchButton = com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(inFlight ? com.stxmods.airwar.client.ui.L.t("Камера", "Camera") : com.stxmods.airwar.client.ui.L.t("Старт автопилота", "Start autopilot")), b -> this.launch(false)).bounds(lx, ly, lw, bh).build();
        this.addRenderableWidget(this.launchButton);
        ly += gap;
        this.manualButton = com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(inFlight ? com.stxmods.airwar.client.ui.L.t("Вкл. автопилот", "Autopilot on") : com.stxmods.airwar.client.ui.L.t("Старт вручную", "Manual start")), b -> {
            if (ModDataComponents.get(this.remote(), ModDataComponents.LINKED_FLIGHT) != null) {
                if (this.waypoints.isEmpty()) {
                    this.setNotice(com.stxmods.airwar.client.ui.L.t("Добавьте точку маршрута!", "Add a waypoint first!"), COL_ERR);
                } else {
                    this.syncCfg();
                    this.syncRoute();
                    this.setNotice(com.stxmods.airwar.client.ui.L.t("Автопилот включён", "Autopilot engaged"), COL_OK);
                }
            } else {
                this.launch(true);
            }
        }).bounds(lx, ly, lw, bh).build();
        this.addRenderableWidget(this.manualButton);
        ly += gap;
        this.sectionY[1] = ly;
        ly += 10;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(this.cfg.task == 1 ? com.stxmods.airwar.client.ui.L.t("Сброс по маршруту", "Drop on route") : com.stxmods.airwar.client.ui.L.t("Цель по маршруту", "Target on route")), b -> {
            this.cfg.task = 1 - this.cfg.task;
            b.setMessage(Component.literal(this.cfg.task == 1 ? com.stxmods.airwar.client.ui.L.t("Сброс по маршруту", "Drop on route") : com.stxmods.airwar.client.ui.L.t("Цель по маршруту", "Target on route")));
            this.wpModeButton.active = this.cfg.task == 0;
            this.syncCfg();
        }).bounds(lx, ly, lw, bh).build());
        ly += gap;
        this.wpModeButton = com.stxmods.airwar.client.ui.FlatButton.flat(this.wpModeLabel(), b -> {
            this.cfg.routeMode = (this.cfg.routeMode + 1) % 3;
            b.setMessage(this.wpModeLabel());
            this.syncCfg();
        }).bounds(lx, ly, lw, bh).build();
        this.wpModeButton.active = this.cfg.task == 0;
        this.addRenderableWidget(this.wpModeButton);
        ly += gap;

        this.sectionY[2] = ly;
        ly += 10;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(com.stxmods.airwar.client.ui.L.t("Удалить", "Delete")), b -> {
            if (this.selectedWp >= 0 && this.selectedWp < this.waypoints.size()) {
                this.waypoints.remove(this.selectedWp);
                this.selectedWp = Math.min(this.selectedWp, this.waypoints.size() - 1);
                this.syncRoute();
                this.setNotice(com.stxmods.airwar.client.ui.L.t("Точка удалена", "Point removed"), COL_WARN);
            }
        }).bounds(lx, ly, halfW, bh).build());
                this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(com.stxmods.airwar.client.ui.L.t("Очистить", "Clear")), b -> {
            this.waypoints.clear();
            this.selectedWp = -1;
            this.syncRoute();
            this.setNotice(com.stxmods.airwar.client.ui.L.t("Маршрут очищен", "Route cleared"), COL_WARN);
        }).bounds(lx + halfW + 3, ly, halfW, bh).build());
        ly += gap;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(com.stxmods.airwar.client.ui.L.t("Весь маршрут", "Whole route")), b -> this.fitRoute()).bounds(lx, ly, lw, bh).build());
        ly += gap;
        this.sectionY[3] = ly;
        ly += 10;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(com.stxmods.airwar.client.ui.L.t("Домой", "Return")), b -> {
            ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.FLIGHT_CMD, BlockPos.ZERO, "RTL"));
            this.setNotice(com.stxmods.airwar.client.ui.L.t("Команда возврата отправлена", "Return command sent"), COL_OK);
        }).bounds(lx, ly, halfW, bh).build());
                this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(com.stxmods.airwar.client.ui.L.t("Стоп", "Hold")), b -> {
            ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.FLIGHT_CMD, BlockPos.ZERO, "ORBIT"));
            this.setNotice(com.stxmods.airwar.client.ui.L.t("Отмена: БПЛА кружит на месте", "Cancelled: UAV is orbiting"), COL_ACCENT);
        }).bounds(lx + halfW + 3, ly, halfW, bh).build());
        ly += gap;

        int rx = this.rightPanelX + 6;
        int ry = this.mapY + 24;
        int stepW = 18;
        int midW = lw - stepW * 2 - 4;
        for (int row = 0; row < 4; row++) {
            final int r = row;
            Button value = com.stxmods.airwar.client.ui.FlatButton.flat(Component.empty(), b -> {}).bounds(rx + stepW + 2, ry, midW, 16).build();
            value.active = false;
            if (r == 0) this.altLabelBtn = value;
            else if (r == 1) this.spdLabelBtn = value;
            else if (r == 2) this.orbitLabelBtn = value;
            else this.rthLabelBtn = value;
            this.addRenderableWidget(value);
            this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal("-"), b -> this.step(r, -1)).bounds(rx, ry, stepW, 16).build());
            this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal("+"), b -> this.step(r, 1)).bounds(rx + stepW + midW + 4, ry, stepW, 16).build());
            ry += 27;
        }
        this.refreshLabels();
        ry -= 8;
        this.fsButton = com.stxmods.airwar.client.ui.FlatButton.flat(this.fsLabel(), b -> {
            this.cfg.failsafe = (this.cfg.failsafe + 1) % 3;
            b.setMessage(this.fsLabel());
            this.syncCfg();
        }).bounds(rx, ry, lw, bh).build();
        this.fsButton.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(com.stxmods.airwar.client.ui.L.t("Что делать БПЛА, если оператор вышел из игры", "What the UAV does if the operator leaves the game"))));
        this.addRenderableWidget(this.fsButton);
        ry += gap;

        this.coordBox = new EditBox(this.font, rx, ry, lw, 16, Component.translatable("screen.airwar.remote.coordinates"));
        this.coordBox.setMaxLength(40);
        this.coordBox.setHint(Component.literal("x y z"));
        if (this.marker != null) {
            this.coordBox.setValue(this.marker.getX() + " " + this.marker.getY() + " " + this.marker.getZ());
        }
        this.coordBox.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(com.stxmods.airwar.client.ui.L.t("Координаты X Y Z для точки, если не хотите кликать по карте", "X Y Z of a point, if you don't want to click the map"))));
        this.addRenderableWidget(this.coordBox);
        ry += 17;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(com.stxmods.airwar.client.ui.L.t("Добавить точку", "Add point")), b -> this.applyManual()).bounds(rx, ry, lw, bh).build());

        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(com.stxmods.airwar.client.ui.L.t("Сохранить", "Save")), b -> {
            this.syncCfg();
            this.syncRoute();
            ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.FLIGHT_CMD, BlockPos.ZERO, "CONFIRM"));
            this.setNotice(com.stxmods.airwar.client.ui.L.t("Маршрут отправлен", "Route sent"), COL_OK);
        }).bounds(this.rightPanelX + this.panelW - 66, 7, 62, 17).build());
    }

    private void step(int row, int dir) {
        if (row == 0) this.cfg.cruiseAlt = Mth.clamp(this.cfg.cruiseAlt + dir * 10, 40, 220);
        else if (row == 1) this.cfg.speedPct = Mth.clamp(this.cfg.speedPct + dir * 10, 50, 130);
        else if (row == 2) this.cfg.orbitRadius = Mth.clamp(this.cfg.orbitRadius + dir * 4, 16, 80);
        else this.cfg.rthAlt = Mth.clamp(this.cfg.rthAlt + dir * 10, 40, 220);
        this.refreshLabels();
        this.syncCfg();
    }

    private void refreshLabels() {
        if (this.altLabelBtn != null) this.altLabelBtn.setMessage(Component.literal(this.cfg.cruiseAlt + com.stxmods.airwar.client.ui.L.t(" м", " m")));
        if (this.spdLabelBtn != null) this.spdLabelBtn.setMessage(Component.literal(this.cfg.speedPct + "%"));
        if (this.orbitLabelBtn != null) this.orbitLabelBtn.setMessage(Component.literal(this.cfg.orbitRadius + com.stxmods.airwar.client.ui.L.t(" м", " m")));
        if (this.rthLabelBtn != null) this.rthLabelBtn.setMessage(Component.literal(this.cfg.rthAlt + com.stxmods.airwar.client.ui.L.t(" м", " m")));
    }

    private void setHomeHere() {
        LocalPlayer p = Minecraft.getInstance().player;
        BlockPos hp = (this.selectedWp >= 0 && this.selectedWp < this.waypoints.size() && Screen.hasShiftDown())
                ? this.waypoints.get(this.selectedWp)
                : (p != null ? p.blockPosition() : BlockPos.ZERO);
        this.cfg.home = hp;
        this.syncCfg();
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.FLIGHT_CMD, hp, "HOME"));
        this.setNotice("HOME: " + hp.getX() + " " + hp.getZ(), COL_OK);
    }

    private void fitRoute() {
        if (this.waypoints.isEmpty()) {
            return;
        }
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : this.waypoints) {
            minX = Math.min(minX, p.getX());
            maxX = Math.max(maxX, p.getX());
            minZ = Math.min(minZ, p.getZ());
            maxZ = Math.max(maxZ, p.getZ());
        }
        if (this.cfg.home != null) {
            minX = Math.min(minX, this.cfg.home.getX());
            maxX = Math.max(maxX, this.cfg.home.getX());
            minZ = Math.min(minZ, this.cfg.home.getZ());
            maxZ = Math.max(maxZ, this.cfg.home.getZ());
        }
        this.centerX = (minX + maxX) / 2;
        this.centerZ = (minZ + maxZ) / 2;
        int span = Math.max(maxX - minX, maxZ - minZ) + 80;
        for (int i = 0; i < ZOOM_LEVELS.length; i++) {
            this.zoomIdx = i;
            if (TEX_SIZE * ZOOM_LEVELS[i] >= span) {
                break;
            }
        }
        this.bigNeedsRebuild = true;
    }

    private void applyManual() {
        LocalPlayer p = Minecraft.getInstance().player;
        String[] parts = this.coordBox.getValue().trim().split("[^-0-9]+");
        int[] nums = new int[3];
        int count = 0;
        for (String s : parts) {
            if (s.isEmpty() || s.equals("-")) continue;
            try {
                if (count < 3) nums[count] = Integer.parseInt(s);
                count++;
            } catch (NumberFormatException e) {
                count = -100;
                break;
            }
        }
        if (count != 2 && count != 3) {
            this.setNotice(com.stxmods.airwar.client.ui.L.t("Неверные координаты", "Invalid coordinates"), COL_ERR);
            return;
        }
        int x = nums[0];
        int y = count == 3 ? nums[1] : (p != null ? p.getBlockY() : 64);
        int z = count == 3 ? nums[2] : nums[1];
        BlockPos pos = new BlockPos(x, y, z);
        if (this.waypoints.size() >= RouteStore.MAX_WAYPOINTS) {
            this.setNotice(com.stxmods.airwar.client.ui.L.t("Макс. точек: ", "Max points: ") + RouteStore.MAX_WAYPOINTS, COL_ERR);
            return;
        }
        this.waypoints.add(pos);
        this.selectedWp = this.waypoints.size() - 1;
        this.centerX = x;
        this.centerZ = z;
        this.bigNeedsRebuild = true;
        this.syncRoute();
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_TARGET, pos, this.hand.name()));
        this.setNotice("WP" + this.waypoints.size() + ": " + x + " " + z, COL_OK);
    }

    private void launch(boolean manual) {
        if (ModDataComponents.get(this.remote(), ModDataComponents.LINKED_FLIGHT) != null) {
            ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.LAUNCH, BlockPos.ZERO, this.hand.name()));
            this.onClose();
            return;
        }
        if (!manual && this.waypoints.isEmpty()) {
            this.setNotice(com.stxmods.airwar.client.ui.L.t("Добавьте точку маршрута!", "Add a waypoint first!"), COL_ERR);
            return;
        }
        this.requireTarget = !manual;
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_REQUIRE_TARGET, BlockPos.ZERO, this.requireTarget ? "1" : "0"));
        this.syncCfg();
        if (!this.waypoints.isEmpty()) {
            this.syncRoute();
            BlockPos first = this.waypoints.get(0);
            ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_TARGET, first, this.hand.name()));
        }
        ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.LAUNCH, BlockPos.ZERO, this.hand.name()));
        this.onClose();
    }

    private void rebuildBigMap() {
        if (this.minecraft == null || this.minecraft.level == null || this.bigTex == null) {
            return;
        }
        NativeImage img = this.bigTex.getPixels();
        if (img == null) {
            return;
        }
        int step = this.bpp();
        int half = TEX_SIZE / 2;
        ClientLevel lvl = this.minecraft.level;
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < TEX_SIZE; i++) {
            for (int j = 0; j < TEX_SIZE; j++) {
                int wx = this.centerX + (i - half) * step;
                int wz = this.centerZ + (j - half) * step;
                int h = lvl.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
                if (h <= lvl.getMinBuildHeight() + 1) {
                    img.setPixelRGBA(i, j, Theme.map(0xFF0E1821));
                    continue;
                }
                mpos.set(wx, h - 1, wz);
                MapColor mc = lvl.getBlockState(mpos).getMapColor((BlockGetter)lvl, mpos);
                if (mc == MapColor.NONE) {
                    img.setPixelRGBA(i, j, Theme.map(0xFF0E1821));
                    continue;
                }
                int hNorth = lvl.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz - step);
                MapColor.Brightness br = h > hNorth ? MapColor.Brightness.HIGH : (h < hNorth ? MapColor.Brightness.LOW : MapColor.Brightness.NORMAL);
                img.setPixelRGBA(i, j, mc.calculateRGBColor(br));
            }
        }
        this.bigTex.upload();
    }

    private double worldToScreenX(double wx) {
        double pxPerBlock = (double)this.mapSize / (double)(TEX_SIZE * this.bpp());
        return this.mapX + this.mapSize * 0.5 + (wx - this.centerX) * pxPerBlock;
    }

    private double worldToScreenY(double wz) {
        double pxPerBlock = (double)this.mapSize / (double)(TEX_SIZE * this.bpp());
        return this.mapY + this.mapSize * 0.5 + (wz - this.centerZ) * pxPerBlock;
    }

    @Nullable
    private BlockPos screenToWorld(double sx, double sy) {
        if (sx < this.mapX || sx >= this.mapX + this.mapSize || sy < this.mapY || sy >= this.mapY + this.mapSize) {
            return null;
        }
        if (this.minecraft == null || this.minecraft.level == null) {
            return null;
        }
        double blocksPerScreenPx = (double)(TEX_SIZE * this.bpp()) / (double)this.mapSize;
        int wx = this.centerX + (int)Math.round((sx - this.mapX - this.mapSize * 0.5) * blocksPerScreenPx);
        int wz = this.centerZ + (int)Math.round((sy - this.mapY - this.mapSize * 0.5) * blocksPerScreenPx);
        int wy = this.minecraft.level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz);
        return new BlockPos(wx, wy, wz);
    }

    private int findWpAt(double mx, double my) {
        for (int i = 0; i < this.waypoints.size(); i++) {
            BlockPos p = this.waypoints.get(i);
            double sx = this.worldToScreenX(p.getX());
            double sy = this.worldToScreenY(p.getZ());
            if (Math.abs(mx - sx) <= 7 && Math.abs(my - sy) <= 7) {
                return i;
            }
        }
        return -1;
    }

    private double maxFlightRangeBlocks() {
        double ticks = AirSystemConfig.droneFlightTicks();
        double blocksPerTick = 0.72 * (this.cfg.speedPct / 100.0);
        return Math.max(250.0, ticks * blocksPerTick * 0.85);
    }

    private double totalRouteDistance() {
        if (this.waypoints.isEmpty()) return 0.0;
        double total = 0.0;
        BlockPos prev = this.cfg.home;
        for (BlockPos wp : this.waypoints) {
            if (prev != null) {
                total += Math.hypot(wp.getX() - prev.getX(), wp.getZ() - prev.getZ());
            }
            prev = wp;
        }
        if (this.cfg.routeMode == RouteStore.MODE_LOOP && this.waypoints.size() > 1) {
            BlockPos a = this.waypoints.get(this.waypoints.size() - 1);
            BlockPos b = this.waypoints.get(0);
            total += Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
        } else if (this.cfg.routeMode == RouteStore.MODE_RTL && this.cfg.home != null) {
            BlockPos last = this.waypoints.get(this.waypoints.size() - 1);
            total += Math.hypot(last.getX() - this.cfg.home.getX(), last.getZ() - this.cfg.home.getZ());
        }
        return total;
    }

    @Override
    public void tick() {
        if (this.launchButton != null && this.manualButton != null) {
            boolean inFlight = ModDataComponents.get(this.remote(), ModDataComponents.LINKED_FLIGHT) != null;
            this.launchButton.setMessage(Component.literal(inFlight ? com.stxmods.airwar.client.ui.L.t("Камера", "Camera") : com.stxmods.airwar.client.ui.L.t("Старт автопилота", "Start autopilot")));
            this.launchButton.active = inFlight || !this.waypoints.isEmpty();
            this.manualButton.setMessage(Component.literal(inFlight ? com.stxmods.airwar.client.ui.L.t("Вкл. автопилот", "Autopilot on") : com.stxmods.airwar.client.ui.L.t("Старт вручную", "Manual start")));
        }
        if (this.bigNeedsRebuild) {
            this.bigNeedsRebuild = false;
            this.rebuildBigMap();
        }
        // Record live drone trails
        for (ClientDroneStore.ClientDrone d : ClientDroneStore.drones()) {
            Deque<Vec3> q = DRONE_TRAILS.computeIfAbsent(d.netId(), k -> new ArrayDeque<>());
            Vec3 pos = d.position();
            if (q.isEmpty() || q.peekLast().distanceToSqr(pos) > 36.0) {
                q.addLast(pos);
                while (q.size() > 48) {
                    q.pollFirst();
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 1 && mx >= this.mapX && mx < this.mapX + this.mapSize && my >= this.mapY && my < this.mapY + this.mapSize) {
            this.panning = true;
            this.panMouseX = mx;
            this.panMouseY = my;
            this.panStartX = this.centerX;
            this.panStartZ = this.centerZ;
            return true;
        }
        if (btn == 0 && mx >= this.mapX && mx < this.mapX + this.mapSize && my >= this.mapY && my < this.mapY + this.mapSize) {
            int hit = this.findWpAt(mx, my);
            if (hit >= 0) {
                if (Screen.hasShiftDown() && !this.routeLocked) {
                    this.waypoints.remove(hit);
                    this.selectedWp = Math.min(hit, this.waypoints.size() - 1);
                    this.syncRoute();
                    this.setNotice(com.stxmods.airwar.client.ui.L.t("WP удалена", "WP removed"), COL_WARN);
                } else {
                    this.selectedWp = hit;
                    this.dragIndex = this.routeLocked ? -1 : hit;
                    this.dragged = false;
                    BlockPos p = this.waypoints.get(hit);
                    this.coordBox.setValue(p.getX() + " " + p.getY() + " " + p.getZ());
                    this.setNotice(com.stxmods.airwar.client.ui.L.t("Выбрана WP", "Selected WP") + (hit + 1), COL_ACCENT);
                }
                return true;
            }
            if (this.routeLocked) {
                this.setNotice(com.stxmods.airwar.client.ui.L.t("Редактирование заблокировано", "Editing locked"), COL_WARN);
                return true;
            }
            BlockPos world = this.screenToWorld(mx, my);
            if (world != null) {
                if (this.waypoints.size() >= RouteStore.MAX_WAYPOINTS) {
                    this.setNotice(com.stxmods.airwar.client.ui.L.t("Макс. точек: ", "Max points: ") + RouteStore.MAX_WAYPOINTS, COL_ERR);
                    return true;
                }
                this.waypoints.add(world);
                this.selectedWp = this.waypoints.size() - 1;
                this.coordBox.setValue(world.getX() + " " + world.getY() + " " + world.getZ());
                this.syncRoute();
                if (this.waypoints.size() == 1) {
                    ModNetwork.sendToServer(new RemoteActionPayload(RemoteActionPayload.SET_TARGET, world, this.hand.name()));
                }
                this.setNotice("+WP" + this.waypoints.size() + " (" + world.getX() + ", " + world.getZ() + ")", COL_OK);
                return true;
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (btn == 0 && this.dragIndex >= 0 && this.dragIndex < this.waypoints.size()) {
            BlockPos place = this.screenToWorld(mx, my);
            if (place != null && Math.abs(dx) + Math.abs(dy) > 0.0) {
                this.waypoints.set(this.dragIndex, place);
                this.dragged = true;
            }
            return true;
        }
        if (this.panning && btn == 1) {
            double blocksPerScreenPx = (double)(TEX_SIZE * this.bpp()) / (double)this.mapSize;
            this.centerX = this.panStartX - (int)Math.round((mx - this.panMouseX) * blocksPerScreenPx);
            this.centerZ = this.panStartZ - (int)Math.round((my - this.panMouseY) * blocksPerScreenPx);
            this.bigNeedsRebuild = true;
            return true;
        }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        if (btn == 0 && this.dragIndex >= 0) {
            if (this.dragged) {
                this.syncRoute();
                this.setNotice(com.stxmods.airwar.client.ui.L.t("Точка перемещена", "Point moved"), COL_OK);
            }
            this.dragIndex = -1;
        }
        if (btn == 1) {
            this.panning = false;
        }
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        int prev = this.zoomIdx;
        this.zoomIdx = Mth.clamp(this.zoomIdx - (int)Math.signum(delta), 0, ZOOM_LEVELS.length - 1);
        if (prev != this.zoomIdx) {
            this.bigNeedsRebuild = true;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if ((key == 257 || key == 335) && this.coordBox != null && this.coordBox.isFocused()) {
            this.applyManual();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void renderBackground(GuiGraphics g) {
        g.fill(0, 0, this.width, this.height, 0xCC060A0F);
        // Top HUD bar
        g.fill(this.leftPanelX, 4, this.rightPanelX + this.panelW, 26, COL_PANEL);
        g.fill(this.leftPanelX, 4, this.rightPanelX + this.panelW, 6, COL_ACCENT);
        // Left panel
        g.fill(this.leftPanelX - 1, this.mapY - 1, this.leftPanelX + this.panelW + 1, this.mapY + this.mapSize + 1, COL_BORDER);
        g.fill(this.leftPanelX, this.mapY, this.leftPanelX + this.panelW, this.mapY + this.mapSize, COL_BG);
        g.fill(this.leftPanelX, this.mapY, this.leftPanelX + this.panelW, this.mapY + 2, COL_ACCENT);
        // Right panel
        g.fill(this.rightPanelX - 1, this.mapY - 1, this.rightPanelX + this.panelW + 1, this.mapY + this.mapSize + 1, COL_BORDER);
        g.fill(this.rightPanelX, this.mapY, this.rightPanelX + this.panelW, this.mapY + this.mapSize, COL_BG);
        g.fill(this.rightPanelX, this.mapY, this.rightPanelX + this.panelW, this.mapY + 2, COL_ACCENT);
        // Map border
        g.fill(this.mapX - 2, this.mapY - 2, this.mapX + this.mapSize + 2, this.mapY + this.mapSize + 2, COL_BORDER);
        g.fill(this.mapX - 1, this.mapY - 1, this.mapX + this.mapSize + 1, this.mapY + this.mapSize + 1, 0xFF000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        this.renderBackground(g);

        // Draw terrain map texture
        if (this.bigTexId != null) {
            g.blit(this.bigTexId, this.mapX, this.mapY, this.mapSize, this.mapSize, 0.0f, 0.0f, TEX_SIZE, TEX_SIZE, TEX_SIZE, TEX_SIZE);
        }

        // Clip all map overlays inside map viewport
        g.enableScissor(this.mapX, this.mapY, this.mapX + this.mapSize, this.mapY + this.mapSize);
        if (this.layerMode == 0) {
            this.drawTacticalGrid(g);
        }
        if (this.layerMode <= 1) {
            this.drawRangeRings(g);
            this.drawDroneTrails(g);
            this.drawRoute(g);
        }
        this.drawHomeAndPlayer(g);
        this.drawLiveDrones(g);
        this.drawCrosshair(g, mx, my);
        g.disableScissor();

        // Compass rose corner badge
        if (this.layerMode == 0) {
            int cx = this.mapX + this.mapSize - 18;
            int cy = this.mapY + 18;
            g.fill(cx - 12, cy - 12, cx + 12, cy + 12, 0xAA0A1219);
            g.drawCenteredString(this.font, "N", cx, cy - 11, COL_ERR);
            g.drawCenteredString(this.font, "S", cx, cy + 4, COL_MUTED);
            g.drawString(this.font, "W", cx - 10, cy - 3, COL_MUTED, false);
            g.drawString(this.font, "E", cx + 6, cy - 3, COL_MUTED, false);
        }

        // Panel headers
        // group titles of the left panel
        String[] groups = {com.stxmods.airwar.client.ui.L.t("Запуск", "Launch"), com.stxmods.airwar.client.ui.L.t("Задание", "Mission"), com.stxmods.airwar.client.ui.L.t("Маршрут", "Route"), com.stxmods.airwar.client.ui.L.t("Команды", "Commands")};
        for (int i = 0; i < groups.length; i++) {
            g.drawString(this.font, groups[i], this.leftPanelX + 6, this.sectionY[i] + 1, COL_ACCENT, false);
        }
        g.drawString(this.font, Component.translatable("screen.airwar.ap.panel_setup"), this.rightPanelX + 6, this.mapY + 4, COL_ACCENT, false);

        // Top HUD telemetry bar
        this.renderTopHud(g);
        int labelY = this.mapY + 15;
        for (String label : new String[]{com.stxmods.airwar.client.ui.L.t("Высота полёта (м)", "Flight height (m)"), com.stxmods.airwar.client.ui.L.t("Скорость полёта (%)", "Flight speed (%)"), com.stxmods.airwar.client.ui.L.t("Радиус разворота (м)", "Turn radius (m)"), com.stxmods.airwar.client.ui.L.t("Высота домой (м)", "Return height (m)")}) {
            g.drawString(this.font, label, this.rightPanelX + 6, labelY, COL_TEXT, false);
            labelY += 27;
        }

        // Bottom info bar
        this.renderBottomBar(g, mx, my);

        // Render widgets (buttons & coordBox) on top — skip WorldMapScreen.render
        for (var r : this.renderables) {
            r.render(g, mx, my, pt);
        }
    }

    private void renderTopHud(GuiGraphics g) {
        double dist = this.totalRouteDistance();
        double maxR = this.maxFlightRangeBlocks();
        int etaSec = (int)Math.round(dist / Math.max(4.0, 14.4 * (this.cfg.speedPct / 100.0)));
        int rangeCol = dist <= maxR * 0.55 ? COL_OK : (dist <= maxR ? COL_WARN : COL_ERR);
        String range = dist <= maxR * 0.55 ? com.stxmods.airwar.client.ui.L.t("хватает", "enough") : (dist <= maxR ? com.stxmods.airwar.client.ui.L.t("на пределе", "at the limit") : com.stxmods.airwar.client.ui.L.t("не хватит", "not enough"));
        g.drawString(this.font, String.format(com.stxmods.airwar.client.ui.L.t("Точки: %d/%d  Путь: %d м  Время: %02d:%02d", "Points: %d/%d  Path: %d m  Time: %02d:%02d"), this.waypoints.size(), RouteStore.MAX_WAYPOINTS,
                (int)Math.round(dist), etaSec / 60, etaSec % 60), this.leftPanelX + 8, 8, COL_TEXT, false);
        g.drawString(this.font, com.stxmods.airwar.client.ui.L.t("Топливо: ", "Fuel: ") + range, this.leftPanelX + 8, 17, rangeCol, false);
    }

    private void renderBottomBar(GuiGraphics g, int mx, int my) {
        int by = this.mapY + this.mapSize + 7;
        if (System.currentTimeMillis() < this.noticeUntil) {
            g.drawCenteredString(this.font, this.noticeText, this.width / 2, by, this.noticeColor);
            return;
        }
        BlockPos hover = this.screenToWorld(mx, my);
        if (hover != null) {
            String extra = "";
            if (this.cfg.home != null) {
                double dx = hover.getX() - this.cfg.home.getX();
                double dz = hover.getZ() - this.cfg.home.getZ();
                int d = (int)Math.round(Math.hypot(dx, dz));
                int hdg = (int)Math.round((Math.toDegrees(Math.atan2(dx, -dz)) + 360.0) % 360.0);
                extra = String.format("  |  %dm  HDG %03d°", d, hdg);
            }
            g.drawCenteredString(this.font, "X:" + hover.getX() + " Y:" + hover.getY() + " Z:" + hover.getZ() + extra, this.width / 2, by, COL_TEXT);
        } else {
            g.drawCenteredString(this.font, com.stxmods.airwar.client.ui.L.t("ЛКМ: точка / тянуть  |  Shift+ЛКМ: удалить  |  ПКМ: карта  |  Колесо: зум", "LMB: point / drag  |  Shift+LMB: delete  |  RMB: map  |  Wheel: zoom"), this.width / 2, by, COL_MUTED);
        }
    }

    private void drawTacticalGrid(GuiGraphics g) {
        int stepBlocks = this.bpp() <= 2 ? 64 : (this.bpp() == 4 ? 128 : 256);
        int halfSpan = (TEX_SIZE * this.bpp()) / 2;
        int startX = ((this.centerX - halfSpan) / stepBlocks) * stepBlocks;
        int startZ = ((this.centerZ - halfSpan) / stepBlocks) * stepBlocks;
        for (int wx = startX; wx <= this.centerX + halfSpan; wx += stepBlocks) {
            int sx = (int)Math.round(this.worldToScreenX(wx));
            if (sx >= this.mapX && sx < this.mapX + this.mapSize) {
                g.fill(sx, this.mapY, sx + 1, this.mapY + this.mapSize, 0x2688C8FF);
                g.drawString(this.font, String.valueOf(wx), sx + 2, this.mapY + 2, 0x77A8D8FF, false);
            }
        }
        for (int wz = startZ; wz <= this.centerZ + halfSpan; wz += stepBlocks) {
            int sy = (int)Math.round(this.worldToScreenY(wz));
            if (sy >= this.mapY && sy < this.mapY + this.mapSize) {
                g.fill(this.mapX, sy, this.mapX + this.mapSize, sy + 1, 0x2688C8FF);
                g.drawString(this.font, String.valueOf(wz), this.mapX + 2, sy + 2, 0x77A8D8FF, false);
            }
        }
    }

    private void drawRangeRings(GuiGraphics g) {
        BlockPos origin = this.cfg.home != null ? this.cfg.home : (this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.blockPosition() : null);
        if (origin == null) return;
        double maxR = this.maxFlightRangeBlocks();
        this.drawCircle(g, origin.getX(), origin.getZ(), maxR * 0.5, 0x7738E58C, true);
        this.drawCircle(g, origin.getX(), origin.getZ(), maxR, 0x88FFC845, true);
        this.drawCircle(g, origin.getX(), origin.getZ(), AirSystemConfig.controlRange(), 0x6639C5FF, true);
    }

    private void drawCircle(GuiGraphics g, double wx, double wz, double radiusBlocks, int color, boolean dashed) {
        int segs = 64;
        for (int i = 0; i < segs; i++) {
            if (dashed && (i & 1) == 1) continue;
            double a = (Math.PI * 2.0 * i) / segs;
            int sx = (int)Math.round(this.worldToScreenX(wx + Math.cos(a) * radiusBlocks));
            int sy = (int)Math.round(this.worldToScreenY(wz + Math.sin(a) * radiusBlocks));
            if (sx >= this.mapX && sx < this.mapX + this.mapSize && sy >= this.mapY && sy < this.mapY + this.mapSize) {
                g.fill(sx, sy, sx + 2, sy + 2, color);
            }
        }
    }

    private void drawDroneTrails(GuiGraphics g) {
        for (Deque<Vec3> trail : DRONE_TRAILS.values()) {
            Vec3 prev = null;
            for (Vec3 cur : trail) {
                if (prev != null) {
                    this.drawLine(g,
                            (int)Math.round(this.worldToScreenX(prev.x)),
                            (int)Math.round(this.worldToScreenY(prev.z)),
                            (int)Math.round(this.worldToScreenX(cur.x)),
                            (int)Math.round(this.worldToScreenY(cur.z)),
                            0x88FF9F43, false);
                }
                prev = cur;
            }
        }
    }

    private void drawRoute(GuiGraphics g) {
        if (this.waypoints.isEmpty()) return;
        double maxR = this.maxFlightRangeBlocks();
        double accum = 0.0;

        // Line from HOME to WP1
        if (this.cfg.home != null) {
            BlockPos first = this.waypoints.get(0);
            accum += Math.hypot(first.getX() - this.cfg.home.getX(), first.getZ() - this.cfg.home.getZ());
            int col = accum <= maxR * 0.55 ? COL_OK : (accum <= maxR ? COL_WARN : COL_ERR);
            this.drawLine(g,
                    (int)Math.round(this.worldToScreenX(this.cfg.home.getX())),
                    (int)Math.round(this.worldToScreenY(this.cfg.home.getZ())),
                    (int)Math.round(this.worldToScreenX(first.getX())),
                    (int)Math.round(this.worldToScreenY(first.getZ())),
                    col, true);
        }

        // Consecutive straight route segments A -> B -> C -> ...
        for (int i = 0; i < this.waypoints.size() - 1; i++) {
            BlockPos a = this.waypoints.get(i);
            BlockPos b = this.waypoints.get(i + 1);
            accum += Math.hypot(b.getX() - a.getX(), b.getZ() - a.getZ());
            boolean over = accum > maxR;
            int col = accum <= maxR * 0.55 ? COL_ACCENT : (over ? COL_ERR : COL_WARN);
            int x1 = (int)Math.round(this.worldToScreenX(a.getX()));
            int y1 = (int)Math.round(this.worldToScreenY(a.getZ()));
            int x2 = (int)Math.round(this.worldToScreenX(b.getX()));
            int y2 = (int)Math.round(this.worldToScreenY(b.getZ()));
            this.drawLine(g, x1, y1, x2, y2, col, over);
            // Midpoint direction marker
            int mx = (x1 + x2) / 2;
            int my = (y1 + y2) / 2;
            g.fill(mx - 2, my - 2, mx + 2, my + 2, col);
        }

        // Loop or RTL closing line
        if (this.cfg.routeMode == RouteStore.MODE_LOOP && this.waypoints.size() > 1) {
            BlockPos a = this.waypoints.get(this.waypoints.size() - 1);
            BlockPos b = this.waypoints.get(0);
            this.drawLine(g,
                    (int)Math.round(this.worldToScreenX(a.getX())),
                    (int)Math.round(this.worldToScreenY(a.getZ())),
                    (int)Math.round(this.worldToScreenX(b.getX())),
                    (int)Math.round(this.worldToScreenY(b.getZ())),
                    COL_LOOP, true);
        } else if (this.cfg.routeMode == RouteStore.MODE_RTL && this.cfg.home != null) {
            BlockPos last = this.waypoints.get(this.waypoints.size() - 1);
            this.drawLine(g,
                    (int)Math.round(this.worldToScreenX(last.getX())),
                    (int)Math.round(this.worldToScreenY(last.getZ())),
                    (int)Math.round(this.worldToScreenX(this.cfg.home.getX())),
                    (int)Math.round(this.worldToScreenY(this.cfg.home.getZ())),
                    COL_OK, true);
        }

        // Numbered waypoint pins
        for (int i = 0; i < this.waypoints.size(); i++) {
            BlockPos wp = this.waypoints.get(i);
            int sx = (int)Math.round(this.worldToScreenX(wp.getX()));
            int sy = (int)Math.round(this.worldToScreenY(wp.getZ()));
            boolean sel = i == this.selectedWp;
            if (sel) {
                g.fill(sx - 6, sy - 6, sx + 7, sy + 7, 0x8839C5FF);
            }
            g.fill(sx - 4, sy - 4, sx + 5, sy + 5, 0xFF0A1118);
            g.fill(sx - 3, sy - 3, sx + 4, sy + 4, i == 0 ? COL_OK : (sel ? COL_WARN : COL_ACCENT));
            g.drawString(this.font, String.valueOf(i + 1), sx + 6, sy - 4, COL_TEXT, true);
        }
    }

    private void drawHomeAndPlayer(GuiGraphics g) {
        if (this.cfg.home != null) {
            int hx = (int)Math.round(this.worldToScreenX(this.cfg.home.getX()));
            int hy = (int)Math.round(this.worldToScreenY(this.cfg.home.getZ()));
            g.fill(hx - 4, hy - 4, hx + 5, hy + 5, COL_OK);
            g.fill(hx - 2, hy - 2, hx + 3, hy + 3, 0xFF061015);
            g.drawString(this.font, "H", hx + 6, hy - 4, COL_OK, true);
        }
        if (this.minecraft != null && this.minecraft.player != null) {
            BlockPos p = this.minecraft.player.blockPosition();
            int px = (int)Math.round(this.worldToScreenX(p.getX()));
            int py = (int)Math.round(this.worldToScreenY(p.getZ()));
            g.fill(px - 3, py - 3, px + 4, py + 4, 0xFFFFFFFF);
            g.fill(px - 2, py - 2, px + 3, py + 3, 0xFF1D9BF0);
        }
    }

    private void drawLiveDrones(GuiGraphics g) {
        for (ClientDroneStore.ClientDrone d : ClientDroneStore.drones()) {
            Vec3 pos = d.position();
            int sx = (int)Math.round(this.worldToScreenX(pos.x));
            int sy = (int)Math.round(this.worldToScreenY(pos.z));
            double rad = Math.toRadians(d.lerpYaw(1.0f));
            int nx = sx + (int)Math.round(-Math.sin(rad) * 9.0);
            int ny = sy + (int)Math.round(Math.cos(rad) * 9.0);
            this.drawLine(g, sx, sy, nx, ny, 0xFFFF9F43, false);
            g.fill(sx - 3, sy - 3, sx + 4, sy + 4, 0xFFFF5555);
            g.fill(sx - 1, sy - 1, sx + 2, sy + 2, 0xFFFFFFFF);
            g.drawString(this.font, "UAV", sx + 5, sy - 4, 0xFFFFD166, true);
        }
    }

    private void drawCrosshair(GuiGraphics g, int mx, int my) {
        if (mx < this.mapX || mx >= this.mapX + this.mapSize || my < this.mapY || my >= this.mapY + this.mapSize) {
            return;
        }
        g.fill(mx - 8, my, mx + 9, my + 1, 0x66FFFFFF);
        g.fill(mx, my - 8, mx + 1, my + 9, 0x66FFFFFF);
    }

    private void drawLine(GuiGraphics g, int x0, int y0, int x1, int y1, int color, boolean dashed) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int step = 0;
        int maxSteps = 1200;
        while (step++ < maxSteps) {
            if (!dashed || ((step / 4) % 2 == 0)) {
                g.fill(x0, y0, x0 + 2, y0 + 2, color);
            }
            if (x0 == x1 && y0 == y1) break;
            int e2 = err * 2;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
    }

    @Override
    public void removed() {
        if (this.bigTexId != null && this.minecraft != null) {
            this.minecraft.getTextureManager().release(this.bigTexId);
            this.bigTexId = null;
        }
        if (this.bigTex != null) {
            this.bigTex.close();
            this.bigTex = null;
        }
        super.removed();
    }
}
