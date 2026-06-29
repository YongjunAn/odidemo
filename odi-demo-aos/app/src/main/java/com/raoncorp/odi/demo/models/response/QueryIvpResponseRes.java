package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.response.data.QueryIvpData;
import com.raoncorp.odi.demo.models.response.data.QueryIvpProof;

import java.io.Serializable;

public class QueryIvpResponseRes extends AbstractProof {
    @SerializedName("status")
    private String status;

    @SerializedName("txId")
    private String txId;

//    @SerializedName("signer")
//    private String signer;

    @SerializedName("data")
    private QueryIvpData data;

//    @SerializedName("proof")
//    private QueryIvpProof proof;

    public QueryIvpResponseRes() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTxId() {
        return txId;
    }

    public void setTxId(String txId) {
        this.txId = txId;
    }

//    public String getSigner() {
//        return signer;
//    }
//
//    public void setSigner(String signer) {
//        this.signer = signer;
//    }

    public QueryIvpData getData() {
        return data;
    }

    public void setData(QueryIvpData data) {
        this.data = data;
    }

//    public QueryIvpProof getProof() {
//        return proof;
//    }
//
//    public void setProof(QueryIvpProof proof) {
//        this.proof = proof;
//    }
}