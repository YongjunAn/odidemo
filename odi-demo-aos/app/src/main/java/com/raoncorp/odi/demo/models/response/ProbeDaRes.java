package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.response.ProbeDaResponse;

public class ProbeDaRes {
    @SerializedName("status")
    private String status;
    @SerializedName("data")
    private ProbeDaResponse data;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ProbeDaResponse getData() {
        return data;
    }

    public void setData(ProbeDaResponse data) {
        this.data = data;
    }


}
