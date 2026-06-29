package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.ProofModel;
import com.raoncorp.odi.demo.models.response.data.ProposeDidauthResData;

public class ProposeDidauthRes {
    @SerializedName("status")
    private String status;

    @SerializedName("txId")
    private String txId;

    @SerializedName("signer")
    private String signer;

    @SerializedName("data")
    private ProposeDidauthResData data;

    @SerializedName("proof")
    private ProofModel proof;

    public ProposeDidauthRes(String status, String txId, String signer, ProposeDidauthResData data, ProofModel proof) {
        this.status = status;
        this.txId = txId;
        this.signer = signer;
        this.data = data;
        this.proof = proof;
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

    public String getSigner() {
        return signer;
    }

    public void setSigner(String signer) {
        this.signer = signer;
    }

    public ProposeDidauthResData getData() {
        return data;
    }

    public void setData(ProposeDidauthResData data) {
        this.data = data;
    }

    public ProofModel getProof() {
        return proof;
    }

    public void setProof(ProofModel proof) {
        this.proof = proof;
    }
}
