package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** The AirWar button in the game's options screen. */
@EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Menus {
    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post e) {
        if (!(e.getScreen() instanceof OptionsScreen screen)) return;
        e.addListener(Button.builder(Component.literal("AirWar"),
                b -> Minecraft.getInstance().setScreen(new SettingsScreen(screen))).bounds(5, 5, 60, 20).build());
    }
}
