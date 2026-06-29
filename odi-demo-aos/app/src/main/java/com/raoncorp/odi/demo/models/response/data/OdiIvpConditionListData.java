package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.base.BaseModel;

import java.io.Serializable;
import java.util.List;

public class OdiIvpConditionListData extends BaseModel {
    @SerializedName("category")
    private String category;

    @SerializedName("schemaList")
    private List<String> schemaList;

    @SerializedName("displayClaimList")
    private List<String> displayClaimList;

    @SerializedName("filter")
    private OdiIvpFilterData filter;

    @Override
    public void fromJson(String value) {

    }
}