package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.response.ProposeDhEciesResponse;

public class ProposeDhRes {
    @SerializedName("status")
    private String status;
    @SerializedName("txId")
    private String txId;
    @SerializedName("data")
    private ProposeDhEciesResponse data;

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

    public ProposeDhEciesResponse getData() {
        return data;
    }

    public void setData(ProposeDhEciesResponse data) {
        this.data = data;
    }
}