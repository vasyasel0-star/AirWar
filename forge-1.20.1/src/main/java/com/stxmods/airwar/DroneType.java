package com.stxmods.airwar;

/** All drones. Speeds are in blocks (metres) per second. */
public enum DroneType {
    // quads: id, thrust/weight, level speed, warhead power, engine
    FPV_SCOUT("fpv_scout", 5.0f, 20f, 0f, Engine.FPV),
    FPV_7("fpv_7", 3.6f, 27f, 3f, Engine.FPV),
    FPV_10("fpv_10", 2.8f, 24f, 4f, Engine.FPV),
    QUEEN_HORNET("queen_hornet", 2.8f, 22f, 3f, Engine.FPV),
    STRIZH("strizh", 3.2f, 42f, 3.5f, Engine.FPV),
    VAMPIRE("vampire", 2.0f, 13f, 5f, Engine.FPV),
    BABA_YAGA("baba_yaga", 1.9f, 14f, 6f, Engine.FPV),
    CARGO("cargo_drone", 1.8f, 12f, 0f, Engine.FPV),

    // planes: id, mesh, scale, min speed, max speed, turn deg/s, warhead, engine
    SHAHED_101("shahed_101", "shahed_107", 1f, 13, 25, 50, 4f, Engine.PISTON),
    SHAHED_107("shahed_107", 12, 24, 48, 4.5f, Engine.PISTON),
    SHAHED_131("shahed_131", "shahed_136", .75f, 14, 28, 45, 5f, Engine.PISTON),
    SHAHED_136("shahed_136", 16, 30, 40, 7f, Engine.PISTON),
    SHAHED_238("shahed_238", 32, 62, 35, 7f, Engine.JET),
    GERAN_3("geran_3", 34, 65, 35, 7f, Engine.JET),
    GERAN_5("geran_5", "geran_5", 2.3158f, 29, 55, 32, 8f, Engine.JET),
    GERBERA("gerbera", 14, 26, 50, 2f, Engine.PISTON),
    GARPIYA_A1("garpiya_a1", 16, 30, 42, 6f, Engine.PISTON),
    PALIANYTSIA("palianytsia", "palianytsia", 2f, 32, 62, 40, 5f, Engine.JET),
    MOLNIYA("molniya", 16, 30, 60, 3.5f, Engine.FPV),
    KUB_BLA("kub_bla", 16, 31, 60, 3.5f, Engine.FPV),
    LIUTYI("liutyi", 17, 32, 40, 7f, Engine.PISTON),
    BOBER("bober", "bober", .75f, 16, 31, 40, 6f, Engine.PISTON),
    FP_5("fp_5", 34, 65, 25, 10f, Engine.JET),
    TB_01("tb_01", 17, 32, 35, 6f, Engine.PISTON),
    FURIA("furia", 12, 24, 60, 0f, Engine.PISTON),
    ELERON_3("eleron_3", 12, 22, 60, 0f, Engine.PISTON),
    GRANAT_4("granat_4", 13, 25, 55, 0f, Engine.PISTON),
    ORLAN_10("orlan_10", 12, 24, 50, 0f, Engine.PISTON),
    ORLAN_30("orlan_30", "orlan_30", 1.2f, 14, 26, 45, 0f, Engine.PISTON),
    ZALA_421_08("zala_421_08", 11, 21, 65, 0f, Engine.PISTON),
    ZALA_421_16E("zala_421_16e", 12, 24, 60, 0f, Engine.PISTON),
    SUPERCAM_S350("supercam_s350", 12, 24, 50, 0f, Engine.PISTON),
    SHARK("shark", 14, 26, 45, 0f, Engine.PISTON),
    BAYRAKTAR_TB2("bayraktar_tb2", 16, 30, 30, 6f, Engine.PISTON),
    ORION("orion", 15, 29, 28, 6f, Engine.PISTON),
    SHAHED_129("shahed_129", 15, 29, 28, 6f, Engine.PISTON),
    S_70("s_70", 35, 68, 35, 8f, Engine.JET),
    TU_141("tu_141", 34, 65, 25, 0f, Engine.JET),
    // new ones go at the end: the order of this list is used by byIndex
    GERAN_2("geran_2", 16, 30, 40, 7f, Engine.PISTON),
    LANCET_1("lancet_1", 14, 28, 55, 3f, Engine.FPV),
    LANCET_3("lancet_3", 15, 30, 52, 4.5f, Engine.FPV),
    LELEKA_100("leleka_100", 11, 21, 60, 0f, Engine.FPV),
    UJ_22("uj_22", 15, 29, 40, 5f, Engine.PISTON),
    RAM_II("ram_ii", 15, 30, 55, 3.5f, Engine.FPV);

    public enum Engine { FPV, PISTON, JET }

    public final String id, mesh;
    public final float scale, thrust, minSpeed, maxSpeed, turnRate, warhead;
    public final Engine engine;
    public final boolean quad;

    DroneType(String id, float thrust, float speed, float warhead, Engine engine) {
        this.id = id; this.mesh = id; this.scale = 1f; this.quad = true; this.thrust = thrust;
        this.minSpeed = 0; this.maxSpeed = speed; this.turnRate = 0; this.warhead = warhead; this.engine = engine;
    }

    DroneType(String id, float min, float max, float turn, float warhead, Engine engine) {
        this(id, id, 1f, min, max, turn, warhead, engine);
    }

    DroneType(String id, String mesh, float scale, float min, float max, float turn, float warhead, Engine engine) {
        this.id = id; this.mesh = mesh; this.scale = scale; this.quad = false; this.thrust = 0;
        this.minSpeed = min; this.maxSpeed = max; this.turnRate = turn; this.warhead = warhead; this.engine = engine;
    }

    public enum Landing { VERTICAL, RUNWAY, PARACHUTE, NONE }

    /** Carries something it can release, and comes back. */
    public boolean dropper() {
        return this == VAMPIRE || this == BABA_YAGA || this == CARGO || this == S_70 || this == ORION
                || this == LIUTYI || this == BAYRAKTAR_TB2;
    }
    /** Carries items put in by the player instead of bombs. */
    public boolean cargo() { return this == CARGO; }
    public boolean shooter() { return this == QUEEN_HORNET; }
    /** Flies into the target. */
    public boolean oneWay() { return warhead > 0 && !dropper() && !shooter(); }
    /** Takes off and lands on its own wheels. */
    public boolean wheeled() {
        return this == BAYRAKTAR_TB2 || this == BOBER || this == LIUTYI || this == ORION || this == S_70
                || this == SHAHED_129 || this == TB_01 || this == UJ_22;
    }
    /** Starts from a launcher only. */
    public boolean needsRail() { return !quad && !wheeled(); }
    public Landing landing() {
        if (oneWay()) return Landing.NONE;
        if (quad) return Landing.VERTICAL;
        return wheeled() ? Landing.RUNWAY : Landing.PARACHUTE;
    }
    public int maxAmmo() {
        return switch (this) {
            case VAMPIRE, CARGO, ORION -> 4;
            case BAYRAKTAR_TB2 -> 6;
            case BABA_YAGA -> 6;
            case S_70 -> 8;
            case LIUTYI -> 6;
            case QUEEN_HORNET -> 300;
            default -> 0;
        };
    }
    /** Explosion power of one dropped bomb. */
    public float bomb() {
        return switch (this) {
            case VAMPIRE -> 2.5f;
            case BABA_YAGA -> 3.5f;
            case S_70 -> 8f;
            default -> 7f;
        };
    }

    /** Top speed of the real aircraft in km/h (rounded, partly estimates); shown on the screen only. */
    public float realSpeed() { return data()[0]; }
    /** Real speed in the attack dive where it is far above level flight, else 0; screen only. */
    public float diveSpeed() {
        return switch (this) {
            case LANCET_1, LANCET_3 -> 300f;
            case RAM_II -> 150f;
            default -> 0f;
        };
    }
    /** Box that bullets hit: width, height and how far its floor is above the drone's position. */
    public float hitWidth() { return data()[1]; }
    public float hitHeight() { return data()[2]; }
    public float hitOffset() { return data()[3]; }

    private float[] data;
    private float[] data() {
        if (data == null) data = switch (id) {
            case "fpv_scout" -> new float[]{140, 0.80f, 0.50f, 0.00f};
            case "fpv_7" -> new float[]{150, 1.20f, 0.80f, 0.00f};
            case "fpv_10" -> new float[]{130, 1.20f, 0.90f, 0.00f};
            case "queen_hornet" -> new float[]{160, 1.60f, 0.90f, 0.00f};
            case "strizh" -> new float[]{300, 1.00f, 0.80f, 0.00f};
            case "vampire" -> new float[]{80, 1.40f, 0.80f, 0.00f};
            case "baba_yaga" -> new float[]{80, 2.80f, 1.30f, 0.00f};
            case "cargo_drone" -> new float[]{70, 1.70f, 1.10f, 0.00f};
            case "shahed_101" -> new float[]{150, 1.40f, 0.60f, -0.17f};
            case "shahed_107" -> new float[]{150, 1.40f, 0.60f, -0.17f};
            case "shahed_131" -> new float[]{185, 1.96f, 0.60f, -0.01f};
            case "shahed_136" -> new float[]{185, 2.61f, 0.69f, 0.00f};
            case "shahed_238" -> new float[]{600, 2.19f, 0.60f, -0.18f};
            case "geran_3" -> new float[]{370, 2.23f, 0.60f, -0.18f};
            case "geran_5" -> new float[]{600, 3.85f, 1.04f, -0.40f};
            case "gerbera" -> new float[]{160, 2.24f, 0.68f, 0.00f};
            case "garpiya_a1" -> new float[]{180, 1.97f, 0.60f, 0.08f};
            case "palianytsia" -> new float[]{900, 3.28f, 1.49f, -0.22f};
            case "molniya" -> new float[]{120, 1.49f, 0.60f, -0.06f};
            case "kub_bla" -> new float[]{130, 1.20f, 0.60f, -0.17f};
            case "liutyi" -> new float[]{200, 5.00f, 1.93f, 0.00f};
            case "bober" -> new float[]{200, 1.90f, 1.24f, 0.03f};
            case "fp_5" -> new float[]{950, 5.00f, 1.67f, -0.19f};
            case "tb_01" -> new float[]{150, 2.80f, 1.14f, 0.00f};
            case "furia" -> new float[]{130, 2.34f, 0.70f, 0.26f};
            case "eleron_3" -> new float[]{130, 1.54f, 0.60f, -0.19f};
            case "granat_4" -> new float[]{145, 2.36f, 0.60f, -0.11f};
            case "orlan_10" -> new float[]{150, 2.10f, 0.60f, -0.05f};
            case "orlan_30" -> new float[]{170, 2.52f, 0.70f, -0.08f};
            case "zala_421_08" -> new float[]{130, 1.20f, 0.60f, -0.23f};
            case "zala_421_16e" -> new float[]{110, 1.96f, 0.60f, -0.13f};
            case "supercam_s350" -> new float[]{120, 1.75f, 0.60f, -0.21f};
            case "shark" -> new float[]{150, 1.79f, 0.60f, -0.09f};
            case "bayraktar_tb2" -> new float[]{220, 5.00f, 2.13f, 0.00f};
            case "orion" -> new float[]{200, 4.77f, 1.22f, -0.06f};
            case "shahed_129" -> new float[]{175, 5.00f, 1.81f, 0.01f};
            case "s_70" -> new float[]{1000, 5.00f, 1.51f, 0.00f};
            case "tu_141" -> new float[]{1100, 5.00f, 1.38f, 0.06f};
            case "geran_2" -> new float[]{185, 2.90f, 0.69f, 0.00f};
            case "lancet_1" -> new float[]{110, 1.20f, 0.60f, 0.00f};
            case "lancet_3" -> new float[]{110, 1.20f, 0.72f, 0.00f};
            case "leleka_100" -> new float[]{120, 3.20f, 0.83f, 0.00f};
            case "uj_22" -> new float[]{160, 4.40f, 1.22f, 0.00f};
            case "ram_ii" -> new float[]{70, 2.20f, 0.69f, 0.00f};
            default -> new float[]{maxSpeed * 3.6f, 1.2f, 0.7f, 0f};
        };
        return data;
    }

    /** Touching something slower than this (25 km/h), in m/s, does not set a drone off. */
    public static final double CRASH_SPEED = 25 / 3.6;

    /** Speed above which touching the ground is a crash. A wheeled plane can still land at landing speed. */
    public double groundLimit() { return wheeled() ? minSpeed * 1.4 : CRASH_SPEED; }

    public static DroneType byIndex(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
