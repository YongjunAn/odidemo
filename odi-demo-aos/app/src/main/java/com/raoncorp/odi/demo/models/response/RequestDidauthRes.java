package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.response.RequestDidAuthResponse;

public class RequestDidauthRes extends AbstractProof{
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private RequestDidAuthResponse data;

    public RequestDidauthRes(String status, RequestDidAuthResponse data) {
        this.status = status;
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public RequestDidAuthResponse getData() {
        return data;
    }

    public void setData(RequestDidAuthResponse data) {
        this.data = data;
    }
}