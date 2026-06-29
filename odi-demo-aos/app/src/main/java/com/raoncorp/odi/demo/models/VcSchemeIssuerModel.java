package com.raoncorp.odi.demo.models;

public class VcSchemeIssuerModel {

    private String tenantIdentifier = "";     // Tenant 식별자
    private String tenantName = "";           // Tenant 이름
    private String da = "";                   // Tenant DA
    private int availableSchemaCount = -1;    // 발급 가능한 증명서 수
    private String logo = "";                 // <multibase> 테넌트 로고 이미지 - url형식으로 변경될 예정.

    // 임시처리
    private int localLogo = -1;

    // Getters and setters
    public String getTenantIdentifier() {
        return tenantIdentifier;
    }

    public void setTenantIdentifier(String tenantIdentifier) {
        this.tenantIdentifier = tenantIdentifier;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getDa() {
        return da;
    }

    public void setDa(String da) {
        this.da = da;
    }

    public int getAvailableSchemaCount() {
        return availableSchemaCount;
    }

    public void setAvailableSchemaCount(int availableSchemaCount) {
        this.availableSchemaCount = availableSchemaCount;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public int getLocalLogo() {
        return localLogo;
    }

    public void setLocalLogo(int localLogo) {
        this.localLogo = localLogo;
    }
}
