package com.stxmods.airwar.block;

import com.stxmods.airwar.AirWar;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class JammerBlockEntity extends BlockEntity {
    public JammerBlockEntity(BlockPos pos, BlockState state) {
        super(AirWar.JAMMER_BE.get(), pos, state);
    }

    /** Picks up jammers that were placed before positions were saved. */
    @Override
    public void onLoad() {
        super.onLoad();
        JammerBlock.track(level, worldPosition);
    }
}
