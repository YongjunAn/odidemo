package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.attach.OdiCommand;
import com.raonsecure.odi.sdk.message.model.response.RequestDidResponse;

public class RequestDidResponseRes {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private RequestDidResponse data;

    @SerializedName("command")
    private OdiCommand command;

    public RequestDidResponseRes(String status, RequestDidResponse data, OdiCommand command) {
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

    public RequestDidResponse getData() {
        return data;
    }

    public void setData(RequestDidResponse data) {
        this.data = data;
    }

    public OdiCommand getCommand() {
        return command;
    }

    public void setCommand(OdiCommand command) {
        this.command = command;
    }
}