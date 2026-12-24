/*
 * AirWar - based on Project AirSystem
 * Copyright (C) RBXLU (Project AirSystem)
 * Modifications Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Vec3i
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.phys.Vec3
 *  com.rbxlu.airsystem.network.ModNetwork
 *  org.lwjgl.glfw.GLFW
 */
package com.rbxlu.airsystem.client.screen;

import com.stxmods.airwar.client.KeyBinds;
import com.mojang.blaze3d.systems.RenderSystem;
import com.stxmods.airwar.chuika.ChuikaClient;
import com.stxmods.airwar.chuika.JamClient;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.ClientTelemetry;
import com.stxmods.airwar.client.FeedUi;
import com.stxmods.airwar.client.FlightMode;
import com.stxmods.airwar.client.HornetClient;
import com.stxmods.airwar.client.KeyboardAcroClient;
import com.stxmods.airwar.client.MouseAcro;
import com.stxmods.airwar.client.PadInput;
import com.stxmods.airwar.client.Theme;
import com.stxmods.airwar.content.drone.CargoStore;
import com.rbxlu.airsystem.content.drone.DroneKind;
import com.stxmods.airwar.content.drone.QuadSpec;
import com.rbxlu.airsystem.content.item.RemoteControlItem;
import com.rbxlu.airsystem.network.payload.DroneCommandPayload;
import com.rbxlu.airsystem.network.payload.DroneInputPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import com.stxmods.airwar.util.AcroQuat;
import com.rbxlu.airsystem.util.AirSystemConfig;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import com.rbxlu.airsystem.network.ModNetwork;
import org.lwjgl.glfw.GLFW;

public class DroneFeedScreen
extends Screen {
    private static final int HUD_COLOR = -9444753;
    private static final int HUD_DIM = -12809156;
    private static final int WARN_COLOR = -43691;
    private final int netId;
    private Button manualButton;
    private Button lookButton;
    private Button landButton;
    private int lastInputMask = -1;
    private boolean freeLook;
    @Nullable
    private Boolean angleMode;
    private int missingTicks;
    private Button destructButton;
    private long destructArmed;

    public DroneFeedScreen(int n) {
        super((Component)Component.translatable((String)"screen.airwar.drone_feed"));
        this.netId = n;
    }

    public boolean freeLook() {
        return this.freeLook;
    }

    private boolean angleMode(ClientDroneStore.ClientDrone clientDrone) {
        if (this.angleMode == null) {
            QuadSpec quadSpec = QuadSpec.of(clientDrone.kind());
            this.angleMode = quadSpec != null && quadSpec.selfLevel();
        }
        return this.angleMode;
    }

    @Nullable
    public int netId() {
        return this.netId;
    }

    private ClientDroneStore.ClientDrone lastSeen;
    private int goneTicks;
    public boolean signalLost;

    public ClientDroneStore.ClientDrone drone() {
        ClientDroneStore.ClientDrone now = ClientDroneStore.byNetId(this.netId);
        if (now != null) {
            this.lastSeen = now;
        }
        return this.lastSeen;
    }

    protected void init() {
        boolean bl;
        int n = this.width / 2;
        this.manualButton = com.stxmods.airwar.client.ui.FlatButton.flat((Component)this.manualLabel(), button -> this.command(0)).bounds(n - 80, 8, 160, 20).build();
        this.addRenderableWidget(this.manualButton);
        ClientDroneStore.ClientDrone clientDrone = this.drone();
        boolean bl2 = bl = clientDrone != null && (clientDrone.kind().hasWarhead() || clientDrone.kind().getRole() == DroneKind.Role.STRIKE || clientDrone.kind() == DroneKind.BABA_YAGA);
        if (bl) {
            this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)(clientDrone.kind() == DroneKind.BABA_YAGA ? "screen.airwar.feed.drop" : "screen.airwar.feed.strike")), button -> this.command(1)).bounds(n + 84, 8, 70, 20).build());
        }
        if (clientDrone != null && clientDrone.kind() == DroneKind.BABA_YAGA) {
            this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"screen.airwar.feed.strike"), button -> this.command(8)).bounds(n + 84, 56, 70, 20).build());
        }
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"screen.airwar.feed.disconnect"), button -> this.pendingClose = true).bounds(n - 154, 8, 70, 20).build());
        if (clientDrone != null && clientDrone.kind().canRecover()) {
            this.landButton = com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"screen.airwar.feed.land"), button -> this.command(4)).bounds(n - 154, 32, 70, 20).build();
            this.addRenderableWidget(this.landButton);
        }
        this.lookButton = com.stxmods.airwar.client.ui.FlatButton.flat((Component)this.lookLabel(), button -> {
            com.stxmods.airwar.client.GimbalCam.toggle(this, this.drone());
            button.setMessage(this.lookLabel());
        }).bounds(n + 84, 32, 70, 20).build();
        this.addRenderableWidget(this.lookButton);
        this.lookButton.visible = this.drone() == null || !this.drone().kind().getId().startsWith("fpv");
        this.destructButton = com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"screen.airwar.feed.self_destruct"), button -> {
            long l = System.currentTimeMillis();
            if (this.destructArmed != 0L && l - this.destructArmed < 3000L) {
                this.destructArmed = 0L;
                button.setMessage((Component)Component.translatable((String)"screen.airwar.feed.self_destruct"));
                this.command(3);
                return;
            }
            this.destructArmed = l;
            button.setMessage((Component)Component.translatable((String)"screen.airwar.feed.self_destruct_confirm"));
        }).bounds(n - 154, 56, 70, 20).build();
        this.addRenderableWidget(this.destructButton);
        FeedUi.arrange(this, this.font, this.width);
    }



    private Component manualLabel() {
        ClientDroneStore.ClientDrone clientDrone = this.drone();
        return Component.translatable((String)(clientDrone != null && clientDrone.manual() ? "screen.airwar.feed.manual_on" : "screen.airwar.feed.manual_off"));
    }

    private Component lookLabel() {
        return Component.translatable((String)(com.stxmods.airwar.client.GimbalCam.active() ? "screen.airwar.feed.look_free" : "screen.airwar.feed.look_locked"));
    }

    private void command(int n) {
        ModNetwork.sendToServer(new DroneCommandPayload(this.netId, n));
    }

    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics) {
    }

    private boolean pendingClose;

    public void tick() {
        if (this.lastSeen != null && ClientDroneStore.byNetId(this.netId) == null && ++this.goneTicks > 50) {
            this.onClose();
            return;
        }
        if (this.pendingClose) {
            this.pendingClose = false;
            this.onClose();
            return;
        }
        ClientDroneStore.ClientDrone clientDrone;
        com.stxmods.airwar.client.GimbalCam.tick(this, this.drone());
        HornetClient.tick(this.drone());
        FlightMode.screenTick();
      com.stxmods.airwar.client.PilotHud.tick(this, this.drone());
        if (this.destructArmed != 0L && System.currentTimeMillis() - this.destructArmed >= 3000L) {
            this.destructArmed = 0L;
            this.destructButton.setMessage((Component)Component.translatable((String)"screen.airwar.feed.self_destruct"));
        }
        if ((clientDrone = this.drone()) == null) {
            if (++this.missingTicks > 40) {
                this.onClose();
            }
            FeedUi.arrange(this, this.font, this.width);
            return;
        }
        this.missingTicks = 0;
        if (this.manualButton != null) {
            this.manualButton.setMessage(this.manualLabel());
            boolean bl = this.manualButton.active = !clientDrone.state().isRecovering();
        }
        if (this.landButton != null) {
            boolean bl = this.landButton.active = !clientDrone.state().isRecovering() && !clientDrone.engineDead();
        }
        if (!this.freeLook && this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.setYRot(clientDrone.lerpYaw(1.0f));
            this.minecraft.player.setXRot(clientDrone.lerpPitch(1.0f));
        }
        this.sendInput(clientDrone);
        FeedUi.arrange(this, this.font, this.width);
    }

    private void sendInput(ClientDroneStore.ClientDrone clientDrone) {
        if (ChuikaClient.isChuika(this)) {
            return;
        }
        if (!clientDrone.manual() || this.minecraft == null) {
            if (this.lastInputMask != 0) {
                this.lastInputMask = 0;
                ModNetwork.sendToServer(new DroneInputPayload(this.netId, 0));
            }
            return;
        }
        long l = this.minecraft.getWindow().getWindow();
        int n = 0;
        boolean quad = QuadSpec.of(clientDrone.kind()) != null;
        if (PadInput.keyDown(l, KeyBinds.get(KeyBinds.move(quad, 0)))) {
            n |= 1;
        }
        if (PadInput.keyDown(l, KeyBinds.get(KeyBinds.move(quad, 2)))) {
            n |= 4;
        }
        if (PadInput.keyDown(l, KeyBinds.get(KeyBinds.move(quad, 1)))) {
            n |= 2;
        }
        if (PadInput.keyDown(l, KeyBinds.get(KeyBinds.move(quad, 3)))) {
            n |= 8;
        }
        if (PadInput.keyDown(l, KeyBinds.get(KeyBinds.move(quad, 4)))) {
            n |= 0x10;
        }
        if (PadInput.keyDown(l, KeyBinds.get(KeyBinds.move(quad, 5)))) {
            n |= 0x20;
        }
        if (PadInput.keyDown(l, KeyBinds.get(KeyBinds.move(quad, 6)))) {
            n |= 0x40;
        }
        if (PadInput.keyDown(l, KeyBinds.get(KeyBinds.move(quad, 7)))) {
            n |= 0x80;
        }
        if (this.angleMode(clientDrone)) {
            n |= 0x100;
        }
        if ((n = KeyboardAcroClient.tag(FlightMode.apply(n, clientDrone.lerpYaw(1.0f), clientDrone.lerpPitch(1.0f), (Object)clientDrone.kind(), this.netId), clientDrone)) != AcroQuat.force(this.lastInputMask, n)) {
            this.lastInputMask = n;
            ModNetwork.sendToServer(new DroneInputPayload(this.netId, n));
        }
    }

    private static boolean isKeyDown(long l, int n) {
        return GLFW.glfwGetKey((long)l, (int)n) == 1;
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        if (this.lookButton != null) this.lookButton.setMessage(this.lookLabel());
        com.stxmods.airwar.client.FeedWeather.render(guiGraphics, f);
        com.stxmods.airwar.client.ui.SignalLost.background(guiGraphics);
        if (com.stxmods.airwar.chuika.ChuikaClient.isChuika(this)) {
            for (net.minecraft.client.gui.components.events.GuiEventListener hideChild : this.children()) {
                if (hideChild instanceof net.minecraft.client.gui.components.AbstractWidget) {
                    ((net.minecraft.client.gui.components.AbstractWidget)hideChild).visible = false;
                    ((net.minecraft.client.gui.components.AbstractWidget)hideChild).active = false;
                }
            }
        }
        com.stxmods.airwar.client.PilotHud.buttons(this);
        super.render(guiGraphics, n, n2, f);
        if (com.stxmods.airwar.chuika.ChuikaClient.isChuika(this)) {
            guiGraphics.drawCenteredString(this.font, net.minecraft.network.chat.Component.translatable("screen.airwar.chuika.exit_hint"), this.width / 2, this.height - 13, 0xFFFFFFFF);
        }
        ClientDroneStore.ClientDrone clientDrone = this.drone();
        if (clientDrone == null) {
            FeedUi.hint(guiGraphics, this.font, (Component)Component.translatable((String)"screen.airwar.feed.no_signal").withStyle(ChatFormatting.BOLD), this.width / 2, this.height / 2, Theme.map(-43691));
            com.stxmods.airwar.client.ui.SignalLost.text(guiGraphics);
            return;
        }
        FlightMode.drawOverlay(guiGraphics, this.width, this.height, clientDrone);
        this.renderFrame(guiGraphics, clientDrone);
        this.renderTelemetry(guiGraphics, clientDrone);
        this.renderHeading(guiGraphics, clientDrone);
        this.renderReticle(guiGraphics);
        if (clientDrone.manual() && com.stxmods.airwar.content.drone.QuadSpec.of(clientDrone.kind()) != null) {
            this.renderSticks(guiGraphics, clientDrone);
         }
         com.stxmods.airwar.client.PilotHud.draw(guiGraphics, this.font, this.width, this.height, this, clientDrone);
        com.stxmods.airwar.client.ui.SignalLost.text(guiGraphics);
    }

    private void renderSticks(GuiGraphics guiGraphics, ClientDroneStore.ClientDrone clientDrone) {
        if (ChuikaClient.isChuika(this)) {
            return;
        }
        int n = this.width - 30 - 127;
        int n2 = 84;
        Component hintMode = Component.translatable((String)"screen.airwar.feed.hint_mode", (Object[])new Object[]{KeyBinds.name(KeyBinds.get(8))});
        float hintScale = 0.75f;
        int hintW = Math.round((float)this.font.width(hintMode) * hintScale);
        int hintX = Math.min(n + 92, this.width - 30 - hintW);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((float)hintX, (float)(n2 - 11), 0.0f);
        guiGraphics.pose().scale(hintScale, hintScale, 1.0f);
        if (com.stxmods.airwar.client.PilotPrefs.hints()) {
            guiGraphics.drawString(this.font, hintMode, 0, 0, Theme.map(-1184275));
        }
        guiGraphics.pose().popPose();
        this.line(guiGraphics, n, n2, "screen.airwar.feed.throttle", Math.round(Mth.clamp((float)clientDrone.throttle(), (float)0.0f, (float)1.0f) * 100.0f) + " %");
        this.line(guiGraphics, n, n2 + 11, "screen.airwar.feed.flight_mode", Component.translatable((String)(this.angleMode(clientDrone) ? FlightMode.angleKey() : MouseAcro.acroKey())).getString());
        int n3 = this.width - 30;
        int n4 = n2 + 26;
        int n5 = n4 + 60;
        guiGraphics.fill(n3 - 4, n4, n3, n5, Theme.map(-4934476));
        int n6 = n5 - Math.round(Mth.clamp((float)clientDrone.throttle(), (float)0.0f, (float)1.0f) * (float)(n5 - n4));
        guiGraphics.fill(n3 - 4, n6, n3, n5, Theme.map(-1184275));
    }

    private void renderFrame(GuiGraphics guiGraphics, ClientDroneStore.ClientDrone clientDrone) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(new ResourceLocation((String)"airwar", (String)"textures/gui/feed_vignette.png"), 0, 0, this.width, this.height, 0.0f, 0.0f, 512, 512, 512, 512);
        if (JamClient.locked()) {
            return;
        }
        int n = 24;
        int n2 = this.width - n;
        int n3 = this.height - n;
        int n4 = 22;
        this.drawCorner(guiGraphics, n, n, n4, 1, 1);
        this.drawCorner(guiGraphics, n2, n, n4, -1, 1);
        this.drawCorner(guiGraphics, n, n3, n4, 1, -1);
        this.drawCorner(guiGraphics, n2, n3, n4, -1, -1);
        if (clientDrone.age() / 10 % 2 == 0) {
            guiGraphics.fill(n + 4, n - -4, n + 10, n - -10, Theme.map(-43691));
        }
        guiGraphics.drawString(this.font, (Component)Component.literal((String)"REC"), n + 14, n - -3, Theme.map(-43691), false);
        guiGraphics.drawString(this.font, (Component)Component.translatable((String)clientDrone.kind().getTranslationKey()).withStyle(ChatFormatting.BOLD), n, n3 + 6, Theme.map(-1184275), false);
    }

    private void drawCorner(GuiGraphics guiGraphics, int n, int n2, int n3, int n4, int n5) {
        int n6 = 2;
        int n7 = n4 > 0 ? n : n - n3;
        int n8 = n4 > 0 ? n + n3 : n;
        guiGraphics.fill(n7, n2, n8, n2 + n6, Theme.map(-1184275));
        int n9 = n5 > 0 ? n2 : n2 - n3;
        int n10 = n5 > 0 ? n2 + n3 : n2;
        guiGraphics.fill(n, n9, n + n6, n10, Theme.map(-1184275));
    }

    private double shownSpeed;
    private long shownAt;

    /** Speedometer-only maximums for the jets (S-70 and TU-141 1000, Palianytsia 800, other jets 500); the numbers climb smoothly. */
    private double speedometer(DroneKind kind, double real) {
        double top = kind == DroneKind.FP_5 ? 950.0 : kind == DroneKind.S_70 || kind == DroneKind.TU_141 ? 1000.0 : kind == DroneKind.PALIANYTSIA ? 800.0
                : kind == DroneKind.GERAN_5 || kind == DroneKind.GERAN_3 || kind == DroneKind.SHAHED_238 ? 500.0 : 0.0;
        if (top == 0.0) {
            return real;
        }
        // full throttle in level flight already reads the maximum; a dive stays capped there
        double aim = Math.min(top, real * top / (kind.getCruiseSpeed() * 72.0));
        long now = System.currentTimeMillis();
        double step = Math.min(now - this.shownAt, 100L) * 0.25; // 250 km/h per second
        this.shownAt = now;
        this.shownSpeed += Math.max(-step, Math.min(step, aim - this.shownSpeed));
        return this.shownSpeed;
    }

    private void renderTelemetry(GuiGraphics guiGraphics, ClientDroneStore.ClientDrone clientDrone) {
        if (JamClient.locked()) {
            return;
        }
        int n = com.stxmods.airwar.chuika.ChuikaClient.isChuika(this) ? 54 : 30;
        int n2 = com.stxmods.airwar.chuika.ChuikaClient.isChuika(this) ? 58 : 46;
         int rowY = n2;
         int row = 0;
        int n3 = 11;
        Vec3 vec3 = clientDrone.position();
        double d = this.speedometer(clientDrone.kind(), clientDrone.speed() * 20.0 * 3.6 / com.rbxlu.airsystem.content.drone.DroneFlight.paceOf(clientDrone.kind()));
        boolean bl = ClientTelemetry.isFor(this.netId);
        BlockPos blockPos = ClientTelemetry.target();
        double d2 = vec3.distanceTo(Vec3.atCenterOf((Vec3i)blockPos));
        String string = Component.translatable((String)"screen.airwar.feed.unit.metre").getString();
        String string2 = Component.translatable((String)"screen.airwar.feed.unit.speed").getString();
        int n4 = bl ? Mth.clamp((int)(ClientTelemetry.fuel() * 100 / AirSystemConfig.droneFlightTicks()), (int)0, (int)100) : 0;
         boolean details = com.stxmods.airwar.client.PilotHud.details(clientDrone);
        this.line(guiGraphics, n, rowY + 11 * row++, "screen.airwar.feed.speed", "%.0f %s".formatted(new Object[]{d, string2}));
         this.line(guiGraphics, n, rowY + 11 * row++, "screen.airwar.feed.position", "%.0f / %.0f / %.0f".formatted(new Object[]{vec3.x, vec3.y, vec3.z}));
        this.line(guiGraphics, n, rowY + 11 * row++, "screen.airwar.feed.fuel", (String)(bl ? n4 + " %" : "\u2014"));
        if (bl && (clientDrone.kind().getRole() == DroneKind.Role.STRIKE || clientDrone.kind() == DroneKind.BABA_YAGA)) {
            this.line(guiGraphics, n, rowY + 11 * row++, "screen.airwar.feed.munitions", String.valueOf(ClientTelemetry.munitions()));
        }
        if (clientDrone.state().isRecovering()) {
            guiGraphics.drawString(this.font, (Component)Component.translatable((String)CargoStore.feedKey("screen.airwar.feed.returning", clientDrone)).withStyle(ChatFormatting.BOLD), n, n2 + n3 * 8, Theme.map(-1184275), true);
        }
        if (clientDrone.engineDead()) {
            guiGraphics.drawString(this.font, (Component)Component.translatable((String)"screen.airwar.feed.engine_lost").withStyle(ChatFormatting.BOLD), n, n2 + n3 * 9, Theme.map(-43691), true);
        }
        if (bl && ClientTelemetry.hitsLeft() < clientDrone.kind().getCoreHits()) {
            guiGraphics.drawString(this.font, (Component)Component.translatable((String)"screen.airwar.feed.damage", (Object[])new Object[]{ClientTelemetry.hitsLeft()}), n, n2 + n3 * 10, Theme.map(-43691), true);
        }
    }

    private void line(GuiGraphics guiGraphics, int n, int n2, String string, String string2) {
        guiGraphics.drawString(this.font, (Component)Component.translatable((String)string), n, n2, Theme.map(-4934476), false);
        guiGraphics.drawString(this.font, (Component)Component.literal((String)string2), n + 92, n2, Theme.map(-1184275), false);
    }

    private void renderHeading(GuiGraphics guiGraphics, ClientDroneStore.ClientDrone clientDrone) {
        if (JamClient.locked()) {
            return;
        }
        int n = this.width / 2;
        int n2 = 34;
        int n3 = 90;
        guiGraphics.fill(n - n3, n2, n + n3, n2 + 1, Theme.map(-4934476));
        float f = Mth.wrapDegrees((float)FlightMode.hudYaw(clientDrone.lerpYaw(1.0f)));
        for (int i = -180; i < 180; i += 15) {
            float f2 = Mth.degreesDifference((float)f, (float)i);
            if (Math.abs(f2) > 60.0f) continue;
            int n4 = n + (int)(f2 / 60.0f * (float)n3);
            boolean bl = i % 45 == 0;
            guiGraphics.fill(n4, n2 - (bl ? 5 : 3), n4 + 1, n2, bl ? Theme.map(-1184275) : Theme.map(-4934476));
            if (!bl) continue;
            guiGraphics.drawCenteredString(this.font, (Component)Component.literal((String)String.valueOf((i + 360) % 360)), n4, n2 + 3, Theme.map(-4934476));
        }
        guiGraphics.fill(n - 1, n2 - 8, n + 1, n2 + 1, Theme.map(-43691));
    }

    private static final int[][] RETICLE = new int[][]{
            // ring (small octagon, r=2)
            {-1,-2},{0,-2},{1,-2},{-1,2},{0,2},{1,2},{-2,-1},{-2,0},{-2,1},{2,-1},{2,0},{2,1},
            // side dots
            {-5,0},{5,0},
            // top / bottom ticks
            {0,-5},{0,5}
        };

    /** small minimalist reticle: thin octagon ring, red centre dot, side dots and top/bottom ticks, with a soft shadow */
    private void renderReticle(GuiGraphics guiGraphics) {
        if (JamClient.locked()) {
            return;
        }
        int cx = this.width / 2;
        int cy = this.height / 2;
        for (int[] p : RETICLE) {
            guiGraphics.fill(cx + p[0] + 1, cy + p[1] + 1, cx + p[0] + 2, cy + p[1] + 2, 0x66000000);
        }
        for (int[] p : RETICLE) {
            guiGraphics.fill(cx + p[0], cy + p[1], cx + p[0] + 1, cy + p[1] + 1, Theme.map(-1184275));
        }
        guiGraphics.fill(cx, cy, cx + 1, cy + 1, Theme.map(-1184275));
    }

    private static long lastStrikeKey;

    public boolean keyPressed(int n, int n2, int n3) {
      if (com.stxmods.airwar.client.PilotHud.keyPressed(this, this.drone(), n, n2)) {
         return true;
      }
        ClientDroneStore.ClientDrone clientDrone = this.drone();
        if (clientDrone != null && (QuadSpec.of(clientDrone.kind()) == null || com.stxmods.airwar.client.GimbalCam.active())
                && (n == KeyBinds.get(KeyBinds.PLANE_CAMERA) || KeyBinds.get(KeyBinds.PLANE_CAMERA) == 342 && n == 346)) {
            com.stxmods.airwar.client.GimbalCam.toggle(this, clientDrone);
            return true;
        }
        if (n == KeyBinds.get(KeyBinds.MODE) && clientDrone != null && QuadSpec.of(clientDrone.kind()) != null) {
            this.angleMode = FlightMode.next();
         com.stxmods.airwar.client.PilotHud.modeChanged(this.angleMode);
            return true;
        }
        if (n == KeyBinds.get(KeyBinds.STRIKE) && clientDrone != null && clientDrone.kind() == DroneKind.BABA_YAGA) {
            long strikeNow = System.currentTimeMillis();
            if (strikeNow - lastStrikeKey >= 500L) {
                lastStrikeKey = strikeNow;
                this.command(8);
            }
            return true;
        }
        return DroneFeedScreen.isControlKey(n) || super.keyPressed(n, n2, n3);
    }

    public boolean keyReleased(int n, int n2, int n3) {
        return DroneFeedScreen.isControlKey(n) || super.keyReleased(n, n2, n3);
    }

    private static boolean isControlKey(int n) {
        return KeyBinds.isControl(n);
    }

    public void onClose() {
        FlightMode.onClose();
        this.command(2);
        super.onClose();
    }

    public boolean mouseClicked(double d, double d2, int n) {
      if (n == 0 && FlightMode.swallowClicks()) {
         com.stxmods.airwar.client.PilotHud.click(this, this.drone());
      }
        if (FlightMode.swallowClicks()) {
            return true;
        }
        return super.mouseClicked(d, d2, n);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (com.stxmods.airwar.client.FeedCamExt.scrolled(delta)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

   public void pilotCommand(int command) {
      this.command(command);
   }

   @Override
   public void removed() {
      com.stxmods.airwar.client.GimbalCam.stop();
      com.stxmods.airwar.client.PilotHud.closed();
      super.removed();
   }
}
