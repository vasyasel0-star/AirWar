/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.stxmods.airwar.client;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import com.rbxlu.airsystem.util.AirSystemConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/** Simple generic editor for AirWar's Forge configs (Forge 1.20.1 has no built-in config screen). */
public final class ForgeConfigScreen extends Screen {
    private static final int PER_PAGE = 7;

    private static final class Entry {
        final ForgeConfigSpec.ConfigValue<Object> value;
        final List<String> path;
        final ForgeConfigSpec.ValueSpec spec;
        Entry(ForgeConfigSpec.ConfigValue<Object> value, List<String> path, ForgeConfigSpec.ValueSpec spec) {
            this.value = value; this.path = path; this.spec = spec;
        }
        String name() { return String.join(".", path); }
        String key() { return "airwar.configuration." + path.get(path.size() - 1); }
        /** Human readable name in the current language, falls back to the raw path. */
        String label() { return I18n.exists(key()) ? I18n.get(key()) : name(); }
        /** Tooltip in the current language, falls back to the English comment, then to the raw path. */
        String tip() {
            if (I18n.exists(key() + ".tooltip")) {
                return I18n.get(key() + ".tooltip");
            }
            return spec != null && spec.getComment() != null ? spec.getComment() : name();
        }
    }

    private final Screen parent;
    private final List<Entry> client = new ArrayList<>();
    private final List<Entry> common = new ArrayList<>();
    private boolean showClient = true;
    private int page;

    public ForgeConfigScreen(Screen parent) {
        super(Component.translatable("airwar.hub.main"));
        this.parent = parent;
        collect(AirSystemClientConfig.SPEC, AirSystemClientConfig.SPEC.getValues(), new ArrayList<>(), client);
        collect(AirSystemConfig.SPEC, AirSystemConfig.SPEC.getValues(), new ArrayList<>(), common);
    }

    @SuppressWarnings("unchecked")
    private static void collect(ForgeConfigSpec spec, UnmodifiableConfig cfg, List<String> prefix, List<Entry> out) {
        for (UnmodifiableConfig.Entry e : cfg.entrySet()) {
            List<String> p = new ArrayList<>(prefix);
            p.add(e.getKey());
            Object v = e.getValue();
            if (v instanceof UnmodifiableConfig sub) {
                collect(spec, sub, p, out);
            } else if (v instanceof ForgeConfigSpec.ConfigValue<?> cv) {
                Object vs = spec.getSpec().get(p);
                out.add(new Entry((ForgeConfigSpec.ConfigValue<Object>) cv, p, vs instanceof ForgeConfigSpec.ValueSpec s ? s : null));
            }
        }
    }

    private List<Entry> current() { return showClient ? client : common; }

    private int pages() { return Math.max(1, (current().size() + PER_PAGE - 1) / PER_PAGE); }

    @Override
    protected void init() {
        this.clearWidgets();
        int cx = this.width / 2;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal((showClient ? "> " : "") + I18n.get("airwar.configuration.section.airwar.client.toml")), b -> { showClient = true; page = 0; init(); })
                .bounds(cx - 155, 8, 150, 20).build());
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal((!showClient ? "> " : "") + I18n.get("airwar.configuration.section.airwar.common.toml")), b -> { showClient = false; page = 0; init(); })
                .bounds(cx + 5, 8, 150, 20).build());
        List<Entry> list = current();
        int from = page * PER_PAGE;
        int y = 40;
        for (int i = from; i < Math.min(list.size(), from + PER_PAGE); i++) {
            addRow(list.get(i), cx, y);
            y += 24;
        }
        int by = this.height - 28;
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal("<"), b -> { if (page > 0) { page--; init(); } }).bounds(cx - 155, by, 40, 20).build());
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(">"), b -> { if (page < pages() - 1) { page++; init(); } }).bounds(cx - 110, by, 40, 20).build());
        this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.translatable("airwar.hub.done"), b -> this.onClose()).bounds(cx - 50, by, 205, 20).build());
    }

    private void save(Entry e, Object val) {
        try {
            if (e.spec != null && !e.spec.test(val)) {
                return;
            }
            e.value.set(val);
            e.value.save();
        } catch (Throwable t) {
            System.err.println("[AirWar] config save failed: " + t);
        }
    }

    private void addRow(Entry e, int cx, int y) {
        Object cur;
        try {
            cur = e.value.get();
        } catch (Throwable t) {
            return;
        }
        String tip = e.tip();
        int wx = cx + 45;
        int ww = 110;
        if (cur instanceof Boolean b0) {
            final boolean[] state = {b0};
            Button real = com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(I18n.get(b0 ? "airwar.configuration.on" : "airwar.configuration.off")), b -> {
                state[0] = !state[0];
                b.setMessage(Component.literal(I18n.get(state[0] ? "airwar.configuration.on" : "airwar.configuration.off")));
                save(e, state[0]);
            }).bounds(wx, y, ww, 20).tooltip(Tooltip.create(Component.literal(tip))).build();
            this.addRenderableWidget(real);
        } else if (cur instanceof Enum<?> en) {
            Object[] consts = en.getDeclaringClass().getEnumConstants();
            final int[] idx = {en.ordinal()};
            this.addRenderableWidget(com.stxmods.airwar.client.ui.FlatButton.flat(Component.literal(en.name()), b -> {
                idx[0] = (idx[0] + 1) % consts.length;
                b.setMessage(Component.literal(((Enum<?>) consts[idx[0]]).name()));
                save(e, consts[idx[0]]);
            }).bounds(wx, y, ww, 20).tooltip(Tooltip.create(Component.literal(tip))).build());
        } else {
            EditBox box = new EditBox(this.font, wx, y, ww, 20, Component.literal(e.label()));
            box.setMaxLength(256);
            box.setValue(String.valueOf(cur));
            box.setTooltip(Tooltip.create(Component.literal(tip)));
            final Class<?> type = cur.getClass();
            box.setResponder(s -> {
                Object parsed = parse(type, s);
                if (parsed == null || (e.spec != null && !e.spec.test(parsed))) {
                    box.setTextColor(0xFF5555);
                } else {
                    box.setTextColor(0xE0E0E0);
                    save(e, parsed);
                }
            });
            this.addRenderableWidget(box);
        }
    }

    private static Object parse(Class<?> type, String s) {
        try {
            s = s.trim();
            if (type == Integer.class) return Integer.parseInt(s);
            if (type == Long.class) return Long.parseLong(s);
            if (type == Double.class) return Double.parseDouble(s.replace(',', '.'));
            if (type == Float.class) return Float.parseFloat(s.replace(',', '.'));
            if (type == String.class) return s;
        } catch (NumberFormatException ex) {
            return null;
        }
        return null;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        this.renderBackground(g);
        List<Entry> list = current();
        int cx = this.width / 2;
        int y = 40;
        for (int i = page * PER_PAGE; i < Math.min(list.size(), page * PER_PAGE + PER_PAGE); i++) {
            String n = list.get(i).label();
            if (this.font.width(n) > 198) {
                n = this.font.plainSubstrByWidth(n, 188) + "..";
            }
            g.drawString(this.font, n, cx - 155, y + 6, 0xFFFFFF);
            y += 24;
        }
        g.drawCenteredString(this.font, (page + 1) + "/" + pages(), cx, this.height - 44, 0xAAAAAA);
        super.render(g, mx, my, pt);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
