package com.raoncorp.odi.demo.activity.setting;

public class HostItem {
    String dasUrl;
    String commonUrl;
    String tenantUrl;
    String title;

    HostItem(String dasUrl, String commonUrl, String tenantUrl, String title){
        this.dasUrl = dasUrl;
        this.commonUrl = commonUrl;
        this.tenantUrl = tenantUrl;
        this.title = title;
    }
}
