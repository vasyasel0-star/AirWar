package com.stxmods.airwar.block;

import com.stxmods.airwar.AirWar;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RadarBlockEntity extends BlockEntity {
    public RadarBlockEntity(BlockPos pos, BlockState state) {
        super(AirWar.RADAR_BE.get(), pos, state);
    }

    private boolean alarm = true;

    public boolean alarm() { return alarm; }

    public void toggleAlarm() {
        alarm = !alarm;
        setChanged();
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Alarm", alarm);
    }

    @Override
    protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        alarm = !tag.contains("Alarm") || tag.getBoolean("Alarm");
    }
}
