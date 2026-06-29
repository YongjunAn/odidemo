package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class OdiIvpFilterData implements Serializable {
    @SerializedName("alList")
    private List<String> alList;

    @SerializedName("issuerList")
    private List<String> issuerList;

    @SerializedName("requiredClaimList")
    private List<String> requiredClaimList;

}