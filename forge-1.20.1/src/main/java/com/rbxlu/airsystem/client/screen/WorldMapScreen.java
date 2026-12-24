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
 *  com.mojang.blaze3d.platform.NativeImage
 *  javax.annotation.Nullable
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.level.material.MapColor$Brightness
 *  com.rbxlu.airsystem.network.ModNetwork
 */
package com.rbxlu.airsystem.client.screen;

import com.mojang.blaze3d.platform.NativeImage;
import com.stxmods.airwar.client.MapLink;
import com.stxmods.airwar.client.Theme;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import com.rbxlu.airsystem.network.ModNetwork;

public class WorldMapScreen
extends Screen {
    private static final int MAP_PIXELS = 192;
    private static final int[] ZOOM_LEVELS = new int[]{1, 2, 4, 8, 16, 32};
    public final InteractionHand hand;
    private DynamicTexture texture;
    private ResourceLocation textureId;
    public int centerX;
    public int centerZ;
    private int zoomIndex = 1;
    @Nullable
    public BlockPos marker;
    private boolean dragging;
    private double dragStartX;
    private double dragStartZ;
    private double dragMouseX;
    private double dragMouseY;
    private long copiedAt;
    public boolean needsRebuild;

    public WorldMapScreen(InteractionHand interactionHand) {
        super((Component)Component.translatable((String)"screen.airwar.world_map"));
        this.hand = interactionHand;
    }

    private int blocksPerPixel() {
        return ZOOM_LEVELS[Mth.clamp((int)this.zoomIndex, (int)0, (int)(ZOOM_LEVELS.length - 1))];
    }

    public int mapLeft() {
        return (this.width - 192) / 2;
    }

    public int mapTop() {
        return (this.height - 192) / 2 - 10;
    }

    protected void init() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.centerX = this.minecraft.player.blockPosition().getX();
            this.centerZ = this.minecraft.player.blockPosition().getZ();
        }
        this.texture = new DynamicTexture(192, 192, false);
        this.textureId = this.minecraft.getTextureManager().register("airwar_world_map", this.texture);
        this.rebuildMap();
        int n = this.mapTop() + 192 + 8;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"screen.airwar.map.copy"), button -> this.copyMarker()).bounds(this.mapLeft(), n, 96, 20).build());
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable((String)"screen.airwar.map.center"), button -> {
            if (this.minecraft != null && this.minecraft.player != null) {
                this.centerX = this.minecraft.player.blockPosition().getX();
                this.centerZ = this.minecraft.player.blockPosition().getZ();
                this.rebuildMap();
            }
        }).bounds(this.mapLeft() + 100, n, 92, 20).build());
    }

    private void rebuildMap() {
        if (this.minecraft == null || this.minecraft.level == null || this.texture == null) {
            return;
        }
        NativeImage nativeImage = this.texture.getPixels();
        if (nativeImage == null) {
            return;
        }
        int n = this.blocksPerPixel();
        int n2 = 96;
        ClientLevel clientLevel = this.minecraft.level;
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 192; ++i) {
            for (int j = 0; j < 192; ++j) {
                int n3 = this.centerX + (i - n2) * n;
                int n4 = this.centerZ + (j - n2) * n;
                int n5 = clientLevel.getHeight(Heightmap.Types.WORLD_SURFACE, n3, n4);
                if (n5 <= clientLevel.getMinBuildHeight() + 1) {
                    nativeImage.setPixelRGBA(i, j, Theme.map(-15064272));
                    continue;
                }
                mutableBlockPos.set(n3, n5 - 1, n4);
                MapColor mapColor = clientLevel.getBlockState((BlockPos)mutableBlockPos).getMapColor((BlockGetter)clientLevel, (BlockPos)mutableBlockPos);
                if (mapColor == MapColor.NONE) {
                    nativeImage.setPixelRGBA(i, j, Theme.map(-15064272));
                    continue;
                }
                int n6 = clientLevel.getHeight(Heightmap.Types.WORLD_SURFACE, n3, n4 - n);
                MapColor.Brightness brightness = n5 > n6 ? MapColor.Brightness.HIGH : (n5 < n6 ? MapColor.Brightness.LOW : MapColor.Brightness.NORMAL);
                nativeImage.setPixelRGBA(i, j, mapColor.calculateRGBColor(brightness));
            }
        }
        this.texture.upload();
    }

    public void tick() {
        super.tick();
        if (this.needsRebuild) {
            this.needsRebuild = false;
            this.rebuildMap();
        }
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        super.render(guiGraphics, n, n2, f);
        int n3 = this.mapLeft();
        int n4 = this.mapTop();
        guiGraphics.fill(n3 - 3, n4 - 3, n3 + 192 + 3, n4 + 192 + 3, Theme.map(-14535606));
        guiGraphics.fill(n3 - 1, n4 - 1, n3 + 192 + 1, n4 + 192 + 1, Theme.map(-16051942));
        if (this.textureId != null) {
            guiGraphics.blit(this.textureId, n3, n4, 0.0f, 0.0f, 192, 192, 192, 192);
        }
        this.drawGrid(guiGraphics, n3, n4);
        this.drawPlayerMarker(guiGraphics, n3, n4);
        this.drawTargetMarker(guiGraphics, n3, n4);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, n4 - 26, -1);
        guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"screen.airwar.map.scale", (Object[])new Object[]{this.blocksPerPixel()}), this.width / 2, n4 - 14, Theme.map(-3615003));
        BlockPos blockPos = this.toWorld(n, n2);
        if (blockPos != null) {
            guiGraphics.drawCenteredString(this.font, (Component)Component.literal((String)(blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ())), this.width / 2, n4 + 192 + 34, Theme.map(-1642761));
        }
        if (this.marker != null) {
            guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"screen.airwar.map.marked", (Object[])new Object[]{this.marker.getX() + " " + this.marker.getY() + " " + this.marker.getZ()}).withStyle(ChatFormatting.GOLD), this.width / 2, n4 + 192 + 46, -22016);
        }
        if (System.currentTimeMillis() - this.copiedAt < 2000L) {
            guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"screen.airwar.map.copied").withStyle(ChatFormatting.GREEN), this.width / 2, n4 + 192 + 58, Theme.map(-10690400));
        } else {
            guiGraphics.drawCenteredString(this.font, (Component)Component.translatable((String)"screen.airwar.map.hint").withStyle(ChatFormatting.DARK_GRAY), this.width / 2, n4 + 192 + 58, Theme.map(-7829368));
        }
    }

    private void drawGrid(GuiGraphics guiGraphics, int n, int n2) {
        int n3 = this.blocksPerPixel();
        int n4 = 64 / n3;
        if (n4 < 8) {
            n4 = 16;
        }
        for (int i = n4; i < 192; i += n4) {
            guiGraphics.fill(n + i, n2, n + i + 1, n2 + 192, Theme.map(0x22FFFFFF));
            guiGraphics.fill(n, n2 + i, n + 192, n2 + i + 1, Theme.map(0x22FFFFFF));
        }
    }

    private void drawPlayerMarker(GuiGraphics guiGraphics, int n, int n2) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return;
        }
        int n3 = this.blocksPerPixel();
        int n4 = n + 96 + (this.minecraft.player.blockPosition().getX() - this.centerX) / n3;
        int n5 = n2 + 96 + (this.minecraft.player.blockPosition().getZ() - this.centerZ) / n3;
        if (n4 < n || n4 > n + 192 || n5 < n2 || n5 > n2 + 192) {
            return;
        }
        guiGraphics.fill(n4 - 2, n5 - 2, n4 + 3, n5 + 3, -1);
        guiGraphics.fill(n4 - 1, n5 - 1, n4 + 2, n5 + 2, Theme.map(-14518273));
    }

    private void drawTargetMarker(GuiGraphics guiGraphics, int n, int n2) {
        if (this.marker == null) {
            return;
        }
        int n3 = this.blocksPerPixel();
        int n4 = n + 96 + (this.marker.getX() - this.centerX) / n3;
        int n5 = n2 + 96 + (this.marker.getZ() - this.centerZ) / n3;
        if (n4 < n || n4 > n + 192 || n5 < n2 || n5 > n2 + 192) {
            return;
        }
        guiGraphics.fill(n4 - 5, n5, n4 + 6, n5 + 1, Theme.map(-53200));
        guiGraphics.fill(n4, n5 - 5, n4 + 1, n5 + 6, Theme.map(-53200));
        guiGraphics.fill(n4 - 2, n5 - 2, n4 + 3, n5 + 3, Theme.map(1627336752));
    }

    @Nullable
    public BlockPos toWorld(double d, double d2) {
        int n = this.mapLeft();
        int n2 = this.mapTop();
        if (d < (double)n || d >= (double)(n + 192) || d2 < (double)n2 || d2 >= (double)(n2 + 192)) {
            return null;
        }
        if (this.minecraft == null || this.minecraft.level == null) {
            return null;
        }
        int n3 = this.blocksPerPixel();
        int n4 = this.centerX + ((int)d - n - 96) * n3;
        int n5 = this.centerZ + ((int)d2 - n2 - 96) * n3;
        int n6 = this.minecraft.level.getHeight(Heightmap.Types.WORLD_SURFACE, n4, n5);
        return new BlockPos(n4, n6, n5);
    }

    public boolean mouseClicked(double d, double d2, int n) {
        BlockPos blockPos;
        if (n == 0 && (blockPos = this.toWorld(d, d2)) != null) {
            this.marker = blockPos;
            ModNetwork.sendToServer(new RemoteActionPayload(2, blockPos, this.hand.name()));
            MapLink.afterMark(this);
            return true;
        }
        if (n == 1) {
            this.dragging = true;
            this.dragMouseX = d;
            this.dragMouseY = d2;
            this.dragStartX = this.centerX;
            this.dragStartZ = this.centerZ;
            return true;
        }
        return super.mouseClicked(d, d2, n);
    }

    public boolean mouseDragged(double d, double d2, int n, double d3, double d4) {
        if (this.dragging && n == 1) {
            int n2 = this.blocksPerPixel();
            this.centerX = (int)(this.dragStartX - (d - this.dragMouseX) * (double)n2);
            this.centerZ = (int)(this.dragStartZ - (d2 - this.dragMouseY) * (double)n2);
            this.needsRebuild = true;
            return true;
        }
        return super.mouseDragged(d, d2, n, d3, d4);
    }

    public boolean mouseReleased(double d, double d2, int n) {
        if (n == 1) {
            this.dragging = false;
        }
        return super.mouseReleased(d, d2, n);
    }

    public boolean mouseScrolled(double d, double d2, double d3, double d4) {
        int n = this.zoomIndex;
        this.zoomIndex = Mth.clamp((int)(this.zoomIndex - (int)Math.signum(d4)), (int)0, (int)(ZOOM_LEVELS.length - 1));
        if (n != this.zoomIndex) {
            this.needsRebuild = true;
        }
        return true;
    }

    public void copyMarker() {
        if (this.marker == null || this.minecraft == null) {
            return;
        }
        this.minecraft.keyboardHandler.setClipboard(this.marker.getX() + " " + this.marker.getY() + " " + this.marker.getZ());
        this.copiedAt = System.currentTimeMillis();
    }

    public void removed() {
        if (this.textureId != null && this.minecraft != null) {
            this.minecraft.getTextureManager().release(this.textureId);
        }
        if (this.texture != null) {
            this.texture.close();
        }
        super.removed();
    }

    public boolean isPauseScreen() {
        return false;
    }
}

