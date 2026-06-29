package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;

public class QueryIvcData {
    @SerializedName("schemaName")
    private String schemaName;

    @SerializedName("schemaDesc")
    private String schemaDesc;

    @SerializedName("schemaId")
    private String schemaId;

    @SerializedName("issuerName")
    private String issuerName;

    @SerializedName("offerDate")
    private String offerDate;

    @SerializedName("issuerLogo")
    private IssuerLogo issuerLogo;

    @SerializedName("schemaType")
    private String schemaType;

    public String getSchemaName() {
        return schemaName;
    }

    public String getSchemaDesc() {
        return schemaDesc;
    }

    public String getSchemaId() {
        return schemaId;
    }

    public String getIssuerName() {
        return issuerName;
    }

    public String getOfferDate() {
        return offerDate;
    }

    public IssuerLogo getIssuerLogo() {
        return issuerLogo;
    }

    public String getSchemaType() {
        return schemaType;
    }
}