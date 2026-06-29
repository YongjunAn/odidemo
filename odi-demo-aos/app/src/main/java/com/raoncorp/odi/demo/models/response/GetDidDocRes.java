package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.response.GetDidDocResponse;

public class GetDidDocRes {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private GetDidDocResponse data;

    public GetDidDocRes(String status, GetDidDocResponse data) {
        this.status = status;
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public GetDidDocResponse getData() {
        return data;
    }

    public void setData(GetDidDocResponse data) {
        this.data = data;
    }
}