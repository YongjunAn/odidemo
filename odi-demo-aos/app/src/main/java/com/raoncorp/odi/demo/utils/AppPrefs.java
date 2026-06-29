package com.raoncorp.odi.demo.utils;

import android.content.Context;

import com.raoncorp.odi.demo.activity.setting.HostStatus;
import com.raoncorp.odi.demo.config.Common;


public class AppPrefs {



    public static void setAppId(Context context, String appID){
        SharedPreferenceManager.setString(context, Common.APP_ID, appID);

    }

    public static String getAppId(Context context){
        return SharedPreferenceManager.getString(context, Common.APP_ID);
    }

    public static void setHostStatus(Context context, HostStatus hostStatus){
        SharedPreferenceManager.setHostStatus(context, Common.HOST_STATUS, hostStatus);
    }

    public static int getHostStatus(Context context){
        return SharedPreferenceManager.getHostStatus(context, Common.HOST_STATUS);
    }

    public static void setHostUrl(Context context, String hostUrl){
        SharedPreferenceManager.setHostUrl(context, Common.DAS_URL_KEY, hostUrl);

    }

    public static String getHostUrl(Context context){
        return SharedPreferenceManager.getHostUrl(context, Common.DAS_URL_KEY);
    }

    public static void setCommonUrl(Context context, String commonUrl){
        SharedPreferenceManager.setCommonUrl(context, Common.COMMON_URL_KEY, commonUrl);

    }

    public static String getCommonUrl(Context context){
        return SharedPreferenceManager.getCommonUrl(context, Common.COMMON_URL_KEY);
    }

    public static void setTenantUrl(Context context, String tenantUrl){
        SharedPreferenceManager.setTenantUrl(context, Common.TENANT_URL_KEY, tenantUrl);

    }

    public static String getTenantUrl(Context context){
        return SharedPreferenceManager.getTenantUrl(context, Common.TENANT_URL_KEY);
    }

    public static void setSkipKycDidRegister(Context context, boolean isSkipKyc){
        SharedPreferenceManager.setSkipKycDidRegister(context, Common.SKIP_KYC_DID_REGISTER, isSkipKyc);

    }

    public static boolean getSkipKycDidRegister(Context context){
        return SharedPreferenceManager.getSkipKycDidRegister(context, Common.SKIP_KYC_DID_REGISTER);
    }
}
