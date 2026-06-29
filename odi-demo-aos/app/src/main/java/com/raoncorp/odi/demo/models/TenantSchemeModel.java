package com.raoncorp.odi.demo.models;

public class TenantSchemeModel {
    private String schemaIdentifier = "";
    private String schemaName = "";
    private String logo = "";

    // fixme [LinkedVC] 서버에서 list 내려주도록 지원해주면 삭제 예정.
    private int type = -1;
    private String appName = "";

    // Getter and Setter methods
    public String getSchemaIdentifier() {
        return schemaIdentifier;
    }

    public void setSchemaIdentifier(String schemaIdentifier) {
        this.schemaIdentifier = schemaIdentifier;
    }

    public String getSchemaName() {
        return schemaName;
    }

    public void setSchemaName(String schemaName) {
        this.schemaName = schemaName;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }
}