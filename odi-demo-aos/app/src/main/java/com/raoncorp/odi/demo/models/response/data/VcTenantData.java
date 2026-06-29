package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.TenantSchemeModel;

import java.util.List;

public class VcTenantData {
    @SerializedName("schemaList")
    private List<TenantSchemeModel> schemaList;

    public List<TenantSchemeModel> getSchemaList() {
        return schemaList;
    }

    public void setSchemaList(List<TenantSchemeModel> schemaList) {
        this.schemaList = schemaList;
    }
}