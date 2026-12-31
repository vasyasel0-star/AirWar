package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneItem;
import com.stxmods.airwar.DroneType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.List;

/** Grey help lines under the names of AirWar items. */
@EventBusSubscriber(modid = AirWar.ID, value = Dist.CLIENT)
public final class Tooltips {
    @SubscribeEvent
    public static void add(ItemTooltipEvent e) {
        Item item = e.getItemStack().getItem();
        var id = BuiltInRegistries.ITEM.getKey(item);
        if (id == null || !id.getNamespace().equals(AirWar.ID) || id.getPath().equals("section")) return;
        List<Component> lines = e.getToolTip();
        int at = Math.min(1, lines.size());
        if (item instanceof DroneItem drone) {
            DroneType t = drone.type();
            String role = t.dropper() ? "dropper" : t.shooter() ? "gun" : t.warhead > 0 ? "strike" : "recon";
            lines.add(at++, line("tooltip.airwar.role." + role, ChatFormatting.GRAY));
            lines.add(at++, line("tooltip.airwar.speed", ChatFormatting.DARK_GRAY, Math.round(t.realSpeed())));
            if (t.warhead == 0) lines.add(at++, line("tooltip.airwar.no_warhead", ChatFormatting.AQUA));
            if (t.oneWay()) lines.add(at++, line("tooltip.airwar.warhead", ChatFormatting.RED, String.format("%.1f", t.warhead)));
            if (t.maxAmmo() > 0) lines.add(at++, line("tooltip.airwar.ammo", ChatFormatting.GOLD, t.maxAmmo()));
            var tag = com.stxmods.airwar.Data.get(e.getItemStack());
            int fuel = tag != null && tag.contains("Fuel") ? Math.round(tag.getFloat("Fuel") * 100) : 100;
            lines.add(at++, line("tooltip.airwar.fuel", ChatFormatting.GRAY, fuel));
            if (drone.heavy()) lines.add(at++, line("msg.airwar.need_heavy", ChatFormatting.YELLOW));
            else if (drone.needsRail()) lines.add(at++, line("msg.airwar.need_launcher", ChatFormatting.YELLOW));
            lines.add(at, line("tooltip.airwar.drone_hint", ChatFormatting.DARK_GRAY));
        } else {
            lines.add(at, line("tooltip.airwar." + id.getPath(), ChatFormatting.GRAY));
        }
    }

    private static Component line(String key, ChatFormatting color, Object... args) {
        return Component.translatable(key, args).withStyle(color);
    }
}
