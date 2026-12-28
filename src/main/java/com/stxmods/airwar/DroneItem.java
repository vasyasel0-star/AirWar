package com.stxmods.airwar;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class DroneItem extends Item {
    private final DroneType type;

    public DroneItem(DroneType type, Properties props) {
        super(props);
        this.type = type;
    }

    public DroneType type() { return type; }

    public boolean heavy() {
        return type == DroneType.FP_5 || type == DroneType.TU_141 || type == DroneType.PALIANYTSIA || type == DroneType.GERAN_5;
    }

    public boolean needsRail() {
        return heavy() || type.id.startsWith("shahed") || type == DroneType.GERAN_3;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide) {
            BlockPos clicked = ctx.getClickedPos();
            LauncherBlock rail = level.getBlockState(clicked).getBlock() instanceof LauncherBlock b ? b : null;
            boolean heavy = heavy(), needsRail = needsRail();
            if (needsRail && (rail == null || heavy && !rail.heavy)) {
                if (ctx.getPlayer() != null) {
                    ctx.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            heavy ? "msg.airwar.need_heavy" : "msg.airwar.need_launcher"), true);
                }
                return InteractionResult.FAIL;
            }
            BlockPos pos = clicked.relative(ctx.getClickedFace());
            DroneEntity drone = new DroneEntity(AirWar.DRONE.get(), level);
            drone.setDroneType(type);
            if (ctx.getItemInHand().hasTag() && ctx.getItemInHand().getTag().contains("Fuel")) {
                drone.setFuel(ctx.getItemInHand().getTag().getFloat("Fuel"));
            }
            if (ctx.getItemInHand().hasTag() && ctx.getItemInHand().getTag().contains("Ammo")) {
                drone.setAmmo(ctx.getItemInHand().getTag().getInt("Ammo"));
            }
            float yaw = ctx.getPlayer() == null ? 0 : ctx.getPlayer().getYRot();
            drone.moveTo(pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5, yaw, 0);
            if (rail != null && !type.quad) {
                float facing = level.getBlockState(clicked).getValue(LauncherBlock.FACING).toYRot();
                drone.moveTo(clicked.getX() + 0.5, clicked.getY() + 1.35, clicked.getZ() + 0.5, facing, rail.heavy ? -14 : -22.5f);
                drone.mounted = true;
            }
            level.addFreshEntity(drone);
            ctx.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
