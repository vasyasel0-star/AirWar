package com.stxmods.airwar.content.drone;

import com.rbxlu.airsystem.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Invisible solid piece of a launcher: one per cell of the model's length. Blocks players and mobs only. */
public class LauncherPartBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty HEAVY = BooleanProperty.create("heavy");
    /** offset along the model's length + 4 */
    public static final IntegerProperty SLOT = IntegerProperty.create("slot", 0, 8);

    // {offset, minX, maxX, minZ, maxZ, height} in pixels, north facing (generated from the models)
    private static final double[][] LIGHT = {
            {-1, -6.1, 22.1, 3.5, 16, 25.0},
            {1, -6.3, 22.3, 0, 6.5, 20.6}};
    private static final double[][] BIG = {
            {-4, 2.4, 13.6, 4.7, 16.0, 32},
            {-3, -6.1, 22.1, 0.0, 15.9, 32},
            {-2, -1.7, 17.7, 0.0, 16.0, 29.8},
            {-1, -8.9, 24.9, 0.0, 16.0, 26.0},
            {1, -8.9, 24.9, 0.0, 15.8, 18.7},
            {2, -0.7, 20.2, 0.0, 16.0, 13.1},
            {3, -8.9, 24.9, 0.0, 16.0, 9.2},
            {4, 2.5, 13.5, 0.0, 3.2, 5.3}};

    public LauncherPartBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HEAVY, SLOT);
    }

    private static BlockPos cell(BlockPos master, Direction facing, int k) {
        // model "south" (+z) turns with the blockstate rotation
        return master.relative(facing.getOpposite(), k);
    }

    private static double[][] table(boolean heavy) {
        return heavy ? BIG : LIGHT;
    }

    public static boolean fits(BlockPlaceContext ctx, Direction facing, boolean heavy) {
        for (double[] r : table(heavy)) {
            BlockPos p = cell(ctx.getClickedPos(), facing, (int) r[0]);
            if (!ctx.getLevel().getBlockState(p).canBeReplaced()) {
                return false;
            }
        }
        return true;
    }

    public static void place(Level level, BlockPos master, Direction facing, boolean heavy) {
        for (double[] r : table(heavy)) {
            int k = (int) r[0];
            level.setBlock(cell(master, facing, k), ModBlocks.LAUNCHER_PART.get().defaultBlockState()
                    .setValue(FACING, facing).setValue(HEAVY, heavy).setValue(SLOT, k + 4), 3);
        }
    }

    /** Adds missing pieces to a launcher that was placed before they existed. */
    public static void heal(Level level, BlockPos master, Direction facing, boolean heavy) {
        for (double[] r : table(heavy)) {
            int k = (int) r[0];
            BlockPos p = cell(master, facing, k);
            if (level.getBlockState(p).canBeReplaced()) {
                level.setBlock(p, ModBlocks.LAUNCHER_PART.get().defaultBlockState()
                        .setValue(FACING, facing).setValue(HEAVY, heavy).setValue(SLOT, k + 4), 3);
            }
        }
    }

    public static void clear(Level level, BlockPos master, Direction facing, boolean heavy) {
        for (double[] r : table(heavy)) {
            BlockPos p = cell(master, facing, (int) r[0]);
            if (level.getBlockState(p).getBlock() instanceof LauncherPartBlock) {
                level.removeBlock(p, false);
            }
        }
    }

    private static BlockPos masterOf(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING), state.getValue(SLOT) - 4);
    }

    /** The launcher block behind a part, or the position itself. */
    public static BlockPos master(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof LauncherPartBlock ? masterOf(state, pos) : pos;
    }

    private static VoxelShape box(BlockState state, double top) {
        for (double[] r : table(state.getValue(HEAVY))) {
            if ((int) r[0] != state.getValue(SLOT) - 4) {
                continue;
            }
            int k = (int) r[0];
            boolean last = state.getValue(HEAVY) ? Math.abs(k) == 4 : true;
            double x1 = Math.min(r[1], 0), x2 = Math.max(r[2], 16);
            // no gaps between neighbouring pieces; only the far ends keep the model's length
            double z1 = last && k < 0 ? r[3] : 0, z2 = last && k > 0 ? r[4] : 16;
            double h = top;
            return switch (state.getValue(FACING)) {
                case EAST -> Block.box(16 - z2, 0, x1, 16 - z1, h, x2);
                case SOUTH -> Block.box(16 - x2, 0, 16 - z2, 16 - x1, h, 16 - z1);
                case WEST -> Block.box(z1, 0, 16 - x2, z2, h, 16 - x1);
                default -> Block.box(x1, 0, z1, x2, h, z2);
            };
        }
        return Shapes.empty();
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return box(state, 16);
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        // drones and projectiles pass, so a launch from the rail is not broken
        if (context instanceof EntityCollisionContext e && e.getEntity() instanceof LivingEntity) {
            return box(state, 24); // too high to step or jump onto
        }
        return Shapes.empty();
    }

    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!level.isClientSide && !state.is(newState.getBlock())) {
            BlockPos master = masterOf(state, pos);
            if (level.getBlockState(master).getBlock() instanceof LauncherBlock) {
                level.destroyBlock(master, true);
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        if (!level.isClientSide && player.isCreative()) {
            level.destroyBlock(masterOf(state, pos), false);
        }
        return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }
}
