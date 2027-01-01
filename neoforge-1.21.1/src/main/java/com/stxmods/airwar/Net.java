package com.stxmods.airwar;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

public final class Net {
    private static final Map<Class<?>, CustomPacketPayload.Type<?>> TYPES = new HashMap<>();

    public interface Msg extends CustomPacketPayload {
        @Override default Type<? extends CustomPacketPayload> type() { return TYPES.get(getClass()); }
    }

    /** Set by the client. */
    public static Consumer<Pilot> pilotHandler = p -> {};

    public static Consumer<Open> openHandler = m -> {};
    public static Consumer<Status> statusHandler = m -> {};

    /** Server -> client: show the tablet or the designator screen. */
    public record Open(boolean designator, boolean offhand, boolean linked, int kind, double droneX, double droneZ,
                       net.minecraft.core.BlockPos target, java.util.List<net.minecraft.core.BlockPos> history,
                       Mission mission, net.minecraft.core.BlockPos home, float fuel) implements Msg {}
    public record Entry(String kind, int state, int distance) {}
    public record Picker(boolean offhand, java.util.List<Entry> drones) implements Msg {}
    public static Consumer<Picker> pickerHandler = m -> {};
    /** Client -> server: an order from one of those screens. */
    public record Order(boolean offhand, int action, net.minecraft.core.BlockPos pos) implements Msg {}
    /** Server -> client: where the drone on autopilot is. */
    public record Status(boolean active, double x, double z) implements Msg {}

    public static Consumer<Boom> boomHandler = m -> {};
    public static Consumer<Launch> launchHandler = m -> {};
    /** Server -> client: one bullet flew from a to b. */
    public record Tracer(double ax, double ay, double az, double bx, double by, double bz) implements Msg {}
    public static Consumer<Tracer> tracerHandler = m -> {};
    public record Contact(String kind, int x, int y, int z) {}
    /** Server -> client: contents of a radar screen. */
    public record RadarData(net.minecraft.core.BlockPos pos, boolean alarm, java.util.List<Contact> contacts) implements Msg {}
    /** Client -> server: refresh the radar screen, or switch its alarm. */
    public record RadarAsk(net.minecraft.core.BlockPos pos, boolean toggle) implements Msg {}
    public static Consumer<RadarData> radarHandler = m -> {};

    /** Server -> client: a drone blew up or broke apart. */
    public record Boom(double x, double y, double z, float power, int kind, float vx, float vy, float vz, boolean airburst) implements Msg {}
    /** Server -> client: a plane left the catapult. */
    public record Launch(int id, double x, double y, double z, float yaw) implements Msg {}

    /** Server -> client: take or release control. */
    public record Pilot(int id, boolean on, boolean watch) implements Msg {}
    /** Client -> server: leave the remote. */
    public record Leave(int id, boolean detonate) implements Msg {}
    /** Client -> server: stop watching the autopilot and fly. */
    public record TakeOver(int id) implements Msg {}
    /** Client -> server: drone state, every tick. */
    public record State(int id, double x, double y, double z, float yaw, float pitch, float roll,
                        float vx, float vy, float vz, boolean crashed, float throttle) implements Msg {}

    /** Client -> server: several waypoints. */
    public record Plan(boolean offhand, Mission mission, boolean start) implements Msg {}
    /** Client -> server: fire / drop (land = false) or land, while piloting. */
    public record Trigger(int id, boolean land, float x, float y, float z) implements Msg {}

    static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("7");
        toServer(r, "takeover", TakeOver.class, (m, b) -> b.writeVarInt(m.id),
                b -> new TakeOver(b.readVarInt()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> {
                        ServerPlayer p = sender(ctx);
                        DroneEntity d = owned(p, m.id);
                        if (d != null) d.takeOver(p);
                    });
                });
        toClient(r, "tracer", Tracer.class, (m, b) -> { b.writeDouble(m.ax); b.writeDouble(m.ay); b.writeDouble(m.az); b.writeDouble(m.bx); b.writeDouble(m.by); b.writeDouble(m.bz); },
                b -> new Tracer(b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> tracerHandler.accept(m));
                });
        toClient(r, "radardata", RadarData.class, (m, b) -> {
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
                    ctx.enqueueWork(() -> radarHandler.accept(m));
                });
        toServer(r, "radarask", RadarAsk.class, (m, b) -> { b.writeBlockPos(m.pos); b.writeBoolean(m.toggle); },
                b -> new RadarAsk(b.readBlockPos(), b.readBoolean()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> {
                        ServerPlayer p = sender(ctx);
                        if (p == null || !p.level().hasChunkAt(m.pos) || p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(m.pos)) > 100
                                || !(p.level().getBlockEntity(m.pos) instanceof com.stxmods.airwar.block.RadarBlockEntity radar)) return;
                        if (m.toggle && p.mayBuild()) radar.toggleAlarm();
                        com.stxmods.airwar.block.AlarmRadarBlock.sendScreen(p.serverLevel(), m.pos, p);
                    });
                });
        toServer(r, "plan", Plan.class, (m, b) -> { b.writeBoolean(m.offhand); m.mission.write(b); b.writeBoolean(m.start); },
                b -> new Plan(b.readBoolean(), Mission.read(b), b.readBoolean()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> Orders.mission(sender(ctx), m));
                });
        toClient(r, "picker", Picker.class, (m, b) -> {
                    b.writeBoolean(m.offhand);
                    b.writeCollection(m.drones, (buf, e) -> { buf.writeUtf(e.kind()); buf.writeVarInt(e.state()); buf.writeVarInt(e.distance()); });
                },
                b -> new Picker(b.readBoolean(), b.readList(buf -> new Entry(buf.readUtf(), buf.readVarInt(), buf.readVarInt()))),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> pickerHandler.accept(m));
                });
        toServer(r, "trigger", Trigger.class, (m, b) -> { b.writeVarInt(m.id); b.writeBoolean(m.land); b.writeFloat(m.x); b.writeFloat(m.y); b.writeFloat(m.z); },
                b -> new Trigger(b.readVarInt(), b.readBoolean(), b.readFloat(), b.readFloat(), b.readFloat()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> {
                        ServerPlayer p = sender(ctx);
                        DroneEntity d = owned(p, m.id);
                        if (d == null) return;
                        if (m.land) d.startLanding(p);
                        else d.fire(p, new net.minecraft.world.phys.Vec3(m.x, m.y, m.z));
                    });
                });
        toClient(r, "pilot", Pilot.class, (m, b) -> { b.writeVarInt(m.id); b.writeBoolean(m.on); b.writeBoolean(m.watch); },
                b -> new Pilot(b.readVarInt(), b.readBoolean(), b.readBoolean()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> pilotHandler.accept(m));
                });
        toServer(r, "leave", Leave.class, (m, b) -> { b.writeVarInt(m.id); b.writeBoolean(m.detonate); },
                b -> new Leave(b.readVarInt(), b.readBoolean()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> {
                        DroneEntity d = owned(sender(ctx), m.id);
                        ServerPlayer p = sender(ctx);
                        if (d == null) {
                            if (p != null) Body.exit(p);
                            return;
                        }
                        if (m.detonate) d.detonate(); else d.release(p);
                    });
                });
        toClient(r, "boom", Boom.class, (m, b) -> {
                    b.writeDouble(m.x); b.writeDouble(m.y); b.writeDouble(m.z); b.writeFloat(m.power); b.writeVarInt(m.kind);
                    b.writeFloat(m.vx); b.writeFloat(m.vy); b.writeFloat(m.vz); b.writeBoolean(m.airburst);
                },
                b -> new Boom(b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat(), b.readVarInt(),
                        b.readFloat(), b.readFloat(), b.readFloat(), b.readBoolean()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> boomHandler.accept(m));
                });
        toClient(r, "launch", Launch.class, (m, b) -> { b.writeVarInt(m.id); b.writeDouble(m.x); b.writeDouble(m.y); b.writeDouble(m.z); b.writeFloat(m.yaw); },
                b -> new Launch(b.readVarInt(), b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> launchHandler.accept(m));
                });
        toClient(r, "open", Open.class, (m, b) -> {
                    b.writeBoolean(m.designator); b.writeBoolean(m.offhand); b.writeBoolean(m.linked); b.writeVarInt(m.kind);
                    b.writeDouble(m.droneX); b.writeDouble(m.droneZ);
                    b.writeNullable(m.target, (buf, at) -> buf.writeBlockPos(at));
                    b.writeCollection(m.history, (buf, at) -> buf.writeBlockPos(at));
                    m.mission.write(b);
                    b.writeNullable(m.home, (buf, at) -> buf.writeBlockPos(at));
                    b.writeFloat(m.fuel);
                },
                b -> new Open(b.readBoolean(), b.readBoolean(), b.readBoolean(), b.readVarInt(), b.readDouble(), b.readDouble(),
                        b.readNullable(buf -> buf.readBlockPos()), b.readList(buf -> buf.readBlockPos()),
                        Mission.read(b), b.readNullable(buf -> buf.readBlockPos()), b.readFloat()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> openHandler.accept(m));
                });
        toServer(r, "order", Order.class, (m, b) -> { b.writeBoolean(m.offhand); b.writeVarInt(m.action); b.writeNullable(m.pos, (buf, at) -> buf.writeBlockPos(at)); },
                b -> new Order(b.readBoolean(), b.readVarInt(), b.readNullable(buf -> buf.readBlockPos())),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> Orders.handle(sender(ctx), m));
                });
        toClient(r, "status", Status.class, (m, b) -> { b.writeBoolean(m.active); b.writeDouble(m.x); b.writeDouble(m.z); },
                b -> new Status(b.readBoolean(), b.readDouble(), b.readDouble()),
                (m, ctx) -> {
                    ctx.enqueueWork(() -> statusHandler.accept(m));
                });
        toServer(r, "state", State.class, Net::write, Net::read,
                (m, ctx) -> {
                    ctx.enqueueWork(() -> {
                        DroneEntity d = owned(sender(ctx), m.id);
                        if (d != null) d.applyPilotState(m);
                    });
                });
    }

    private static <T extends Msg> CustomPacketPayload.Type<T> type(String name, Class<T> cls) {
        CustomPacketPayload.Type<T> t = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AirWar.ID, name));
        TYPES.put(cls, t);
        return t;
    }

    private static <T extends Msg> StreamCodec<RegistryFriendlyByteBuf, T> codec(BiConsumer<T, FriendlyByteBuf> write,
                                                                                Function<FriendlyByteBuf, T> read) {
        return StreamCodec.of((b, m) -> write.accept(m, b), read::apply);
    }

    private static <T extends Msg> void toServer(PayloadRegistrar r, String name, Class<T> cls, BiConsumer<T, FriendlyByteBuf> write,
                                                Function<FriendlyByteBuf, T> read, BiConsumer<T, IPayloadContext> handle) {
        r.playToServer(type(name, cls), codec(write, read), handle::accept);
    }

    private static <T extends Msg> void toClient(PayloadRegistrar r, String name, Class<T> cls, BiConsumer<T, FriendlyByteBuf> write,
                                                Function<FriendlyByteBuf, T> read, BiConsumer<T, IPayloadContext> handle) {
        r.playToClient(type(name, cls), codec(write, read), handle::accept);
    }

    private static ServerPlayer sender(IPayloadContext ctx) {
        return ctx.player() instanceof ServerPlayer p ? p : null;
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

    public static void toNear(net.minecraft.server.level.ServerLevel level, double x, double y, double z, Msg msg) {
        PacketDistributor.sendToPlayersNear(level, null, x, y, z, 1500, msg);
    }

    public static void toServer(Msg msg) { PacketDistributor.sendToServer(msg); }
    public static void toPlayer(ServerPlayer p, Msg msg) { PacketDistributor.sendToPlayer(p, msg); }
}
