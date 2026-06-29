package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.response.RequestDhEciesResponse;

public class RequestDhRes {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private RequestDhEciesResponse data;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public RequestDhEciesResponse getData() {
        return data;
    }

    public void setData(RequestDhEciesResponse data) {
        this.data = data;
    }
}