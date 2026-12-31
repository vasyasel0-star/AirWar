package com.stxmods.airwar.client;

import com.stxmods.airwar.Net;
import com.stxmods.airwar.Orders;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** "Which drone?" - opened by every right click with the remote. */
final class PickScreen extends PanelScreen {
    private final Net.Picker data;

    PickScreen(Net.Picker data) {
        super(Component.translatable("screen.airwar.pick.question"));
        this.data = data;
    }

    @Override
    protected void init() {
        layout(data.drones().size() + 1);
        int y = top + 34;
        for (int i = 0; i < data.drones().size(); i++) {
            Net.Entry e = data.drones().get(i);
            int index = i;
            Component label = Component.literal((i + 1) + ".  ")
                    .append(Component.translatable("item.airwar." + e.kind()))
                    .append(Component.translatable("screen.airwar.pick.state." + e.state(), e.distance()));
            button(label, left + 14, y, 190, () -> order(Orders.SELECT, index));
            button(Component.translatable("screen.airwar.pick.home"), left + 208, y, 58, () -> {
                order(Orders.HOME, index);
                onClose();
            }).active = e.state() == 1 && !oneWay(e.kind());
            y += ROW;
        }
        button(Component.translatable("screen.airwar.pick.close"), left + 14, y, W - 28, this::onClose);
    }

    private static boolean oneWay(String kind) {
        for (var t : com.stxmods.airwar.DroneType.values()) if (t.id.equals(kind)) return t.oneWay();
        return false;
    }

    private void order(int action, int index) {
        Net.toServer(new Net.Order(data.offhand(), action, new BlockPos(index, 0, 0)));
    }

    @Override
    protected Component hint() {
        return Component.translatable(data.drones().isEmpty() ? "screen.airwar.pick.none" : "screen.airwar.pick.hint");
    }
}
