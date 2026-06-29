package com.raoncorp.odi.demo.enums;

public enum MessageMode {
    PLAIN("plain"),
    SIGNED("signed"),
    ENCRYPTED("encrypted"),
    SIGNEDENCRYPTED("signed+encrypted");

    private final String msg;

    MessageMode(String msg) {
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }
}