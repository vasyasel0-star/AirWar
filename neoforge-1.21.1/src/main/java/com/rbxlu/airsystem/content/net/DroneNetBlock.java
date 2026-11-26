/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.context.BlockPlaceContext
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.LevelReader
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.BooleanProperty
 *  net.minecraft.world.level.block.state.properties.EnumProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.Shapes
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.rbxlu.airsystem.content.net;

import com.mojang.serialization.MapCodec;
import com.rbxlu.airsystem.util.NetPlace;
import com.rbxlu.airsystem.util.NetZone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DroneNetBlock
extends Block {
    public static final MapCodec<DroneNetBlock> CODEC = DroneNetBlock.simpleCodec(DroneNetBlock::new);
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    static final Direction[] HORIZONTALS = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    static final BooleanProperty[] PROPS = new BooleanProperty[]{NORTH, EAST, SOUTH, WEST};
    private static final VoxelShape X_SHAPE = Block.box((double)6.0, (double)0.0, (double)0.0, (double)10.0, (double)16.0, (double)16.0);
    private static final VoxelShape Z_SHAPE = Block.box((double)0.0, (double)0.0, (double)6.0, (double)16.0, (double)16.0, (double)10.0);
    private static final VoxelShape[] ARMS = new VoxelShape[]{Block.box((double)6.0, (double)0.0, (double)0.0, (double)10.0, (double)16.0, (double)6.0), Block.box((double)10.0, (double)0.0, (double)6.0, (double)16.0, (double)16.0, (double)10.0), Block.box((double)6.0, (double)0.0, (double)10.0, (double)10.0, (double)16.0, (double)16.0), Block.box((double)0.0, (double)0.0, (double)6.0, (double)6.0, (double)16.0, (double)10.0)};
    private static final VoxelShape[][] SHAPES = new VoxelShape[2][16];

    public DroneNetBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(AXIS, (Comparable)Direction.Axis.X)).setValue((Property)NORTH, (Comparable)Boolean.FALSE)).setValue((Property)EAST, (Comparable)Boolean.FALSE)).setValue((Property)SOUTH, (Comparable)Boolean.FALSE)).setValue((Property)WEST, (Comparable)Boolean.FALSE));
    }

    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        NetZone.props(builder);
        builder.add(new Property[]{AXIS, NORTH, EAST, SOUTH, WEST});
    }

    public static BlockState connected(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState) {
        Direction.Axis axis = (Direction.Axis)blockState.getValue(AXIS);
        BlockState blockState2 = blockState;
        for (int i = 0; i < 4; ++i) {
            boolean bl = DroneNetBlock.connects(blockGetter, blockPos, HORIZONTALS[i], axis);
            blockState2 = (BlockState)blockState2.setValue((Property)PROPS[i], (Comparable)Boolean.valueOf(bl));
        }
        return blockState2;
    }

    static boolean connects(BlockGetter blockGetter, BlockPos blockPos, Direction direction, Direction.Axis axis) {
        return NetZone.connects(blockGetter, blockPos, direction, axis);
    }

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        Direction.Axis axis = blockPlaceContext.getHorizontalDirection().getClockWise().getAxis();
        BlockState blockState = (BlockState)this.defaultBlockState().setValue(AXIS, (Comparable)axis);
        return DroneNetBlock.connected((BlockGetter)blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos(), blockState);
    }

    protected VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return NetZone.shape(blockState);
    }

    protected BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos2) {
        if (!this.canSurvive(blockState, (LevelReader)levelAccessor, blockPos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (direction.getAxis() != Direction.Axis.Y) {
            return DroneNetBlock.connected((BlockGetter)levelAccessor, blockPos, blockState);
        }
        return blockState;
    }

    protected boolean canSurvive(BlockState blockState, LevelReader levelReader, BlockPos blockPos) {
        return true;
    }

    public void setPlacedBy(Level level, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        super.setPlacedBy(level, blockPos, blockState, livingEntity, itemStack);
        NetPlace.placed(level, blockPos, blockState, livingEntity);
    }

    static {
        for (int i = 0; i < 2; ++i) {
            for (int j = 0; j < 16; ++j) {
                VoxelShape voxelShape = i == 0 ? Z_SHAPE : X_SHAPE;
                for (int k = 0; k < 4; ++k) {
                    if ((j & 1 << k) == 0) continue;
                    voxelShape = Shapes.or((VoxelShape)voxelShape, (VoxelShape)ARMS[k]);
                }
                DroneNetBlock.SHAPES[i][j] = voxelShape;
            }
        }
    }

    public BlockState playerWillDestroy(Level level, BlockPos blockPos, BlockState blockState, Player player) {
        NetZone.will(level, blockPos, blockState, player);
        return super.playerWillDestroy(level, blockPos, blockState, player);
    }

    public void playerDestroy(Level level, Player player, BlockPos blockPos, BlockState blockState, BlockEntity blockEntity, ItemStack itemStack) {
        if (NetZone.noDrop(player)) {
            return;
        }
        super.playerDestroy(level, player, blockPos, blockState, blockEntity, itemStack);
    }

    protected boolean isRandomlyTicking(BlockState blockState) {
        return true;
    }

    protected void randomTick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        NetZone.heal((Level)serverLevel, blockPos, blockState);
    }
}

