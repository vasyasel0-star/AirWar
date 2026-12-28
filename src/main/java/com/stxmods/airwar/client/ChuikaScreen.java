package com.stxmods.airwar.client;

import com.stxmods.airwar.DroneEntity;
import com.stxmods.airwar.item.ChuikaItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Drones the detector picks up; choosing one shows its camera. */
final class ChuikaScreen extends PanelScreen {
    private static final int ROWS = 7;

    ChuikaScreen() {
        super(Component.translatable("screen.airwar.chuika.title"));
    }

    @Override
    protected void init() {
        List<DroneEntity> drones = new ArrayList<>();
        for (Entity e : minecraft.level.entitiesForRendering()) {
            if (e instanceof DroneEntity d && Watch.inReach(d)) drones.add(d);
        }
        drones.sort(Comparator.comparingDouble(d -> d.distanceToSqr(minecraft.player)));
        int count = Math.min(ROWS, drones.size());
        layout(count + 1);
        int y = top + 34;
        for (int i = 0; i < count; i++) {
            DroneEntity d = drones.get(i);
            Component label = Component.literal((i + 1) + ".  ")
                    .append(Component.translatable("item.airwar." + d.droneType().id))
                    .append("  -  " + (int) d.distanceTo(minecraft.player) + " m");
            button(label, left + 14, y, W - 28, () -> {
                onClose();
                Watch.start(d);
            });
            y += ROW;
        }
        button(Component.translatable("screen.airwar.pick.close"), left + 14, y, W - 28, this::onClose);
    }

    @Override
    protected Component hint() {
        return Component.translatable("screen.airwar.chuika.range", (int) ChuikaItem.RANGE);
    }
}
