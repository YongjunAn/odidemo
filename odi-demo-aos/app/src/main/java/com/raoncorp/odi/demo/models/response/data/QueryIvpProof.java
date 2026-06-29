package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class QueryIvpProof implements Serializable {
    @SerializedName("created")
    private String created;

    @SerializedName("kid")
    private String kid;

    @SerializedName("sigType")
    private String sigType;

    @SerializedName("signature")
    private String signature;

    public String getCreated() {
        return created;
    }

    public void setCreated(String created) {
        this.created = created;
    }

    public String getKid() {
        return kid;
    }

    public void setKid(String kid) {
        this.kid = kid;
    }

    public String getSigType() {
        return sigType;
    }

    public void setSigType(String sigType) {
        this.sigType = sigType;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }
}