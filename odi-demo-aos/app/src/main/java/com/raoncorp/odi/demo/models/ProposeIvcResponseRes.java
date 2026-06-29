package com.raoncorp.odi.demo.models;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.attach.OdiCommand;
import com.raonsecure.odi.sdk.message.model.response.ProposeIvcResponse;

public class ProposeIvcResponseRes {
    @SerializedName("status")
    private String status;

    @SerializedName("command")
    private OdiCommand command;

    @SerializedName("data")
    private ProposeIvcResponse data;

    public ProposeIvcResponseRes(String status, OdiCommand command, ProposeIvcResponse data) {
        this.status = status;
        this.command = command;
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public OdiCommand getCommand() {
        return command;
    }

    public void setCommand(OdiCommand command) {
        this.command = command;
    }

    public ProposeIvcResponse getData() {
        return data;
    }

    public void setData(ProposeIvcResponse data) {
        this.data = data;
    }
}