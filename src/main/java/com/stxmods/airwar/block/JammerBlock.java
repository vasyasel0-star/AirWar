package com.stxmods.airwar.block;

import com.stxmods.airwar.DroneEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Electronic warfare (REW/EW) signal jammer block.
 * Tracks placed jammers per-level in memory and computes interference (0..1)
 * for nearby drones and pilots.
 */
public class JammerBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    public static final double RADIUS = 48.0;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);
    private static final Map<Level, Set<BlockPos>> ACTIVE = Collections.synchronizedMap(new WeakHashMap<>());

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
        if (!state.is(newState.getBlock())) {
            untrack(level, pos);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    private static Set<BlockPos> setFor(Level level) {
        synchronized (ACTIVE) {
            return ACTIVE.computeIfAbsent(level, l -> ConcurrentHashMap.newKeySet());
        }
    }

    public static void track(Level level, BlockPos pos) {
        if (level != null) setFor(level).add(pos.immutable());
    }

    public static void untrack(Level level, BlockPos pos) {
        if (level != null) {
            Set<BlockPos> s;
            synchronized (ACTIVE) {
                s = ACTIVE.get(level);
            }
            if (s != null) s.remove(pos);
        }
    }

    /** Returns 0.0 (no jamming) to 1.0 (full jamming) at the given world position. */
    public static float interferenceAt(Level level, Vec3 pos) {
        if (level == null || pos == null) return 0f;
        Set<BlockPos> set;
        synchronized (ACTIVE) {
            set = ACTIVE.get(level);
        }
        if (set == null || set.isEmpty()) return 0f;
        float maxJam = 0f;
        for (BlockPos jp : set) {
            if (!level.hasChunk(jp.getX() >> 4, jp.getZ() >> 4)) continue;
            if (!(level.getBlockState(jp).getBlock() instanceof JammerBlock)) {
                set.remove(jp);
                continue;
            }
            double dist = pos.distanceTo(Vec3.atCenterOf(jp));
            if (dist < RADIUS) {
                float strength = (float) (1.0 - dist / RADIUS);
                strength = Math.min(1f, strength * 1.15f);
                if (strength > maxJam) maxJam = strength;
            }
        }
        return maxJam;
    }

    /** Called client-side from a nearby scan when flying a drone (covers chunk loads on client). */
    public static float scanClientInterference(DroneEntity drone) {
        Level level = drone.level();
        float tracked = interferenceAt(level, drone.position());
        if (tracked > 0.05f) return tracked;
        return 0f;
    }
}
