package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.attach.OdiCommand;
import com.raonsecure.odi.sdk.message.model.response.ProposeIvcResponse;

public class ProposeIvcRes {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private ProposeIvcResponse data;

    // case - authDid
    @SerializedName("command")
    private OdiCommand command;

    public ProposeIvcRes(String status, ProposeIvcResponse data, OdiCommand command) {
        this.status = status;
        this.data = data;
        this.command = command;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ProposeIvcResponse getData() {
        return data;
    }

    public void setData(ProposeIvcResponse data) {
        this.data = data;
    }

    public OdiCommand getCommand() {
        return command;
    }

    public void setCommand(OdiCommand command) {
        this.command = command;
    }
}