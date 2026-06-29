package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;

public class ServiceUrlData {
    @SerializedName("serviceUrl")
    private String serviceUrl;

    public String getServiceUrl() {
        return serviceUrl;
    }

    public void setServiceUrl(String serviceUrl) {
        this.serviceUrl = serviceUrl;
    }
}