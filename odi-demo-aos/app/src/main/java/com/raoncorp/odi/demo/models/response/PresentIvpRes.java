package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.response.RequestIvcResponse;

public class PresentIvpRes {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private RequestIvcResponse data;

    public PresentIvpRes(String status, RequestIvcResponse data) {
        this.status = status;
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public RequestIvcResponse getData() {
        return data;
    }

    public void setData(RequestIvcResponse data) {
        this.data = data;
    }
}