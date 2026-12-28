package com.stxmods.airwar;

/** All drones. Speeds are in blocks (metres) per second. */
public enum DroneType {
    // quads: id, mesh, scale, thrust/weight, warhead power, engine
    FPV_SCOUT("fpv_scout", 5.0f, 0f, Engine.FPV),
    FPV_7("fpv_7", 3.6f, 3f, Engine.FPV),
    FPV_10("fpv_10", 2.8f, 4f, Engine.FPV),
    QUEEN_HORNET("queen_hornet", 2.8f, 3f, Engine.FPV),
    STRIZH("strizh", 3.2f, 3.5f, Engine.FPV),
    VAMPIRE("vampire", 2.0f, 5f, Engine.FPV),

    // planes: id, mesh, scale, min speed, max speed, turn deg/s, warhead, engine
    SHAHED_101("shahed_101", "shahed_107", 1f, 14, 30, 50, 4f, Engine.PISTON),
    SHAHED_107("shahed_107", 14, 32, 48, 4.5f, Engine.PISTON),
    SHAHED_131("shahed_131", "shahed_136", .75f, 15, 32, 45, 5f, Engine.PISTON),
    SHAHED_136("shahed_136", 15, 32, 40, 7f, Engine.PISTON),
    SHAHED_238("shahed_238", 24, 55, 35, 7f, Engine.JET),
    GERAN_3("geran_3", 24, 55, 35, 7f, Engine.JET),
    GERAN_5("geran_5", "geran_5", 2.3158f, 24, 55, 32, 8f, Engine.JET),
    GERBERA("gerbera", 13, 30, 50, 2f, Engine.PISTON),
    GARPIYA_A1("garpiya_a1", 15, 32, 42, 6f, Engine.PISTON),
    PALIANYTSIA("palianytsia", 24, 55, 40, 5f, Engine.JET),
    MOLNIYA("molniya", 13, 34, 60, 3.5f, Engine.FPV),
    KUB_BLA("kub_bla", 14, 32, 60, 3.5f, Engine.FPV),
    LIUTYI("liutyi", 15, 34, 40, 7f, Engine.PISTON),
    BOBER("bober", "bober", .75f, 15, 34, 40, 6f, Engine.PISTON),
    FP_5("fp_5", 25, 55, 25, 10f, Engine.JET),
    TB_01("tb_01", 16, 34, 35, 6f, Engine.PISTON),
    FURIA("furia", 11, 28, 60, 0f, Engine.PISTON),
    ELERON_3("eleron_3", 10, 26, 60, 0f, Engine.PISTON),
    GRANAT_4("granat_4", 11, 28, 55, 0f, Engine.PISTON),
    ORLAN_10("orlan_10", 12, 30, 50, 0f, Engine.PISTON),
    ORLAN_30("orlan_30", "orlan_30", 1.2f, 12, 30, 45, 0f, Engine.PISTON),
    ZALA_421_08("zala_421_08", 10, 26, 65, 0f, Engine.PISTON),
    ZALA_421_16E("zala_421_16e", 11, 28, 60, 0f, Engine.PISTON),
    SUPERCAM_S350("supercam_s350", 12, 30, 50, 0f, Engine.PISTON),
    SHARK("shark", 13, 32, 45, 0f, Engine.PISTON),
    BAYRAKTAR_TB2("bayraktar_tb2", 16, 34, 30, 6f, Engine.PISTON),
    ORION("orion", 16, 34, 28, 6f, Engine.PISTON),
    SHAHED_129("shahed_129", 16, 34, 28, 6f, Engine.PISTON),
    S_70("s_70", 28, 60, 35, 8f, Engine.JET),
    TU_141("tu_141", 30, 60, 25, 0f, Engine.JET);

    public enum Engine { FPV, PISTON, JET }

    public final String id, mesh;
    public final float scale, thrust, minSpeed, maxSpeed, turnRate, warhead;
    public final Engine engine;
    public final boolean quad;

    DroneType(String id, float thrust, float warhead, Engine engine) {
        this.id = id; this.mesh = id; this.scale = 1f; this.quad = true; this.thrust = thrust;
        this.minSpeed = 0; this.maxSpeed = 0; this.turnRate = 0; this.warhead = warhead; this.engine = engine;
    }

    DroneType(String id, float min, float max, float turn, float warhead, Engine engine) {
        this(id, id, 1f, min, max, turn, warhead, engine);
    }

    DroneType(String id, String mesh, float scale, float min, float max, float turn, float warhead, Engine engine) {
        this.id = id; this.mesh = mesh; this.scale = scale; this.quad = false; this.thrust = 0;
        this.minSpeed = min; this.maxSpeed = max; this.turnRate = turn; this.warhead = warhead; this.engine = engine;
    }

    /** Drops grenades and comes back. */
    public boolean dropper() { return this == FPV_SCOUT || this == VAMPIRE; }
    public boolean shooter() { return this == QUEEN_HORNET; }
    /** Flies into the target. */
    public boolean oneWay() { return warhead > 0 && !dropper() && !shooter(); }
    public int maxAmmo() { return dropper() ? 4 : shooter() ? 60 : 0; }

    public static DroneType byIndex(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
