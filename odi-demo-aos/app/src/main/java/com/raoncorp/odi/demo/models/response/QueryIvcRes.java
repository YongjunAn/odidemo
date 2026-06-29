package com.raoncorp.odi.demo.models.response;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.ProofModel;
import com.raoncorp.odi.demo.models.response.data.QueryIvcData;

public class QueryIvcRes extends AbstractProof {
    @SerializedName("status")
    private String status;

    @SerializedName("txId")
    private String txId;

    @SerializedName("data")
    private QueryIvcData data;

    public String getStatus() {
        return status;
    }

    public String getTxId() {
        return txId;
    }

//    public String getSigner() {
//        return signer;
//    }

    public QueryIvcData getData() {
        return data;
    }

//    public ProofModel getProof() {
//        return proof;
//    }
//
//    public void setProof(ProofModel proofModel){
//        proof = proofModel;
//    }

    @Override
    public void fromJson(String value) {
        QueryIvcRes queryIvcRes = new Gson().fromJson(value,QueryIvcRes.class);
        
        this.status = queryIvcRes.status;
        this.txId = queryIvcRes.txId;
//        this.signer = queryIvcRes.signer;
        this.data = queryIvcRes.data;
//        this.proof = queryIvcRes.proof;
    }
}