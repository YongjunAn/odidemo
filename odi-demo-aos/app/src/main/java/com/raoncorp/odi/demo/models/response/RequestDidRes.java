package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.attach.OdiCommand;

public class RequestDidRes {
    @SerializedName("status")
    private String status;

    @SerializedName("txId")
    private String txId;

    @SerializedName("command")
    private OdiCommand command;

    public RequestDidRes(String status, String txId, OdiCommand command) {
        this.status = status;
        this.txId = txId;
        this.command = command;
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

    public OdiCommand getCommand() {
        return command;
    }

    public void setCommand(OdiCommand command) {
        this.command = command;
    }
}