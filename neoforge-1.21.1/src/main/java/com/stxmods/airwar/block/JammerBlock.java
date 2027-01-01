package com.stxmods.airwar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashSet;
import java.util.Set;

/**
 * Electronic warfare jammer. Up to 40 blocks: no take-off, a drone in the air loses control and falls.
 * 40..80: heavy noise. 80..120: light noise. Positions are saved with the world, so a jammer works
 * even when its own chunk is not loaded.
 */
public class JammerBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    public static final double KILL = 40, HEAVY = 80, LIGHT = 120;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);

    public JammerBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new JammerBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        track(level, pos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server) {
            Positions data = positions(server);
            if (data.set.remove(pos)) data.setDirty();
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    static void track(Level level, BlockPos pos) {
        if (level instanceof ServerLevel server) {
            Positions data = positions(server);
            if (data.set.add(pos.immutable())) data.setDirty();
        }
    }

    /** 1: the link is cut. 0.6..0.8 heavy noise, 0.2..0.4 light noise, 0 clean. Server only. */
    public static float interferenceAt(Level level, Vec3 at) {
        if (!(level instanceof ServerLevel server)) return 0f;
        Positions data = positions(server);
        if (data.set.isEmpty()) return 0f;
        double best = LIGHT * LIGHT + 1;
        var it = data.set.iterator();
        while (it.hasNext()) {
            BlockPos pos = it.next();
            double d = at.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (d >= best) continue;
            // removed by a command or a world editor
            if (server.hasChunkAt(pos) && !(server.getBlockState(pos).getBlock() instanceof JammerBlock)) {
                it.remove();
                data.setDirty();
                continue;
            }
            best = d;
        }
        double d = Math.sqrt(best);
        if (d <= KILL) return 1f;
        if (d <= HEAVY) return (float) (0.8 - 0.2 * (d - KILL) / (HEAVY - KILL));
        if (d <= LIGHT) return (float) (0.4 - 0.2 * (d - HEAVY) / (LIGHT - HEAVY));
        return 0f;
    }

    private static final class Positions extends SavedData {
        final Set<BlockPos> set = new HashSet<>();

        static Positions read(CompoundTag tag) {
            Positions p = new Positions();
            for (long at : tag.getLongArray("Jammers")) p.set.add(BlockPos.of(at));
            return p;
        }

        @Override
        public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
            tag.putLongArray("Jammers", set.stream().mapToLong(BlockPos::asLong).toArray());
            return tag;
        }
    }

    private static Positions positions(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(Positions::new, (tag, registries) -> Positions.read(tag), null), "airwar_jammers");
    }
}
