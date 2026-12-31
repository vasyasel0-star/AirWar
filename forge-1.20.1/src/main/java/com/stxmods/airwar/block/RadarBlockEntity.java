package com.stxmods.airwar.block;

import com.stxmods.airwar.AirWar;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RadarBlockEntity extends BlockEntity {
    public RadarBlockEntity(BlockPos pos, BlockState state) {
        super(AirWar.RADAR_BE.get(), pos, state);
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(worldPosition).inflate(2, 4, 2);
    }

    private boolean alarm = true;

    public boolean alarm() { return alarm; }

    public void toggleAlarm() {
        alarm = !alarm;
        setChanged();
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Alarm", alarm);
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        alarm = !tag.contains("Alarm") || tag.getBoolean("Alarm");
    }
}
