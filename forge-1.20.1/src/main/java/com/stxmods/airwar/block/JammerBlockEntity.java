package com.stxmods.airwar.block;

import com.stxmods.airwar.AirWar;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class JammerBlockEntity extends BlockEntity {
    public JammerBlockEntity(BlockPos pos, BlockState state) {
        super(AirWar.JAMMER_BE.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        JammerBlock.track(level, worldPosition);
    }

    @Override
    public void setRemoved() {
        JammerBlock.untrack(level, worldPosition);
        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        JammerBlock.untrack(level, worldPosition);
        super.onChunkUnloaded();
    }
}
