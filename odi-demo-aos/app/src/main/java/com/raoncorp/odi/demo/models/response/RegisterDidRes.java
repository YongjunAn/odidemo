package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.response.RegisterDidResponse;

public class RegisterDidRes {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private RegisterDidResponse data;

    public RegisterDidRes(String status, RegisterDidResponse data) {
        this.status = status;
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public RegisterDidResponse getData() {
        return data;
    }

    public void setData(RegisterDidResponse data) {
        this.data = data;
    }
}