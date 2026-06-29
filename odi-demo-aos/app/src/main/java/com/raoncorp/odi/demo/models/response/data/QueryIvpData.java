package com.raoncorp.odi.demo.models.response.data;


import com.google.gson.annotations.SerializedName;
import com.raonsecure.odi.wallet.vcmanager.data.vp.SubmissionCondition;

import java.io.Serializable;
import java.util.List;

public class QueryIvpData implements Serializable {
    @SerializedName("srvId")
    private String srvId;

    @SerializedName("srvName")
    private String srvName;

    @SerializedName("srvDesc")
    private String srvDesc;

    @SerializedName("spName")
    private String spName;

    @SerializedName("authType")
    private Integer authType;

    @SerializedName("conditionList")
    private List<SubmissionCondition> conditionList;

    public String getSrvId() {
        return srvId;
    }

    public void setSrvId(String srvId) {
        this.srvId = srvId;
    }

    public String getSrvName() {
        return srvName;
    }

    public void setSrvName(String srvName) {
        this.srvName = srvName;
    }

    public String getSrvDesc() {
        return srvDesc;
    }

    public void setSrvDesc(String srvDesc) {
        this.srvDesc = srvDesc;
    }

    public String getSpName() {
        return spName;
    }

    public void setSpName(String spName) {
        this.spName = spName;
    }

    public Integer getAuthType() {
        return authType;
    }

    public void setAuthType(Integer authType) {
        this.authType = authType;
    }

    public List<SubmissionCondition> getConditionList() {
        return conditionList;
    }

    public void setConditionList(List<SubmissionCondition> conditionList) {
        this.conditionList = conditionList;
    }

}