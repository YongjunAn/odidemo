package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.request.ProposeDidResponseRequest;

public class ProposeDidResponseRes {
    // case plain mode
    @SerializedName("status")
    private String status;

    @SerializedName("txId")
    private String txId;

    @SerializedName("data")
    private ProposeDidResponseRequest data;

    // case encrypt mode
    @SerializedName("dhId")
    private String dhId;

    @SerializedName("ciphertext")
    private String ciphertext;

    public ProposeDidResponseRes(String status, String txId, ProposeDidResponseRequest data, String dhId, String ciphertext) {
        this.status = status;
        this.txId = txId;
        this.data = data;
        this.dhId = dhId;
        this.ciphertext = ciphertext;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTxId() {
        return txId;
    }

    public void setTxId(String txId) {
        this.txId = txId;
    }

    public ProposeDidResponseRequest getData() {
        return data;
    }

    public void setData(ProposeDidResponseRequest data) {
        this.data = data;
    }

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