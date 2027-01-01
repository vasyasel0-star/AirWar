package com.stxmods.airwar.client;

import com.stxmods.airwar.AirWar;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * Portrait "tablet" flight manual in the user's original Detroit: Become Human style.
 * Blue-grey glass gradient, thin light frame, side button rail, slide-in page transitions,
 * real item icons in dark glass cards, and auto-pagination.
 */
public final class ManualScreen extends Screen {
    private static final int PW = 200;
    private static final int PH = 260;
    private static final int SIDE = 50;
    private static final int TOTAL_W = PW + 6 + SIDE;
    private static final int BODY_TOP = 24;
    private static final int BODY_BOTTOM = PH - 22;
    private static final int TXT_W = PW - 28;
    private static int WHITE = 0xFFFFFFFF;
    private static int BODY = 0xFFDDE7F0;
    private static int GREY = 0xFF8FA5BA;
    private static int BLUE = 0xFF58B8F0;
    private static int LINE = 0xFF3C5470;

    /** kind: 0 title, 1 subtitle, 2 paragraph, 3 pictures, 4 gap, 5 label (blue) */
    private record Block(int kind, String text, String[] items) {}

    private final List<List<Block>> pages = new ArrayList<>();
    private int page;
    private int prevPage;
    private long flipAt;
    private boolean ru;
    private float scale = 1.0F;
    private float ox;
    private float oy;

    public ManualScreen() {
        super(Component.literal("AirWar"));
    }

    @Override
    protected void init() {
        try {
            this.ru = this.minecraft != null && this.minecraft.getLanguageManager().getSelected().startsWith("ru");
        } catch (Throwable t) {
            this.ru = true;
        }
        this.build();
        this.page = Math.max(0, Math.min(this.page, this.pages.size() - 1));
    }

    private String t(String ruText, String enText) {
        return this.ru ? ruText : enText;
    }

    private String k(net.minecraft.client.KeyMapping mapping) {
        try {
            return mapping.getTranslatedKeyMessage().getString();
        } catch (Throwable e) {
            return "?";
        }
    }

    private void build() {
        List<Block> all = new ArrayList<>();
        all.add(new Block(0, t("РУКОВОДСТВО ПО ПОЛЁТУ", "FLIGHT MANUAL"), null));
        all.add(new Block(1, t("Всё, что нужно оператору БПЛА", "Everything a UAV operator needs"), null));
        all.add(new Block(3, "", new String[]{"remote_control", "target_designator", "chuika"}));
        all.add(new Block(2, t(
                "Это руководство описывает основные устройства мода AirWar и управление дроном. Листай страницы стрелками, колёсиком мыши или кнопками справа. Esc — выйти.",
                "This manual covers the main AirWar devices and how to fly a drone. Turn pages with arrows, scroll wheel, or the buttons on the right. Esc closes it."), null));
        all.add(new Block(4, "", null));
        all.add(new Block(5, t("С ЧЕГО НАЧАТЬ", "GETTING STARTED"), null));
        all.add(new Block(2, t(
                "1. Поставь дрон правым кликом по блоку (для тяжёлых и Шахедов — на пусковую).\n2. ПКМ пустым пультом привяжет ближайший дрон, или кликни пультом по нужному. На экране пульта загорится СВЯЗЬ ОК.\n3. ПКМ пультом — список дронов. Выбери дрон: автопилот, ручной старт, домой, посадка.",
                "1. Place a drone with right-click (planes launch from a launcher rail).\n2. Right-click with an empty remote to link the nearest drone, or click a drone. Shift + wheel switches drones. The screen shows LINK OK.\n3. Right-click the remote for the drone list. Pick a drone: autopilot, manual start, home or landing."), null));
        all.add(new Block(4, "", null));

        all.add(new Block(0, t("УПРАВЛЕНИЕ", "CONTROLS"), null));
        all.add(new Block(1, t("Твои текущие клавиши (меняются в настройках)", "Your current keybinds (rebind in Controls)"), null));
        all.add(new Block(2, t(
                "W / S — вперёд / тормоз (акро), вперёд-назад (аркада), скорость (самолёт)\n"
                        + "A / D — рыскание / стрейф / поворот\n"
                        + "Пробел / Shift — вверх / вниз\n"
                        + "Мышь — крен и тангаж / обзор в режиме Alt\n"
                        + "Камера (1П / 3П): F5\n"
                        + "Колёсико мыши — зум (FPV) или отдаление (3П)\n"
                        + "Свободный обзор (подвес): " + k(Pilot.FREELOOK) + "\n"
                        + "Оптика (ПНВ / Тепловизор): " + k(Pilot.NVG) + "\n"
                        + "Режим Аркада / Акро: " + k(Pilot.MODE) + "\n"
                        + "Подрыв: " + k(Pilot.BOOM) + "   |   Выход: " + k(Pilot.EXIT) + " / ESC",
                "W / S — push / brake (acro), forward-back (arcade), speed (plane)\n"
                        + "A / D — yaw / strafe / turn\n"
                        + "Space / Shift — up / down\n"
                        + "Mouse — roll & pitch / gimbal look in Alt mode\n"
                        + "Camera (1P / 3P): F5\n"
                        + "Mouse wheel — optical zoom (FPV) or distance (3P)\n"
                        + "Free-look gimbal: " + k(Pilot.FREELOOK) + "\n"
                        + "Optics (NVG / Thermal): " + k(Pilot.NVG) + "\n"
                        + "Arcade / Acro mode: " + k(Pilot.MODE) + "\n"
                        + "Detonate: " + k(Pilot.BOOM) + "   |   Exit: " + k(Pilot.EXIT) + " / ESC"), null));
        all.add(new Block(4, "", null));
        all.add(new Block(5, t("РЕЖИМЫ ПОЛЁТА", "FLIGHT MODES"), null));
        all.add(new Block(2, t(
                "ARCADE — дрон сам держит высоту и выравнивается. Лучший выбор для новичка.",
                "ARCADE — the drone holds altitude and levels itself. Best for beginners."), null));
        all.add(new Block(2, t(
                "ACRO — ручной режим: крены, петли, резкие развороты. Дрон сам не выравнивается.",
                "ACRO — manual mode: rolls, loops, sharp turns. The drone does not level itself."), null));
        all.add(new Block(4, "", null));

        all.add(new Block(0, t("ЧУЙКА", "CHUIKA"), null));
        all.add(new Block(1, t("Детектор вражеских дронов", "Hostile drone detector"), null));
        all.add(new Block(3, "", new String[]{"chuika"}));
        all.add(new Block(2, t(
                "Носи в инвентаре: предупреждает звуком и сообщением, когда дрон в воздухе подлетает ближе 200 блоков. Правый клик запускает активный скан с типом, дистанцией и стороной света.",
                "Keep it in your inventory: warns with a chime when an airborne drone enters 200 blocks. Right-click lists drones in range and lets you watch a camera. TAB switches, Esc leaves."), null));
        all.add(new Block(4, "", null));

        all.add(new Block(0, t("РЭБ, РАДАР И СЕТЬ", "JAMMER, RADAR & NET"), null));
        all.add(new Block(1, t("Защита и обнаружение", "Detection and defence"), null));
        all.add(new Block(3, "", new String[]{"signal_jammer", "radar", "drone_net_roof"}));
        all.add(new Block(5, t("ГЛУШИЛКА СИГНАЛА", "SIGNAL JAMMER"), null));
        all.add(new Block(2, t(
                "Создаёт помехи дронам в радиусе 48 блоков: падает качество связи, появляются полосы шума на HUD и помехи в управлении.",
                "Jams drone signals within 48 blocks: degrades link bars, adds HUD static interference, and disrupts control."), null));
        all.add(new Block(5, t("РАДАР И СЕТЬ", "RADAR & NET"), null));
        all.add(new Block(2, t(
                "Радар сканирует небо в радиусе 256 блоков и включает сирену воздушной тревоги. Антидроновая сетка перехватывает аппараты, которые в неё влетают.",
                "The radar scans a 256-block radius and sounds the air-raid siren. The anti-drone net catches incoming drones on impact."), null));
        all.add(new Block(4, "", null));

        all.add(new Block(0, t("ПУСКОВАЯ И ШАХЕДЫ", "LAUNCHER & SHAHEDS"), null));
        all.add(new Block(1, t("Дальние ударные и разведывательные БПЛА", "Long-range strike and recon UAVs"), null));
        all.add(new Block(3, "", new String[]{"shahed_launcher", "shahed_136", "fpv_7"}));
        all.add(new Block(3, "", new String[]{"heavy_launcher", "tu_141", "palianytsia"}));
        all.add(new Block(3, "", new String[]{"geran_2", "lancet_1", "lancet_3"}));
        all.add(new Block(3, "", new String[]{"leleka_100", "uj_22", "ram_ii"}));
        all.add(new Block(2, t(
                "Тяжёлая пусковая нужна для TU-141, FP-5, Паляницы и Герани-5. Обычная рельса — для Шахедов и разведывательных крыльев. Старт: W в ручном режиме или кнопка «Пуск на метку» в планшете.",
                "Heavy launcher is for TU-141, FP-5, Palianytsia and Geran-5. Standard rail is for Shaheds and recon wings. Launch with W or via 'Launch to mark' on the tablet."), null));

        this.paginate(all);
    }

    private int height(Block b) {
        return switch (b.kind) {
            case 0 -> 14;
            case 1 -> this.font.split(Component.literal(b.text), TXT_W).size() * 9 + 6;
            case 2 -> this.lines(b.text).size() * 9 + 5;
            case 3 -> 58;
            case 5 -> 13;
            default -> 6;
        };
    }

    private List<FormattedCharSequence> lines(String s) {
        List<FormattedCharSequence> out = new ArrayList<>();
        for (String part : s.split("\n")) {
            out.addAll(this.font.split(Component.literal(part), TXT_W));
        }
        return out;
    }

    private void paginate(List<Block> all) {
        this.pages.clear();
        int avail = BODY_BOTTOM - BODY_TOP;
        List<Block> cur = new ArrayList<>();
        int used = 0;
        for (Block b : all) {
            if (b.kind == 0 && !cur.isEmpty()) {
                this.pages.add(cur);
                cur = new ArrayList<>();
                used = 0;
            }
            if (b.kind == 4 && cur.isEmpty()) continue;
            int h = this.height(b);
            if (used + h > avail && !cur.isEmpty()) {
                this.pages.add(cur);
                cur = new ArrayList<>();
                used = 0;
            }
            cur.add(b);
            used += h;
        }
        if (!cur.isEmpty()) this.pages.add(cur);
    }

    private void go(int p) {
        int np = Math.max(0, Math.min(this.pages.size() - 1, p));
        if (np != this.page) {
            this.prevPage = this.page;
            this.page = np;
            this.flipAt = System.currentTimeMillis();
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == 262 || key == 264 || key == 68 || key == 83 || key == 267) {
            this.go(this.page + 1);
            return true;
        }
        if (key == 263 || key == 265 || key == 65 || key == 87 || key == 266) {
            this.go(this.page - 1);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sideways, double delta) {
        this.go(this.page + (delta < 0 ? 1 : -1));
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        double lx = (mx - this.ox) / this.scale;
        double ly = (my - this.oy) / this.scale;
        int bx = PW + 6;
        if (lx >= bx && lx <= bx + SIDE) {
            if (ly >= 0 && ly < 34) { this.go(0); return true; }
            if (ly >= 40 && ly < 74) { this.go(this.page - 1); return true; }
            if (ly >= 80 && ly < 114) { this.go(this.page + 1); return true; }
            if (ly >= PH - 34 && ly <= PH) { this.onClose(); return true; }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private void sideButton(GuiGraphics g, int y, String top, String label, boolean active) {
        int x = PW + 6;
        int col = active ? 0xFFEAF4FF : 0xFF4A5A6C;
        g.fill(x, y, x + SIDE, y + 34, 0xB0101A26);
        g.renderOutline(x, y, SIDE, 34, active ? 0xFFBFD6EA : 0xFF33414F);
        if (top.isEmpty()) {
            g.drawCenteredString(this.font, label, x + SIDE / 2, y + 13, col);
        } else {
            g.drawCenteredString(this.font, top, x + SIDE / 2, y + 6, col);
            g.drawCenteredString(this.font, label, x + SIDE / 2, y + 21, col);
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        WHITE = Theme.tint(0xFFFFFFFF);
        BODY = Theme.tint(0xFFDDE7F0);
        GREY = Theme.tint(0xFF8FA5BA);
        BLUE = Theme.tint(0xFF58B8F0);
        LINE = Theme.tint(0xFF3C5470);
        renderTransparentBackground(g);
        this.scale = Math.max(0.5F, Math.min(1.8F, Math.min((this.height - 16.0F) / PH, (this.width - 16.0F) / TOTAL_W)));
        this.ox = (this.width - TOTAL_W * this.scale) / 2.0F;
        this.oy = (this.height - PH * this.scale) / 2.0F;
        g.pose().pushPose();
        g.pose().translate(this.ox, this.oy, 0.0F);
        g.pose().scale(this.scale, this.scale, 1.0F);

        // Tablet body: Detroit blue-grey gradient, thin light frame
        g.fillGradient(0, 0, PW, PH, 0xFF2B4560, 0xFF0F1A27);
        g.fillGradient(0, 0, PW, 70, 0x40AFD4F5, 0x00000000);
        g.renderOutline(0, 0, PW, PH, 0xFF9DB6CE);
        g.renderOutline(3, 3, PW - 6, PH - 6, 0x40FFFFFF);
        g.drawString(this.font, "AIRWAR", 14, 9, BLUE, false);
        String hdr = t("РУКОВОДСТВО", "MANUAL");
        g.drawString(this.font, hdr, PW - 14 - this.font.width(hdr), 9, GREY, false);
        g.fill(14, 20, PW - 14, 21, LINE);

        // Slide-in page transition
        float anim = Math.min(1.0F, (System.currentTimeMillis() - this.flipAt) / 180.0F);
        float dir = this.page >= this.prevPage ? 1.0F : -1.0F;
        float off = (1.0F - anim) * 14.0F * dir;
        g.pose().pushPose();
        g.pose().translate(off, 0.0F, 0.0F);
        if (!this.pages.isEmpty()) {
            int y = BODY_TOP + 4;
            for (Block b : this.pages.get(this.page)) {
                y = this.drawBlock(g, b, y);
            }
        }
        g.pose().popPose();

        g.fill(14, PH - 20, PW - 14, PH - 19, LINE);
        String pn = t("СТРАНИЦА ", "PAGE ") + (this.page + 1) + " / " + this.pages.size();
        g.drawString(this.font, pn, 14, PH - 14, GREY, false);

        this.sideButton(g, 0, "^", t("ОБЛОЖКА", "COVER"), this.page > 0);
        this.sideButton(g, 40, "<", t("НАЗАД", "BACK"), this.page > 0);
        this.sideButton(g, 80, "v", t("ДАЛЕЕ", "NEXT"), this.page < this.pages.size() - 1);
        this.sideButton(g, PH - 34, "", t("ВЫЙТИ", "EXIT"), true);
        g.pose().popPose();
    }

    private int drawBlock(GuiGraphics g, Block b, int y) {
        int x = 14;
        switch (b.kind) {
            case 0 -> {
                g.pose().pushPose();
                g.pose().translate(x, y, 0.0F);
                g.pose().scale(1.30F, 1.30F, 1.0F);
                g.drawString(this.font, b.text, 0, 0, WHITE, false);
                g.pose().popPose();
            }
            case 1 -> {
                int yy = y;
                for (FormattedCharSequence l : this.font.split(Component.literal(b.text), TXT_W)) {
                    g.drawString(this.font, l, x, yy, GREY, false);
                    yy += 9;
                }
                g.fill(x, yy + 1, x + 60, yy + 2, WHITE);
            }
            case 2 -> {
                int yy = y;
                for (FormattedCharSequence l : this.lines(b.text)) {
                    g.drawString(this.font, l, x, yy, BODY, false);
                    yy += 9;
                }
            }
            case 3 -> {
                int w = TXT_W;
                g.fill(x, y, x + w, y + 54, 0xA0070D14);
                g.renderOutline(x, y, w, 54, LINE);
                List<ItemStack> st = new ArrayList<>();
                for (String id : b.items) {
                    Item it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(AirWar.ID, id));
                    if (it != null && it != Items.AIR) st.add(new ItemStack(it));
                }
                int n = st.size();
                int cell = 44;
                int sx = x + (w - n * cell) / 2;
                for (int i = 0; i < n; i++) {
                    g.pose().pushPose();
                    g.pose().translate(sx + i * cell + 2, y + 3, 0.0F);
                    g.pose().scale(2.6F, 2.6F, 1.0F);
                    g.renderItem(st.get(i), 0, 0);
                    g.pose().popPose();
                }
            }
            case 5 -> g.drawString(this.font, b.text, x, y + 2, BLUE, false);
            default -> {}
        }
        return y + this.height(b);
    }

    /** The screen dims the world itself; vanilla's blur would be painted over the panel. */
    @Override
    public void renderBackground(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float partial) {}
}
