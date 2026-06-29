package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.VcSchemeIssuerModel;

import java.util.List;

public class VcSchemeData {
    @SerializedName("issuerList")
    private List<VcSchemeIssuerModel> issuerList;

    public List<VcSchemeIssuerModel> getIssuerList() {
        return issuerList;
    }

    public void setIssuerList(List<VcSchemeIssuerModel> issuerList) {
        this.issuerList = issuerList;
    }
}