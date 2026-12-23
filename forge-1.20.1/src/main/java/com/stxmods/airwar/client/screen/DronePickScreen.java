/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.core.BlockPos
 *  com.rbxlu.airsystem.registry.ModDataComponents.DataComponentType
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.component.CustomData
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  com.rbxlu.airsystem.network.ModNetwork
 */
package com.stxmods.airwar.client.screen;

import com.stxmods.airwar.client.Theme;
import com.stxmods.airwar.client.screen.RemoteMapScreen;
import com.rbxlu.airsystem.content.drone.DroneBlockEntity;
import com.rbxlu.airsystem.network.payload.RemoteActionPayload;
import com.rbxlu.airsystem.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import com.rbxlu.airsystem.registry.ModDataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.rbxlu.airsystem.network.ModNetwork;

public class DronePickScreen
extends Screen {
    private final InteractionHand hand;
    private String sig = null;
    private int count = 0;

    public DronePickScreen(InteractionHand interactionHand) {
        super((Component)Component.translatable("screen.airwar.pick.title"));
        this.hand = interactionHand;
    }

    private ItemStack stack() {
        return Minecraft.getInstance().player.getItemInHand(this.hand);
    }

    private static void send(String string) {
        ModNetwork.sendToServer(new RemoteActionPayload(4, BlockPos.ZERO, string));
    }

    protected void init() {
        DronePickScreen.send("0");
        this.sig = null;
    }

    private List<Object[]> entries() {
        String string;
        ItemStack itemStack = this.stack();
        ArrayList<Object[]> arrayList = new ArrayList<Object[]>();
        LinkedHashSet<UUID> linkedHashSet = new LinkedHashSet<UUID>();
        UUID uUID = ModDataComponents.get(itemStack, ModDataComponents.LINKED_FLIGHT);
        if (uUID != null) {
            linkedHashSet.add(uUID);
        }
        linkedHashSet.addAll(ModDataComponents.getOrDefault(itemStack, ModDataComponents.GROUP_FLIGHTS, List.of()));
        CompoundTag compoundTag = itemStack.getTag();
        for (UUID serializable2 : linkedHashSet) {
            string = compoundTag == null ? "" : compoundTag.getString("air_" + String.valueOf(serializable2));
            MutableComponent mutableComponent = string.isEmpty() ? Component.translatable("screen.airwar.pick.drone") : Component.translatable((String)string);
            arrayList.add(new Object[]{Component.literal((String)"").append((Component)mutableComponent).append((Component)Component.translatable("screen.airwar.pick.in_flight")), "F" + String.valueOf(serializable2)});
        }
        LinkedHashSet linkedHashSet2 = new LinkedHashSet();
        ArrayList<BlockPos> arrayList2 = new ArrayList<BlockPos>();
        BlockPos linkedPad = ModDataComponents.get(itemStack, ModDataComponents.LINKED_DRONE);
        if (linkedPad != null) {
            arrayList2.add(linkedPad);
        }
        arrayList2.addAll(ModDataComponents.getOrDefault(itemStack, ModDataComponents.GROUP_PADS, List.of()));
        for (BlockPos blockPos : arrayList2) {
            String string2 = blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ();
            if (!linkedHashSet2.add(string2)) continue;
            MutableComponent mutableComponent = Component.translatable("screen.airwar.pick.drone");
            try {
                BlockEntity exception = Minecraft.getInstance().level.getBlockEntity(blockPos);
                if (exception instanceof DroneBlockEntity) {
                    DroneBlockEntity droneBlockEntity = (DroneBlockEntity)exception;
                    mutableComponent = Component.translatable((String)droneBlockEntity.getKind().getTranslationKey());
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
            arrayList.add(new Object[]{Component.literal((String)"").append((Component)mutableComponent).append((Component)Component.literal((String)("  (" + string2.replace(' ', '/') + ")"))), "P" + string2});
        }
        return arrayList;
    }

    private void open() {
        Minecraft.getInstance().setScreen((Screen)new RemoteMapScreen(this.hand));
    }

    private void rebuild(List<Object[]> list) {
        int n;
        this.clearWidgets();
        int n2 = 260;
        int n3 = this.width / 2 - n2 / 2;
        int n4 = this.height / 2 - 40;
        int n5 = Math.min(list.size(), 6);
        for (n = 0; n < n5; ++n) {
            String string = (String)list.get(n)[1];
            this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.literal((String)(n + 1 + ".  ")).append((Component)list.get(n)[0]), button -> {
                DronePickScreen.send(string);
                this.open();
            }).bounds(n3, n4 + n * 24, string.startsWith("F") ? n2 - 64 : n2, 20).build());
            if (string.startsWith("F")) {
                this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(com.stxmods.airwar.client.ui.L.t("Домой", "Home")),
                        b -> {
                            DronePickScreen.send("H" + string.substring(1));
                            this.onClose();
                        }).bounds(n3 + n2 - 60, n4 + n * 24, 60, 20).build());
            }
        }
        n = n4 + Math.max(n5, 1) * 24 + 8;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat((Component)Component.translatable("screen.airwar.pick.close"), button -> this.onClose()).bounds(n3, n, n2, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics) {
        super.renderBackground(guiGraphics);
        int n3 = 280;
        int n4 = this.width / 2 - n3 / 2;
        int n5 = Math.max(1, Math.min(this.count, 6));
        int n6 = this.height / 2 - 80;
        int n7 = this.height / 2 - 40 + n5 * 24 + 40;
        guiGraphics.fill(n4, n6, n4 + n3, n7, 0xF2121418);
        guiGraphics.fill(n4, n6, n4 + n3, n6 + 1, Theme.map(0xFF5AA9FF));
    }

    public void render(GuiGraphics guiGraphics, int n, int n2, float f) {
        List<Object[]> list = this.entries();
        StringBuilder stringBuilder = new StringBuilder();
        for (Object[] objectArray : list) {
            stringBuilder.append(objectArray[1]).append('|').append(((Component)objectArray[0]).getString()).append(';');
        }
        if (!stringBuilder.toString().equals(this.sig)) {
            this.sig = stringBuilder.toString();
            this.count = list.size();
            this.rebuild(list);
        }
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, n, n2, f);
        guiGraphics.drawCenteredString(this.font, (Component)Component.translatable("screen.airwar.pick.question"), this.width / 2, this.height / 2 - 68, -1);
        if (list.isEmpty()) {
            guiGraphics.drawCenteredString(this.font, (Component)Component.translatable("screen.airwar.pick.none"), this.width / 2, this.height / 2 - 48, Theme.map(-36752));
        }
    }

    public boolean isPauseScreen() {
        return false;
    }
}

