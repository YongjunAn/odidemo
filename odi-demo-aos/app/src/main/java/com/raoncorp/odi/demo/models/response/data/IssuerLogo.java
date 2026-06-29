package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;

public class IssuerLogo {
    @SerializedName("link")
    private String link;

    @SerializedName("multibase")
    private String multibase;

    public String getLink() {
        return link;
    }

    public String getMultibase() {
        return multibase;
    }
}