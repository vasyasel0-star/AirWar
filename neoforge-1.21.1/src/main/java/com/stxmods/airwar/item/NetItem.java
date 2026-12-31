package com.stxmods.airwar.item;

import net.minecraft.core.BlockPos;
import com.stxmods.airwar.Data;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Anti-drone net. A plain click places one block. Sneak-click two corners to stretch the whole sheet:
 * the flat net fills a rectangle at the height of the first corner, the upright net builds a wall.
 */
public class NetItem extends BlockItem {
    private static final String CORNER = "Corner";
    private static final int SIDE = 32;
    private final boolean wall;

    public NetItem(Block block, Properties props, boolean wall) {
        super(block, props);
        this.wall = wall;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player p = ctx.getPlayer();
        if (p == null || !p.isShiftKeyDown()) return super.useOn(ctx);
        Level level = ctx.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ItemStack stack = ctx.getItemInHand();
        BlockPos here = new BlockPlaceContext(ctx).getClickedPos();
        if (!Data.orNew(stack).contains(CORNER)) {
            CompoundTag tag = Data.orNew(stack);
            tag.putLong(CORNER, here.asLong());
            Data.set(stack, tag);
            tell(p, "msg.airwar.net.first", here.getX(), here.getY(), here.getZ());
            return InteractionResult.SUCCESS;
        }
        BlockPos first = BlockPos.of(Data.orNew(stack).getLong(CORNER));
        List<BlockPos> cells = cells(first, here);
        if (cells == null) {
            tell(p, "msg.airwar.net.far", SIDE);
            return InteractionResult.SUCCESS;
        }
        forget(stack);
        int placed = 0, missing = 0;
        List<BlockPos> done = new ArrayList<>();
        for (BlockPos pos : cells) {
            if (!level.getBlockState(pos).canBeReplaced() || !level.mayInteract(p, pos)
                    || !p.mayUseItemAt(pos, ctx.getClickedFace(), stack)) continue;
            if (!p.getAbilities().instabuild && !takeOne(p)) {
                missing++;
                continue;
            }
            level.setBlock(pos, getBlock().defaultBlockState(), 3);
            done.add(pos);
            placed++;
        }
        for (BlockPos pos : done) { // connect the sheet once every block is there
            BlockState state = level.getBlockState(pos);
            level.setBlock(pos, Block.updateFromNeighbourShapes(state, level, pos), 3);
        }
        tell(p, missing > 0 ? "msg.airwar.net.short" : "msg.airwar.net.done", placed, missing);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (p.isShiftKeyDown() && Data.orNew(stack).contains(CORNER)) {
            forget(stack);
            if (!level.isClientSide) tell(p, "msg.airwar.net.cancel");
            return InteractionResultHolder.success(stack);
        }
        return super.use(level, p, hand);
    }

    private List<BlockPos> cells(BlockPos a, BlockPos b) {
        int dx = Math.abs(a.getX() - b.getX()), dz = Math.abs(a.getZ() - b.getZ()), dy = Math.abs(a.getY() - b.getY());
        if (dx >= SIDE || dz >= SIDE || wall && dy >= SIDE) return null;
        List<BlockPos> out = new ArrayList<>();
        if (!wall) {
            BlockPos.betweenClosed(a, new BlockPos(b.getX(), a.getY(), b.getZ())).forEach(p -> out.add(p.immutable()));
            return out;
        }
        // a straight line along the longer side; corners on one level give a wall three blocks high
        int low = Math.min(a.getY(), b.getY()), high = dy == 0 ? low + 2 : Math.max(a.getY(), b.getY());
        boolean alongX = dx >= dz;
        BlockPos from = new BlockPos(a.getX(), low, a.getZ());
        BlockPos to = new BlockPos(alongX ? b.getX() : a.getX(), high, alongX ? a.getZ() : b.getZ());
        BlockPos.betweenClosed(from, to).forEach(p -> out.add(p.immutable()));
        return out;
    }

    private boolean takeOne(Player p) {
        for (ItemStack s : p.getInventory().items) {
            if (s.is(this)) {
                s.shrink(1);
                return true;
            }
        }
        ItemStack off = p.getOffhandItem();
        if (!off.is(this)) return false;
        off.shrink(1);
        return true;
    }

    private static void forget(ItemStack stack) {
        CompoundTag tag = Data.orNew(stack);
        tag.remove(CORNER);
        Data.set(stack, tag);
    }

    private static void tell(Player p, String key, Object... args) {
        p.displayClientMessage(Component.translatable(key, args), true);
    }
}
