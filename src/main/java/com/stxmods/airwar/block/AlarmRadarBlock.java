package com.stxmods.airwar.block;

import com.stxmods.airwar.AirWar;
import com.stxmods.airwar.DroneEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * Air-raid warning radar block.
 * Periodically scans a 256m radius for airborne drones, triggers the air-raid siren,
 * and notifies nearby players with distance and heading.
 */
public class AlarmRadarBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    public static final double RANGE = 256.0;
    private static final int CHECK_INTERVAL = 40;
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);

    public AlarmRadarBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RadarBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, CHECK_INTERVAL);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        AABB box = new AABB(pos).inflate(RANGE);
        List<DroneEntity> threats = level.getEntitiesOfClass(DroneEntity.class, box,
                d -> d.isAlive() && (d.isPiloted() || d.isAuto() || d.getDeltaMovement().horizontalDistanceSqr() > 0.02));
        boolean alarm = !(level.getBlockEntity(pos) instanceof RadarBlockEntity radar) || radar.alarm();
        if (alarm && !threats.isEmpty()) {
            DroneEntity nearest = threats.get(0);
            double best = nearest.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            for (DroneEntity d : threats) {
                double distSq = d.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                if (distSq < best) {
                    best = distSq;
                    nearest = d;
                }
            }
            int dist = (int) Math.sqrt(best);
            if (level.getGameTime() % 120L < CHECK_INTERVAL) {
                level.playSound(null, pos, AirWar.SND_SIREN.get(), SoundSource.BLOCKS, 3.0f, 1.0f);
            }
            AABB warnBox = new AABB(pos).inflate(64.0);
            for (ServerPlayer sp : level.getEntitiesOfClass(ServerPlayer.class, warnBox)) {
                sp.displayClientMessage(Component.translatable("msg.airwar.radar.alert", threats.size(), dist), true);
            }
        }
        level.scheduleTick(pos, this, CHECK_INTERVAL);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
            sendScreen(server, pos, sp);
            server.scheduleTick(pos, this, CHECK_INTERVAL);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** What the radar sees, for its screen: offsets north and east of the station. */
    public static void sendScreen(ServerLevel level, BlockPos pos, ServerPlayer p) {
        if (!(level.getBlockEntity(pos) instanceof RadarBlockEntity radar)) return;
        List<com.stxmods.airwar.Net.Contact> contacts = level.getEntitiesOfClass(DroneEntity.class,
                        new AABB(pos).inflate(RANGE), d -> d.isAlive() && (d.isPiloted() || d.isAuto() || !d.onGround()))
                .stream().limit(32)
                .map(d -> new com.stxmods.airwar.Net.Contact(d.droneType().id, (int) (d.getX() - pos.getX()),
                        (int) (d.getY() - pos.getY()), (int) (d.getZ() - pos.getZ())))
                .toList();
        com.stxmods.airwar.Net.toPlayer(p, new com.stxmods.airwar.Net.RadarData(pos, radar.alarm(), contacts));
    }
}
