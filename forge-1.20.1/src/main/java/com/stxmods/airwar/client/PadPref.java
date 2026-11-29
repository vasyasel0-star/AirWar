/*
 * AirWar
 * Copyright (C) 2026 stx-mods
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
/*
 * Decompiled with CFR 0.152.
 */
package com.stxmods.airwar.client;

import com.stxmods.airwar.client.PadAxis;
import com.stxmods.airwar.client.PadButton;
import com.stxmods.airwar.client.Theme;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

public final class PadPref {
    private static final Properties PROPS = new Properties();
    private static boolean loaded;
    private final String key;
    private final Object def;
    private final int min;
    private final int max;
    private final int kind;
    private final Class<? extends Enum> et;
    public static final PadPref ROLL;
    public static final PadPref PITCH;
    public static final PadPref YAW;
    public static final PadPref THROTTLE;
    public static final PadPref FORWARD;
    public static final PadPref BRAKE;
    public static final PadPref SENS;
    public static final PadPref DEADZONE;
    public static final PadPref CURVE;
    public static final PadPref INVERT;
    public static final PadPref LAYOUT;
    public static final PadPref HUE;

    private static File file() {
        return new File("config", "airwar-pad.properties");
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        try (FileInputStream fileInputStream = new FileInputStream(PadPref.file());){
            PROPS.load(fileInputStream);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static synchronized void flush() {
        try {
            File file = PadPref.file();
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }
            try (FileOutputStream fileOutputStream = new FileOutputStream(file);){
                PROPS.store(fileOutputStream, "AirWar gamepad and UI settings");
            }
        }
        catch (Throwable throwable) {
            System.err.println("[AirWar] cannot save pad settings: " + String.valueOf(throwable));
        }
    }

    private PadPref(String string, Object object, int n, int n2, int n3, Class<? extends Enum> clazz) {
        this.key = string;
        this.def = object;
        this.min = n;
        this.max = n2;
        this.kind = n3;
        this.et = clazz;
    }

    private static PadPref num(String string, int n, int n2, int n3) {
        return new PadPref(string, n, n2, n3, 0, null);
    }

    private static PadPref axis(String string, PadAxis padAxis) {
        return new PadPref(string, (Object)padAxis, 0, 0, 2, PadAxis.class);
    }

    private static PadPref btn(String string, PadButton padButton) {
        return new PadPref(string, (Object)padButton, 0, 0, 2, PadButton.class);
    }

    public int min() {
        return this.min;
    }

    public int max() {
        return this.max;
    }

    public Object get() {
        PadPref.load();
        String string = PROPS.getProperty(this.key);
        if (string == null) {
            return this.def;
        }
        try {
            switch (this.kind) {
                case 0: {
                    return Math.max(this.min, Math.min(this.max, Integer.parseInt(string.trim())));
                }
                case 1: {
                    return Boolean.parseBoolean(string.trim());
                }
            }
            return Enum.valueOf(this.et, string.trim());
        }
        catch (Throwable throwable) {
            return this.def;
        }
    }

    public int intValue() {
        return (Integer)this.get();
    }

    public boolean bool() {
        return (Boolean)this.get();
    }

    public void set(Object object) {
        PadPref.load();
        if (this.kind == 0 && object instanceof Number) {
            object = Math.max(this.min, Math.min(this.max, ((Number)object).intValue()));
        }
        PROPS.setProperty(this.key, object instanceof Enum ? ((Enum)object).name() : String.valueOf(object));
        if (this == HUE) {
            Theme.invalidate();
        }
    }

    public void save() {
        PadPref.flush();
    }

    public static double sens() {
        return (double)SENS.intValue() / 100.0;
    }

    public static double deadzone() {
        return (double)DEADZONE.intValue() / 100.0;
    }

    public static double curve() {
        return (double)CURVE.intValue() / 100.0;
    }

    public static boolean invert() {
        return INVERT.bool();
    }

    public static int layout() {
        return LAYOUT.intValue();
    }

    public static PadAxis roll() {
        return (PadAxis)((Object)ROLL.get());
    }

    public static PadAxis pitch() {
        return (PadAxis)((Object)PITCH.get());
    }

    public static PadAxis yaw() {
        return (PadAxis)((Object)YAW.get());
    }

    public static PadAxis throttle() {
        return (PadAxis)((Object)THROTTLE.get());
    }

    public static PadButton forward() {
        return (PadButton)((Object)FORWARD.get());
    }

    public static PadButton brake() {
        return (PadButton)((Object)BRAKE.get());
    }

    static {
        ROLL = PadPref.axis("padBindRoll", PadAxis.RIGHT_STICK_X);
        PITCH = PadPref.axis("padBindPitch", PadAxis.RIGHT_STICK_Y);
        YAW = PadPref.axis("padBindYaw", PadAxis.LEFT_STICK_X);
        THROTTLE = PadPref.axis("padBindThrottle", PadAxis.LEFT_STICK_Y);
        FORWARD = PadPref.btn("padBindForward", PadButton.RT);
        BRAKE = PadPref.btn("padBindBrake", PadButton.LT);
        SENS = PadPref.num("padSensitivity", 60, 10, 200);
        DEADZONE = PadPref.num("padDeadzone", 10, 0, 40);
        CURVE = PadPref.num("padCurve", 40, 0, 100);
        INVERT = new PadPref("padInvertPitch", Boolean.FALSE, 0, 0, 1, null);
        LAYOUT = PadPref.num("padLayout", 0, 0, 3);
        HUE = PadPref.num("uiHue", 215, 0, 420);
    }
}

