package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;

public class ProposeDidauthResData {
    @SerializedName("nonce")
    private String nonce;

    @SerializedName("authType")
    private int authType;

    @SerializedName("tenantName")
    private String tenantName;

    public ProposeDidauthResData(String nonce, int authType, String tenantName) {
        this.nonce = nonce;
        this.authType = authType;
        this.tenantName = tenantName;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    public int getAuthType() {
        return authType;
    }

    public void setAuthType(int authType) {
        this.authType = authType;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }
}