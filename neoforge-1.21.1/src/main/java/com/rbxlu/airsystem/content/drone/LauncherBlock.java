package com.rbxlu.airsystem.content.drone;

import com.mojang.serialization.MapCodec;
import com.rbxlu.airsystem.registry.ModSounds;
import com.rbxlu.airsystem.util.ImpactEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Launch rail for rocket-assisted drones (Shahed / Geran / Garpiya / Gerbera).
 * The drone block is placed on top of it. A rocket-launched drone started from
 * anywhere else misfires and explodes.
 */
public class LauncherBlock
extends Block {
    public static final MapCodec<LauncherBlock> CODEC = LauncherBlock.simpleCodec(LauncherBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Block.box((double)0.0, (double)0.0, (double)0.0, (double)16.0, (double)16.0, (double)16.0);

    public LauncherBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)FACING, (Comparable)Direction.NORTH));
    }

    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING});
    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return (BlockState)this.defaultBlockState().setValue((Property)FACING, (Comparable)blockPlaceContext.getHorizontalDirection());
    }

    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return SHAPE;
    }

    protected void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!level.isClientSide && !blockState.is(blockState2.getBlock())) {
            BlockPos above = blockPos.above();
            BlockEntity blockEntity = level.getBlockEntity(above);
            if (blockEntity instanceof DroneBlockEntity) {
                DroneBlockEntity droneBlockEntity = (DroneBlockEntity)blockEntity;
                CargoStore.dropAt(level, above);
                Block.popResource((Level)level, (BlockPos)above, droneBlockEntity.toItem());
                level.removeBlock(above, false);
            }
        }
        super.onRemove(blockState, level, blockPos, blockState2, bl);
    }

    /** Drones that need a launch rail. */
    public static boolean requiresLauncher(DroneKind droneKind) {
        return droneKind.getLaunch() == DroneKind.Launch.ROCKET;
    }

    /** True when the drone block at dronePos stands on a launcher. */
    public static boolean isOnLauncher(BlockGetter blockGetter, BlockPos dronePos) {
        return blockGetter.getBlockState(dronePos.below()).getBlock() instanceof LauncherBlock;
    }

    /** Rocket fired on the ground: the drone blows up where it stands. */
    public static void misfire(ServerLevel serverLevel, BlockPos blockPos, DroneBlockEntity droneBlockEntity) {
        DroneKind kind = droneBlockEntity.getKind();
        DroneFit fit = droneBlockEntity.getFit();
        Vec3 at = droneBlockEntity.launchPosition();
        serverLevel.removeBlock(blockPos, false);
        serverLevel.playSound(null, blockPos, ModSounds.launch(kind), SoundSource.NEUTRAL, 6.0f, 1.0f);
        if (kind.hasWarhead() && fit.warhead()) {
            ImpactEffects.detonateWarhead(serverLevel, at, kind.getWarheadPower(), kind.isIncendiary(), kind.getWindowBreakRadius(), null);
        } else {
            ImpactEffects.crashWreck(serverLevel, at, null);
        }
    }
}
