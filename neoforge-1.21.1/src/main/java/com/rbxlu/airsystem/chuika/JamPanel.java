/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.renderer.GameRenderer
 *  net.minecraft.network.protocol.common.custom.CustomPacketPayload
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.Vec3
 *  net.neoforged.neoforge.client.event.ScreenEvent$KeyPressed$Pre
 *  net.neoforged.neoforge.client.event.ScreenEvent$MouseButtonPressed$Pre
 *  net.neoforged.neoforge.client.event.ScreenEvent$Render$Post
 *  net.neoforged.neoforge.network.PacketDistributor
 *  org.joml.Vector3f
 */
package com.rbxlu.airsystem.chuika;

import com.rbxlu.airsystem.chuika.ChuikaClient;
import com.rbxlu.airsystem.chuika.ChuikaMod;
import com.rbxlu.airsystem.chuika.JamClient;
import com.rbxlu.airsystem.chuika.JamOrigin;
import com.rbxlu.airsystem.chuika.SwitchPayload;
import com.rbxlu.airsystem.client.ClientDroneStore;
import com.rbxlu.airsystem.client.Theme;
import com.rbxlu.airsystem.client.screen.DroneFeedScreen;
import com.rbxlu.airsystem.util.RC;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

public final class JamPanel {
    private static final int CW = 78;
    private static final int CH = 74;
    private static final int MAXC = 6;
    private static final int MAXN = 18;
    private static final Set<String> ICONS = new HashSet<String>(Arrays.asList("bayraktar_tb2", "bober", "eleron_3", "fpv_10", "fpv_7", "fpv_scout", "furia", "garpiya_a1", "geran_2", "geran_3", "gerbera", "granat_4", "kub_bla", "lancet_1", "lancet_3", "leleka_100", "liutyi", "orion", "orlan_10", "orlan_30", "pd_2", "ram_ii", "s_70", "shahed_101", "shahed_107", "shahed_129", "shahed_131", "shahed_136", "shahed_238", "shark", "supercam_s350", "uj_22", "vampire", "zala_421_08", "zala_421_16e"));
    private static boolean open;
    private static boolean picked;
    private static Screen last;
    private static long switchUntil;
    private static final List<ClientDroneStore.ClientDrone> list;
    private static int lx;
    private static int ly;
    private static int lw;
    private static int lh;
    private static int shown;
    private static Field thermalF;
    private static Method fovM;

    private JamPanel() {
    }

    public static boolean switching() {
        return System.currentTimeMillis() < switchUntil;
    }

    public static void beforeClosing() {
        if (JamPanel.switching()) {
            try {
                Field field = RC.getDeclaredField(ChuikaClient.class, "bound");
                field.setAccessible(true);
                field.set(null, null);
            }
            catch (Throwable throwable) {
                RC.log(throwable);
                Throwable throwable2 = throwable;
            }
        }
    }

    public static boolean eligible(ClientDroneStore.ClientDrone clientDrone) {
        if (clientDrone == null) {
            return false;
        }
        String string = clientDrone.kind().getId();
        return "fpv_10".equals(string) || "fpv_scout".equals(string) || "fpv_7".equals(string);
    }

    private static boolean active(Screen screen) {
        return screen instanceof DroneFeedScreen && ChuikaClient.isChuika(screen);
    }

    private static double dist2(ClientDroneStore.ClientDrone clientDrone) {
        double d = clientDrone.position().x - JamOrigin.cx;
        double d2 = clientDrone.position().z - JamOrigin.cz;
        return d * d + d2 * d2;
    }

    private static void collect(Minecraft minecraft, DroneFeedScreen droneFeedScreen) {
        list.clear();
        if (!JamOrigin.has && minecraft.player != null) {
            JamOrigin.cx = minecraft.player.getX();
            JamOrigin.cz = minecraft.player.getZ();
        }
        for (ClientDroneStore.ClientDrone clientDrone3 : ClientDroneStore.drones()) {
            if (clientDrone3.state() == null || !clientDrone3.state().isAirborne() || clientDrone3.state().isFinished() || !(JamPanel.dist2(clientDrone3) <= 40000.0)) continue;
            list.add(clientDrone3);
        }
        Collections.sort(list, (clientDrone, clientDrone2) -> Integer.compare(clientDrone.netId(), clientDrone2.netId()));
        shown = Math.min(list.size(), 18);
        int n = Math.max(1, Math.min(6, Math.max(shown, 3)));
        int n2 = Math.max(1, (shown + n - 1) / n);
        lw = n * 78 + 16;
        lh = n2 * 74 + 44;
        lx = (droneFeedScreen.width - lw) / 2;
        ly = Math.max(8, (droneFeedScreen.height - lh) / 2 - 20);
    }

    private static int cellX(int n, int n2) {
        return lx + 8 + n % n2 * 78;
    }

    private static int cellY(int n, int n2) {
        return ly + 28 + n / n2 * 74;
    }

    private static int cols() {
        return Math.max(1, Math.min(6, Math.max(shown, 3)));
    }

    private static String name(ClientDroneStore.ClientDrone clientDrone) {
        return clientDrone.kind().getId().toUpperCase().replace('_', ' ');
    }

    public static void onKey(ScreenEvent.KeyPressed.Pre pre) {
        try {
            if (pre.getKeyCode() == 258 && JamPanel.active(pre.getScreen())) {
                open = !open;
                pre.setCanceled(true);
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    public static void onMouse(ScreenEvent.MouseButtonPressed.Pre pre) {
        try {
            Screen screen = pre.getScreen();
            if (!(open && pre.getButton() == 0 && screen instanceof DroneFeedScreen && JamPanel.active(screen))) {
                return;
            }
            double d = pre.getMouseX();
            double d2 = pre.getMouseY();
            if (d < (double)lx || d > (double)(lx + lw) || d2 < (double)ly || d2 > (double)(ly + lh)) {
                return;
            }
            pre.setCanceled(true);
            DroneFeedScreen droneFeedScreen = (DroneFeedScreen)screen;
            ClientDroneStore.ClientDrone clientDrone = droneFeedScreen.drone();
            int n = JamPanel.cols();
            for (int i = 0; i < shown; ++i) {
                int n2 = JamPanel.cellX(i, n);
                int n3 = JamPanel.cellY(i, n);
                if (!(d >= (double)n2) || !(d < (double)(n2 + 78 - 4)) || !(d2 >= (double)n3) || !(d2 < (double)(n3 + 74 - 4))) continue;
                ClientDroneStore.ClientDrone clientDrone2 = list.get(i);
                if (clientDrone != null && clientDrone.netId() == clientDrone2.netId()) {
                    open = false;
                    return;
                }
                picked = true;
                open = false;
                long l = System.currentTimeMillis();
                switchUntil = l + 4000L;
                ChuikaMod.ARMED_AT = l;
                PacketDistributor.sendToServer((CustomPacketPayload)new SwitchPayload(clientDrone2.netId(), 2), (CustomPacketPayload[])new CustomPacketPayload[0]);
                return;
            }
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
    }

    private static boolean thermalOn() {
        try {
            if (thermalF == null) {
                thermalF = RC.getDeclaredField(JamClient.class, "thermal");
                thermalF.setAccessible(true);
            }
            return thermalF.getBoolean(null);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
            return false;
        }
    }

    private static void blob(GuiGraphics guiGraphics, Vec3 vec3, Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, double d, int n, int n2, double d2, double d3, double d4, double d5, double d6) {
        double d7 = d2 - vec3.x;
        double d8 = d3 - vec3.y;
        double d9 = d4 - vec3.z;
        double d10 = d7 * (double)vector3f.x + d8 * (double)vector3f.y + d9 * (double)vector3f.z;
        if (d10 < 1.0 || d10 > 180.0) {
            return;
        }
        double d11 = -(d7 * (double)vector3f3.x + d8 * (double)vector3f3.y + d9 * (double)vector3f3.z);
        double d12 = d7 * (double)vector3f2.x + d8 * (double)vector3f2.y + d9 * (double)vector3f2.z;
        double d13 = (double)n2 / 2.0 / d / d10;
        double d14 = (double)n / 2.0 + d11 * d13;
        double d15 = (double)n2 / 2.0 - d12 * d13;
        double d16 = Math.max(2.5, d5 * 0.5 * d13 * 1.15);
        double d17 = Math.max(3.5, d6 * 0.5 * d13 * 1.1);
        if (d14 < -d16 || d14 > (double)n + d16 || d15 < -d17 || d15 > (double)n2 + d17) {
            return;
        }
        double[] dArray = new double[]{1.0, 0.68, 0.38};
        int[] nArray = new int[]{Theme.map(-1862328320), Theme.map(-1325434368), Theme.map(-788541376)};
        for (int i = 0; i < 3; ++i) {
            double d18 = d17 * dArray[i];
            double d19 = d16 * dArray[i];
            int n3 = (int)d18;
            for (int j = -n3; j <= n3; ++j) {
                double d20 = d18 <= 0.0 ? 0.0 : (double)j / d18;
                int n4 = (int)(d19 * Math.sqrt(Math.max(0.0, 1.0 - d20 * d20)));
                int n5 = (int)d15 + j;
                guiGraphics.fill((int)d14 - n4, n5, (int)d14 + n4 + 1, n5 + 1, nArray[i]);
            }
        }
    }

    private static void heat(Minecraft minecraft, DroneFeedScreen droneFeedScreen, GuiGraphics guiGraphics) {
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vec3 vec3 = camera.getPosition();
        Vector3f vector3f = camera.getLookVector();
        Vector3f vector3f2 = camera.getUpVector();
        Vector3f vector3f3 = camera.getLeftVector();
        double d = 70.0;
        try {
            if (fovM == null) {
                fovM = RC.getDeclaredMethod(GameRenderer.class, "getFov", new Class[]{Camera.class, Float.TYPE, Boolean.TYPE});
                fovM.setAccessible(true);
            }
            d = (Double)fovM.invoke(minecraft.gameRenderer, camera, Float.valueOf(1.0f), true);
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable2 = throwable;
        }
        double d2 = Math.tan(Math.toRadians(d) / 2.0);
        int n = droneFeedScreen.width;
        int n2 = droneFeedScreen.height;
        for (Object object : minecraft.level.entitiesForRendering()) {
            if (!(object instanceof LivingEntity) || object == minecraft.player || object.getClass().getSimpleName().equals("ArmorStand")) continue;
            JamPanel.blob(guiGraphics, vec3, vector3f, vector3f2, vector3f3, d2, n, n2, object.getX(), object.getY() + (double)object.getBbHeight() * 0.5, object.getZ(), object.getBbWidth(), object.getBbHeight());
        }
        ClientDroneStore.ClientDrone clientDrone = droneFeedScreen.drone();
        for (ClientDroneStore.ClientDrone clientDrone2 : ClientDroneStore.drones()) {
            if (clientDrone != null && clientDrone2.netId() == clientDrone.netId() || clientDrone2.state() == null || !clientDrone2.state().isAirborne()) continue;
            Vec3 vec32 = clientDrone2.position();
            JamPanel.blob(guiGraphics, vec3, vector3f, vector3f2, vector3f3, d2, n, n2, vec32.x, vec32.y, vec32.z, 1.2, 0.6);
        }
    }

    public static void render(ScreenEvent.Render.Post post) {
        try {
            Throwable throwable;
            Screen screen = post.getScreen();
            if (!(screen instanceof DroneFeedScreen)) {
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            DroneFeedScreen droneFeedScreen = (DroneFeedScreen)screen;
            if (JamPanel.thermalOn()) {
                try {
                    JamPanel.heat(minecraft, droneFeedScreen, post.getGuiGraphics());
                }
                catch (Throwable throwable2) {
                    RC.log(throwable2);
                    throwable = throwable2;
                }
            }
            if (!JamPanel.active(screen)) {
                return;
            }
            if (screen != last) {
                last = screen;
                switchUntil = 0L;
                open = !picked;
                picked = false;
            }
            if (!open) {
                return;
            }
            JamPanel.collect(minecraft, droneFeedScreen);
            net.minecraft.client.gui.GuiGraphics guiGraphics = post.getGuiGraphics();
            Font font = minecraft.font;
            guiGraphics.fill(0, 0, droneFeedScreen.width, droneFeedScreen.height, Theme.map(-1342177280));
            guiGraphics.fill(lx - 2, ly - 2, lx + lw + 2, ly + lh + 2, Theme.map(-12624065));
            guiGraphics.fill(lx, ly, lx + lw, ly + lh, Theme.map(-267381488));
            guiGraphics.fill(lx, ly, lx + lw, ly + 20, Theme.map(-14996709));
            guiGraphics.drawString(font, "\u041f\u0423\u041b\u042c\u0422 \u0427\u0423\u0419\u041a\u0410  \u2014  \u0412\u042b\u0411\u041e\u0420 \u0414\u0420\u041e\u041d\u0410", lx + 8, ly + 6, Theme.map(-6297441));
            String string = shown + " / 200 m";
            guiGraphics.drawString(font, string, lx + lw - 8 - font.width(string), ly + 6, Theme.map(-7362417));
            ClientDroneStore.ClientDrone clientDrone = droneFeedScreen.drone();
            if (shown == 0) {
                String string2 = "\u041d\u0435\u0442 \u0434\u0440\u043e\u043d\u043e\u0432 \u0432 \u0437\u043e\u043d\u0435 200 \u0431\u043b\u043e\u043a\u043e\u0432";
                guiGraphics.drawString(font, string2, lx + (lw - font.width(string2)) / 2, ly + 40, Theme.map(-4144960));
            }
            int n = JamPanel.cols();
            int n2 = post.getMouseX();
            int n3 = post.getMouseY();
            for (int i = 0; i < shown; ++i) {
                String string3;
                boolean bl;
                ClientDroneStore.ClientDrone clientDrone2 = list.get(i);
                int n4 = JamPanel.cellX(i, n);
                int n5 = JamPanel.cellY(i, n);
                boolean bl2 = n2 >= n4 && n2 < n4 + 78 - 4 && n3 >= n5 && n3 < n5 + 74 - 4;
                boolean bl3 = bl = clientDrone != null && clientDrone.netId() == clientDrone2.netId();
                guiGraphics.fill(n4, n5, n4 + 78 - 4, n5 + 74 - 4, bl ? Theme.map(-13673937) : (bl2 ? Theme.map(-14009814) : Theme.map(-15196136)));
                if (bl2 || bl) {
                    int n6 = bl ? Theme.map(-8586116) : Theme.map(-5189456);
                    guiGraphics.fill(n4, n5, n4 + 78 - 4, n5 + 1, n6);
                    guiGraphics.fill(n4, n5 + 74 - 5, n4 + 78 - 4, n5 + 74 - 4, n6);
                    guiGraphics.fill(n4, n5, n4 + 1, n5 + 74 - 4, n6);
                    guiGraphics.fill(n4 + 78 - 5, n5, n4 + 78 - 4, n5 + 74 - 4, n6);
                }
                if (ICONS.contains(string3 = clientDrone2.kind().getId())) {
                    guiGraphics.blit(ResourceLocation.fromNamespaceAndPath((String)"airwar", (String)("textures/item/" + string3 + ".png")), n4 + 17, n5 + 3, 40, 40, 0.0f, 0.0f, 64, 64, 64, 64);
                } else {
                    guiGraphics.fill(n4 + 17, n5 + 6, n4 + 53, n5 + 40, Theme.map(-12957126));
                }
                String string4 = JamPanel.name(clientDrone2);
                while (string4.length() > 3 && font.width(string4) > 70) {
                    string4 = string4.substring(0, string4.length() - 1);
                }
                guiGraphics.drawString(font, string4, n4 + (74 - font.width(string4)) / 2, n5 + 46, Theme.map(-2039584));
                String string5 = (int)Math.sqrt(JamPanel.dist2(clientDrone2)) + " m";
                guiGraphics.drawString(font, string5, n4 + (74 - font.width(string5)) / 2, n5 + 57, bl ? Theme.map(-6297441) : Theme.map(-7362417));
            }
            String string6 = "[TAB] \u0437\u0430\u043a\u0440\u044b\u0442\u044c / \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u043f\u0443\u043b\u044c\u0442   \u2022   \u041a\u043b\u0438\u043a \u043f\u043e \u0434\u0440\u043e\u043d\u0443 \u2014 \u043a\u0430\u043c\u0435\u0440\u0430";
            guiGraphics.drawString(font, string6, lx + (lw - font.width(string6)) / 2, ly + lh - 12, Theme.map(-9404304));
        }
        catch (Throwable throwable) {
            RC.log(throwable);
            Throwable throwable3 = throwable;
        }
    }

    static {
        list = new ArrayList<ClientDroneStore.ClientDrone>();
    }
}

