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
 *  net.minecraft.core.component.DataComponentType
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.component.CustomData
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.neoforged.neoforge.network.PacketDistributor
 */
package com.rbxlu.airsystem.client.screen;

import com.rbxlu.airsystem.client.Theme;
import com.rbxlu.airsystem.client.screen.RemoteMapScreen;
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
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

public class DronePickScreen
extends Screen {
    private final InteractionHand hand;
    private String sig = null;
    private int count = 0;

    public DronePickScreen(InteractionHand interactionHand) {
        super((Component)Component.literal((String)"\u0412\u044b\u0431\u043e\u0440 \u0434\u0440\u043e\u043d\u0430"));
        this.hand = interactionHand;
    }

    private ItemStack stack() {
        return Minecraft.getInstance().player.getItemInHand(this.hand);
    }

    private static void send(String string) {
        PacketDistributor.sendToServer((CustomPacketPayload)new RemoteActionPayload(4, BlockPos.ZERO, string), (CustomPacketPayload[])new CustomPacketPayload[0]);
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
        UUID uUID = (UUID)itemStack.get((DataComponentType)ModDataComponents.LINKED_FLIGHT.get());
        if (uUID != null) {
            linkedHashSet.add(uUID);
        }
        linkedHashSet.addAll((List)itemStack.getOrDefault((DataComponentType)ModDataComponents.GROUP_FLIGHTS.get(), List.of()));
        CustomData customData = (CustomData)itemStack.get(DataComponents.CUSTOM_DATA);
        CompoundTag compoundTag = customData == null ? null : customData.copyTag();
        for (UUID serializable2 : linkedHashSet) {
            string = compoundTag == null ? "" : compoundTag.getString("air_" + String.valueOf(serializable2));
            MutableComponent mutableComponent = string.isEmpty() ? Component.literal((String)"\u0414\u0440\u043e\u043d") : Component.translatable((String)string);
            arrayList.add(new Object[]{Component.literal((String)"").append((Component)mutableComponent).append((Component)Component.literal((String)"  - \u0432 \u043f\u043e\u043b\u0451\u0442\u0435")), "F" + String.valueOf(serializable2)});
        }
        LinkedHashSet linkedHashSet2 = new LinkedHashSet();
        ArrayList<String> arrayList2 = new ArrayList<String>();
        string = (BlockPos)itemStack.get((DataComponentType)ModDataComponents.LINKED_DRONE.get());
        if (string != null) {
            arrayList2.add(string);
        }
        arrayList2.addAll((List)itemStack.getOrDefault((DataComponentType)ModDataComponents.GROUP_PADS.get(), List.of()));
        for (BlockPos blockPos : arrayList2) {
            String string2 = blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ();
            if (!linkedHashSet2.add(string2)) continue;
            MutableComponent mutableComponent = Component.literal((String)"\u0414\u0440\u043e\u043d");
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
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)(n + 1 + ".  ")).append((Component)list.get(n)[0]), button -> {
                DronePickScreen.send(string);
                this.open();
            }).bounds(n3, n4 + n * 24, n2, 20).build());
        }
        n = n4 + Math.max(n5, 1) * 24 + 8;
        if (list.isEmpty()) {
            this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u041e\u0442\u043a\u0440\u044b\u0442\u044c \u043a\u0430\u0440\u0442\u0443"), button -> this.open()).bounds(n3, n, n2 / 2 - 2, 20).build());
        }
        this.addRenderableWidget((GuiEventListener)Button.builder((Component)Component.literal((String)"\u0417\u0430\u043a\u0440\u044b\u0442\u044c"), button -> this.onClose()).bounds(list.isEmpty() ? n3 + n2 / 2 + 2 : n3, n, list.isEmpty() ? n2 / 2 - 2 : n2, 20).build());
    }

    public void renderBackground(GuiGraphics guiGraphics, int n, int n2, float f) {
        super.renderBackground(guiGraphics, n, n2, f);
        int n3 = 280;
        int n4 = this.width / 2 - n3 / 2;
        int n5 = Math.max(1, Math.min(this.count, 6));
        int n6 = this.height / 2 - 80;
        int n7 = this.height / 2 - 40 + n5 * 24 + 40;
        guiGraphics.fill(n4, n6, n4 + n3, n7, Theme.map(-535816160));
        guiGraphics.fill(n4, n6, n4 + n3, n6 + 2, Theme.map(-12605441));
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
        super.render(guiGraphics, n, n2, f);
        guiGraphics.drawCenteredString(this.font, (Component)Component.literal((String)"\u041a\u0430\u043a\u0438\u043c \u0434\u0440\u043e\u043d\u043e\u043c \u0443\u043f\u0440\u0430\u0432\u043b\u044f\u0442\u044c?"), this.width / 2, this.height / 2 - 68, -1);
        if (list.isEmpty()) {
            guiGraphics.drawCenteredString(this.font, (Component)Component.literal((String)"\u0423 \u0432\u0430\u0441 \u043d\u0435\u0442 \u043f\u0440\u0438\u0432\u044f\u0437\u0430\u043d\u043d\u044b\u0445 \u0434\u0440\u043e\u043d\u043e\u0432"), this.width / 2, this.height / 2 - 48, Theme.map(-36752));
        }
    }

    public boolean isPauseScreen() {
        return false;
    }
}

