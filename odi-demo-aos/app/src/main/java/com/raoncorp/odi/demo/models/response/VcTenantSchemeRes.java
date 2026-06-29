package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.response.data.VcTenantData;

public class VcTenantSchemeRes {
    @SerializedName("code")
    private String code;
    @SerializedName("message")
    private String message;
    @SerializedName("data")
    private VcTenantData data;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public VcTenantData getData() {
        return data;
    }

    public void setData(VcTenantData data) {
        this.data = data;
    }
}