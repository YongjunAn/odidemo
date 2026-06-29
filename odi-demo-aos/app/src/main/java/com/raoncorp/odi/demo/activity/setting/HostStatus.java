package com.raoncorp.odi.demo.activity.setting;

public enum HostStatus {
    DEV(0),
    STAGE(1),
    CUSTOM(2);

    final int value;
    HostStatus(int value){
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static HostStatus fromValue(int value) {
        for (HostStatus hostStatus : values()) {
            if (hostStatus.getValue() == value) {
                return hostStatus;
            }
        }
        return STAGE;
    }
}
