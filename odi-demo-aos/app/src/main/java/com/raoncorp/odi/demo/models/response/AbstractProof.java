package com.raoncorp.odi.demo.models.response;

import com.fasterxml.jackson.databind.ser.Serializers;
import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.base.BaseModel;
import com.raoncorp.odi.demo.models.response.data.QueryIvpProof;

import java.io.Serializable;

public class AbstractProof extends BaseModel {

    @SerializedName("signer")
    private String signer;


    @SerializedName("proof")
    private QueryIvpProof proof;

    public String getSigner() {
        return signer;
    }

    public void setSigner(String signer) {
        this.signer = signer;
    }

    public QueryIvpProof getProof() {
        return proof;
    }

    public void setProof(QueryIvpProof proof) {
        this.proof = proof;
    }


    @Override
    public void fromJson(String value) {

    }
}
