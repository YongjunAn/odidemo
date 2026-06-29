package com.raoncorp.odi.demo.models.base;

import com.raonsecure.odi.wallet.utility.ODIJsonSortUtil;
import com.raonsecure.odi.wallet.utility.json.GsonWrapper;

public abstract class BaseModel {
    public String toJson() {
        GsonWrapper gsonWrapper = new GsonWrapper();
        String json = gsonWrapper.toJson(this);

        ODIJsonSortUtil.sortJsonString(gsonWrapper, json);

        return ODIJsonSortUtil.sortJsonString(gsonWrapper, json);
    }

    public abstract void fromJson(String value);
}