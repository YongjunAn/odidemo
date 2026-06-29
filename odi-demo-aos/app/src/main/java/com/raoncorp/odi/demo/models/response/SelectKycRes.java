package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.response.data.SelectKycData;

public class SelectKycRes {
    @SerializedName("status")
    private String status;
    @SerializedName("data")
    private SelectKycData data;

    public SelectKycRes(String status, SelectKycData data) {
        this.status = status;
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public SelectKycData getData() {
        return data;
    }

    public void setData(SelectKycData data) {
        this.data = data;
    }
}