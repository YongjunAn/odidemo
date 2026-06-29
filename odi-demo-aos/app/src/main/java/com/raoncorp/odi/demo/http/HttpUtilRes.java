package com.raoncorp.odi.demo.http;

import com.google.gson.annotations.SerializedName;

public class HttpUtilRes {

    @SerializedName("header")
    private String header;
    @SerializedName("response")
    private String response;

    public HttpUtilRes(String header, String response) {
        this.header = header;
        this.response = response;
    }

    public String getHeader() {
        return header;
    }

    public void setHeader(String header) {
        this.header = header;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }



}
