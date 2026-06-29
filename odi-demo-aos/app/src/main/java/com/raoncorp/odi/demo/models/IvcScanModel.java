package com.raoncorp.odi.demo.models;

import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.response.data.IvcScanData;

public class IvcScanModel {

    @SerializedName("expireDate")
    private String expireDate;

    @SerializedName("offerId")
    private String offerId;

    @SerializedName("type")
    private String type;

    @SerializedName("data")
    private IvcScanData data;

    // Constructors
    public IvcScanModel(String expireDate, String offerId, String type, IvcScanData data) {
        this.expireDate = expireDate;
        this.offerId = offerId;
        this.type = type;
        this.data = data;
    }

    // Getters and Setters
    public String getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(String expireDate) {
        this.expireDate = expireDate;
    }

    public String getOfferId() {
        return offerId;
    }

    public void setOfferId(String offerId) {
        this.offerId = offerId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public IvcScanData getData() {
        return data;
    }

    public void setData(IvcScanData data) {
        this.data = data;
    }
}