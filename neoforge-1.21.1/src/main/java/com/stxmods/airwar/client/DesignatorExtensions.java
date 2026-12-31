package com.stxmods.airwar.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public final class DesignatorExtensions implements IClientItemExtensions {
    public static final DesignatorExtensions INSTANCE = new DesignatorExtensions();

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return TargetDesignatorRenderer.getInstance();
    }
}
