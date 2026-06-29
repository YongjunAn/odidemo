package com.raoncorp.odi.demo.models.response;

import com.google.gson.annotations.SerializedName;
import com.raoncorp.odi.demo.models.response.data.OfferIvpData;

public class OfferIvpModel {
    @SerializedName("offerId")
    private String offerId;

    @SerializedName("type")
    private String type;

    @SerializedName("expireDate")
    private String expireDate;

    @SerializedName("data")
    private OfferIvpData data;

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

    public String getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(String expireDate) {
        this.expireDate = expireDate;
    }

    public OfferIvpData getData() {
        return data;
    }

    public void setData(OfferIvpData data) {
        this.data = data;
    }
}
