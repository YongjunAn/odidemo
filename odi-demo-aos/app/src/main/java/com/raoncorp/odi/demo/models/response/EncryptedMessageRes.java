package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;

public class EncryptedMessageRes {
    @SerializedName("dhId")
    private String dhId;

    @SerializedName("ciphertext")
    private String ciphertext;

    public String getDhId() {
        return dhId;
    }

    public void setDhId(String dhId) {
        this.dhId = dhId;
    }

    public String getCiphertext() {
        return ciphertext;
    }

    public void setCiphertext(String ciphertext) {
        this.ciphertext = ciphertext;
    }
}