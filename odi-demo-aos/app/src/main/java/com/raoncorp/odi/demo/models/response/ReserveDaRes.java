package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.response.ReserveDaResponse;

public class ReserveDaRes {

    @SerializedName("status")
    private String status;
    @SerializedName("data")
    private ReserveDaResponse data;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ReserveDaResponse getData() {
        return data;
    }

    public void setData(ReserveDaResponse data) {
        this.data = data;
    }
}
