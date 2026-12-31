package com.stxmods.airwar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.serialization.MapCodec;

/** Drone assembly workbench, two blocks wide: the main half and its extension to the side. */
public class BenchBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty EXTENSION = BooleanProperty.create("extension");

    public static final MapCodec<BenchBlock> CODEC = simpleCodec(BenchBlock::new);

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return CODEC; }

    public BenchBlock(Properties props) {
        super(props);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EXTENSION, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, EXTENSION);
    }

    private static BlockPos other(BlockState state, BlockPos pos) {
        Direction side = state.getValue(FACING).getClockWise();
        return pos.relative(state.getValue(EXTENSION) ? side.getOpposite() : side);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState state = defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
        return ctx.getLevel().getBlockState(other(state, ctx.getClickedPos())).canBeReplaced(ctx) ? state : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(other(state, pos), state.setValue(EXTENSION, true), 3);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        if (neighborPos.equals(other(state, pos))
                && !(neighbor.is(this) && neighbor.getValue(EXTENSION) != state.getValue(EXTENSION))) {
            return Blocks.AIR.defaultBlockState(); // half of the bench is gone
        }
        return state;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // creative: breaking the extension must not drop the bench
        if (!level.isClientSide && player.isCreative() && state.getValue(EXTENSION)) {
            level.setBlock(other(state, pos), Blocks.AIR.defaultBlockState(), 35);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer p) {
            p.openMenu(new SimpleMenuProvider(
                    (id, inventory, who) -> new BenchMenu(id, inventory, ContainerLevelAccess.create(level, pos)),
                    Component.translatable("screen.airwar.bench")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
