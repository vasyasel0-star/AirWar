package com.stxmods.airwar.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public final class RemoteExtensions implements IClientItemExtensions {
    public static final RemoteExtensions INSTANCE = new RemoteExtensions();

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return RemoteRenderer.get();
    }
}
