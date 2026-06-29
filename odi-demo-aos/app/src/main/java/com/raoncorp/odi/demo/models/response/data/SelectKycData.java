package com.raoncorp.odi.demo.models.response.data;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class SelectKycData {
    @SerializedName("data")
    private ArrayList<String> data;

    public SelectKycData(ArrayList<String> data) {
        this.data = data;
    }

    public ArrayList<String> getData() {
        return data;
    }

    public void setData(ArrayList<String> data) {
        this.data = data;
    }
}