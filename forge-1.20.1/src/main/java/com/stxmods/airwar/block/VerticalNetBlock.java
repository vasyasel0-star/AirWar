package com.stxmods.airwar.block;

import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Upright anti-drone net, connects like a glass pane. */
public class VerticalNetBlock extends IronBarsBlock implements DroneNet {
    public VerticalNetBlock(BlockBehaviour.Properties props) {
        super(props);
    }
}
