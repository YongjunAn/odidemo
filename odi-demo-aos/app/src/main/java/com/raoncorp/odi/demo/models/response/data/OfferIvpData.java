package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.sdk.message.model.attach.OdiDataParam;

public class OfferIvpData {
    @SerializedName("protoId")
    private String protoId;

    @SerializedName("protoUrl")
    private String protoUrl;

    @SerializedName("param")
    private OdiDataParam param;

    public String getProtoId() {
        return protoId;
    }

    public void setProtoId(String protoId) {
        this.protoId = protoId;
    }

    public String getProtoUrl() {
        return protoUrl;
    }

    public void setProtoUrl(String protoUrl) {
        this.protoUrl = protoUrl;
    }

    public OdiDataParam getParam() {
        return param;
    }

    public void setParam(OdiDataParam param) {
        this.param = param;
    }
}
