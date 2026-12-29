package com.stxmods.airwar;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Consumer;

public final class Net {
    private static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AirWar.ID, "main"), () -> "5", "5"::equals, "5"::equals);

    /** Set by the client. */
    public static Consumer<Pilot> pilotHandler = p -> {};

    public static Consumer<Open> openHandler = m -> {};
    public static Consumer<Status> statusHandler = m -> {};

    /** Server -> client: show the tablet or the designator screen. */
    public record Open(boolean designator, boolean offhand, boolean linked, int type, double droneX, double droneZ,
                       net.minecraft.core.BlockPos target, java.util.List<net.minecraft.core.BlockPos> history,
                       Mission mission, net.minecraft.core.BlockPos home, float fuel) {}
    public record Entry(String kind, int state, int distance) {}
    public record Picker(boolean offhand, java.util.List<Entry> drones) {}
    public static Consumer<Picker> pickerHandler = m -> {};
    public record Craft(net.minecraft.core.BlockPos bench, int index) {}
    /** Client -> server: an order from one of those screens. */
    public record Order(boolean offhand, int action, net.minecraft.core.BlockPos pos) {}
    /** Server -> client: where the drone on autopilot is. */
    public record Status(boolean active, double x, double z) {}

    public static Consumer<Boom> boomHandler = m -> {};
    public static Consumer<Launch> launchHandler = m -> {};
    /** Server -> client: one bullet flew from a to b. */
    public record Tracer(double ax, double ay, double az, double bx, double by, double bz) {}
    public static Consumer<Tracer> tracerHandler = m -> {};
    public record Contact(String kind, int x, int y, int z) {}
    /** Server -> client: contents of a radar screen. */
    public record RadarData(net.minecraft.core.BlockPos pos, boolean alarm, java.util.List<Contact> contacts) {}
    /** Client -> server: refresh the radar screen, or switch its alarm. */
    public record RadarAsk(net.minecraft.core.BlockPos pos, boolean toggle) {}
    public static Consumer<RadarData> radarHandler = m -> {};

    /** Server -> client: a drone blew up or broke apart. */
    public record Boom(double x, double y, double z, float power, int kind, float vx, float vy, float vz, boolean airburst) {}
    /** Server -> client: a plane left the catapult. */
    public record Launch(int id, double x, double y, double z, float yaw) {}

    /** Server -> client: take or release control. */
    public record Pilot(int id, boolean on, boolean watch) {}
    /** Client -> server: leave the remote. */
    public record Leave(int id, boolean detonate) {}
    /** Client -> server: stop watching the autopilot and fly. */
    public record TakeOver(int id) {}
    /** Client -> server: drone state, every tick. */
    public record State(int id, double x, double y, double z, float yaw, float pitch, float roll,
                        float vx, float vy, float vz, boolean crashed, float throttle) {}

    /** Client -> server: several waypoints. */
    public record Plan(boolean offhand, Mission mission, boolean start) {}
    /** Client -> server: fire / drop (land = false) or land, while piloting. */
    public record Trigger(int id, boolean land, float x, float y, float z) {}

    static void register() {
        CH.registerMessage(12, TakeOver.class,
                (m, b) -> b.writeVarInt(m.id),
                b -> new TakeOver(b.readVarInt()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer p = ctx.get().getSender();
                        DroneEntity d = owned(p, m.id);
                        if (d != null) d.takeOver(p);
                    });
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(13, Tracer.class,
                (m, b) -> { b.writeDouble(m.ax); b.writeDouble(m.ay); b.writeDouble(m.az); b.writeDouble(m.bx); b.writeDouble(m.by); b.writeDouble(m.bz); },
                b -> new Tracer(b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> tracerHandler.accept(m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(14, RadarData.class,
                (m, b) -> {
                    b.writeBlockPos(m.pos);
                    b.writeBoolean(m.alarm);
                    b.writeVarInt(m.contacts.size());
                    for (Contact c : m.contacts) { b.writeUtf(c.kind); b.writeInt(c.x); b.writeInt(c.y); b.writeInt(c.z); }
                },
                b -> {
                    net.minecraft.core.BlockPos pos = b.readBlockPos();
                    boolean alarm = b.readBoolean();
                    java.util.List<Contact> list = new java.util.ArrayList<>();
                    for (int i = Math.min(32, b.readVarInt()); i > 0; i--) list.add(new Contact(b.readUtf(), b.readInt(), b.readInt(), b.readInt()));
                    return new RadarData(pos, alarm, list);
                },
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> radarHandler.accept(m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(15, RadarAsk.class,
                (m, b) -> { b.writeBlockPos(m.pos); b.writeBoolean(m.toggle); },
                b -> new RadarAsk(b.readBlockPos(), b.readBoolean()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer p = ctx.get().getSender();
                        if (p == null || !p.level().hasChunkAt(m.pos) || p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(m.pos)) > 100
                                || !(p.level().getBlockEntity(m.pos) instanceof com.stxmods.airwar.block.RadarBlockEntity radar)) return;
                        if (m.toggle && p.mayBuild()) radar.toggleAlarm();
                        com.stxmods.airwar.block.AlarmRadarBlock.sendScreen(p.serverLevel(), m.pos, p);
                    });
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(8, Plan.class,
                (m, b) -> { b.writeBoolean(m.offhand); m.mission.write(b); b.writeBoolean(m.start); },
                b -> new Plan(b.readBoolean(), Mission.read(b), b.readBoolean()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> Orders.mission(ctx.get().getSender(), m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(10, Picker.class,
                (m, b) -> {
                    b.writeBoolean(m.offhand);
                    b.writeCollection(m.drones, (buf, e) -> { buf.writeUtf(e.kind()); buf.writeVarInt(e.state()); buf.writeVarInt(e.distance()); });
                },
                b -> new Picker(b.readBoolean(), b.readList(buf -> new Entry(buf.readUtf(), buf.readVarInt(), buf.readVarInt()))),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> pickerHandler.accept(m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(11, Craft.class,
                (m, b) -> { b.writeBlockPos(m.bench); b.writeVarInt(m.index); },
                b -> new Craft(b.readBlockPos(), b.readVarInt()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> com.stxmods.airwar.block.BenchRecipes.craft(ctx.get().getSender(), m.bench, m.index));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(9, Trigger.class,
                (m, b) -> { b.writeVarInt(m.id); b.writeBoolean(m.land); b.writeFloat(m.x); b.writeFloat(m.y); b.writeFloat(m.z); },
                b -> new Trigger(b.readVarInt(), b.readBoolean(), b.readFloat(), b.readFloat(), b.readFloat()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer p = ctx.get().getSender();
                        DroneEntity d = owned(p, m.id);
                        if (d == null) return;
                        if (m.land) d.startLanding(p);
                        else d.fire(p, new net.minecraft.world.phys.Vec3(m.x, m.y, m.z));
                    });
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(0, Pilot.class,
                (m, b) -> { b.writeVarInt(m.id); b.writeBoolean(m.on); b.writeBoolean(m.watch); },
                b -> new Pilot(b.readVarInt(), b.readBoolean(), b.readBoolean()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> pilotHandler.accept(m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(1, Leave.class,
                (m, b) -> { b.writeVarInt(m.id); b.writeBoolean(m.detonate); },
                b -> new Leave(b.readVarInt(), b.readBoolean()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        DroneEntity d = owned(ctx.get().getSender(), m.id);
                        ServerPlayer p = ctx.get().getSender();
                        if (d == null) {
                            if (p != null) Body.exit(p);
                            return;
                        }
                        if (m.detonate) d.detonate(); else d.release(p);
                    });
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(3, Boom.class,
                (m, b) -> {
                    b.writeDouble(m.x); b.writeDouble(m.y); b.writeDouble(m.z); b.writeFloat(m.power); b.writeVarInt(m.kind);
                    b.writeFloat(m.vx); b.writeFloat(m.vy); b.writeFloat(m.vz); b.writeBoolean(m.airburst);
                },
                b -> new Boom(b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat(), b.readVarInt(),
                        b.readFloat(), b.readFloat(), b.readFloat(), b.readBoolean()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> boomHandler.accept(m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(4, Launch.class,
                (m, b) -> { b.writeVarInt(m.id); b.writeDouble(m.x); b.writeDouble(m.y); b.writeDouble(m.z); b.writeFloat(m.yaw); },
                b -> new Launch(b.readVarInt(), b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> launchHandler.accept(m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(5, Open.class,
                (m, b) -> {
                    b.writeBoolean(m.designator); b.writeBoolean(m.offhand); b.writeBoolean(m.linked); b.writeVarInt(m.type);
                    b.writeDouble(m.droneX); b.writeDouble(m.droneZ);
                    b.writeNullable(m.target, FriendlyByteBuf::writeBlockPos);
                    b.writeCollection(m.history, FriendlyByteBuf::writeBlockPos);
                    m.mission.write(b);
                    b.writeNullable(m.home, FriendlyByteBuf::writeBlockPos);
                    b.writeFloat(m.fuel);
                },
                b -> new Open(b.readBoolean(), b.readBoolean(), b.readBoolean(), b.readVarInt(), b.readDouble(), b.readDouble(),
                        b.readNullable(FriendlyByteBuf::readBlockPos), b.readList(FriendlyByteBuf::readBlockPos),
                        Mission.read(b), b.readNullable(FriendlyByteBuf::readBlockPos), b.readFloat()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> openHandler.accept(m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(6, Order.class,
                (m, b) -> { b.writeBoolean(m.offhand); b.writeVarInt(m.action); b.writeNullable(m.pos, FriendlyByteBuf::writeBlockPos); },
                b -> new Order(b.readBoolean(), b.readVarInt(), b.readNullable(FriendlyByteBuf::readBlockPos)),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> Orders.handle(ctx.get().getSender(), m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CH.registerMessage(7, Status.class,
                (m, b) -> { b.writeBoolean(m.active); b.writeDouble(m.x); b.writeDouble(m.z); },
                b -> new Status(b.readBoolean(), b.readDouble(), b.readDouble()),
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> statusHandler.accept(m));
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CH.registerMessage(2, State.class, Net::write, Net::read,
                (m, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        DroneEntity d = owned(ctx.get().getSender(), m.id);
                        if (d != null) d.applyPilotState(m);
                    });
                    ctx.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    private static DroneEntity owned(ServerPlayer p, int id) {
        return p != null && p.level().getEntity(id) instanceof DroneEntity d && d.isPilot(p) ? d : null;
    }

    private static void write(State m, FriendlyByteBuf b) {
        b.writeVarInt(m.id);
        b.writeDouble(m.x); b.writeDouble(m.y); b.writeDouble(m.z);
        b.writeFloat(m.yaw); b.writeFloat(m.pitch); b.writeFloat(m.roll);
        b.writeFloat(m.vx); b.writeFloat(m.vy); b.writeFloat(m.vz);
        b.writeBoolean(m.crashed);b.writeFloat(m.throttle);
    }

    private static State read(FriendlyByteBuf b) {
        return new State(b.readVarInt(), b.readDouble(), b.readDouble(), b.readDouble(),
                b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readBoolean(), b.readFloat());
    }

    public static void toNear(net.minecraft.server.level.ServerLevel level, double x, double y, double z, Object msg) {
        CH.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(x, y, z, 1500, level.dimension())), msg);
    }

    public static void toServer(Object msg) { CH.sendToServer(msg); }
    public static void toPlayer(ServerPlayer p, Object msg) { CH.send(PacketDistributor.PLAYER.with(() -> p), msg); }
}
