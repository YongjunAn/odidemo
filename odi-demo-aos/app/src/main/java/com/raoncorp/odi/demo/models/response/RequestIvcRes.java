package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.attach.OdiCommand;
import com.raonsecure.odi.sdk.message.model.response.RequestIvcResponse;

public class RequestIvcRes {
    @SerializedName("status")
    private String status;

    @SerializedName("command")
    private OdiCommand command;

    @SerializedName("data")
    private RequestIvcResponse data;

    public RequestIvcRes(String status, OdiCommand command, RequestIvcResponse data) {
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

    public RequestIvcResponse getData() {
        return data;
    }

    public void setData(RequestIvcResponse data) {
        this.data = data;
    }
}