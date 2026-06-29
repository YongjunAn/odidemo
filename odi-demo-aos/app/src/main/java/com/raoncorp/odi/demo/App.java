package com.raoncorp.odi.demo;

import android.app.Application;

import com.raoncorp.odi.demo.http.HttpUtil;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // 앱 시작 시, Application Context를 전달하여 NetworkUtil을 초기화
        HttpUtil.initialize(this);
    }
}