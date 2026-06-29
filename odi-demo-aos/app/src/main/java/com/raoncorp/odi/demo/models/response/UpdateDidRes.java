package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.response.UpdateDidResponse;

public class UpdateDidRes {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private UpdateDidResponse data;

    public UpdateDidRes(String status, UpdateDidResponse data) {
        this.status = status;
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public UpdateDidResponse getData() {
        return data;
    }

    public void setData(UpdateDidResponse data) {
        this.data = data;
    }


}
