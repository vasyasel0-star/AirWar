/*
 * Decompiled with CFR 0.152.
 */
package com.rbxlu.airsystem.content.drone;

public enum DroneState {
    IDLE,
    LAUNCH,
    CRUISE,
    ORBIT,
    DIVE,
    FALLING,
    DESTROYED,
    RTB,
    LANDING,
    LANDED;


    public boolean isAirborne() {
        return this == LAUNCH || this == CRUISE || this == ORBIT || this == DIVE || this == FALLING || this == RTB || this == LANDING;
    }

    public boolean isControllable() {
        return this == LAUNCH || this == CRUISE || this == ORBIT || this == DIVE || this == RTB || this == LANDING;
    }

    public boolean isRecovering() {
        return this == RTB || this == LANDING;
    }

    public boolean isFinished() {
        return this == DESTROYED || this == LANDED;
    }

    public static DroneState byOrdinal(int n) {
        DroneState[] droneStateArray = DroneState.values();
        if (n < 0 || n >= droneStateArray.length) {
            return IDLE;
        }
        return droneStateArray[n];
    }
}

