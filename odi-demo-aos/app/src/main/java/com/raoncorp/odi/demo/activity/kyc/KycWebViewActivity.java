package com.raoncorp.odi.demo.activity.kyc;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

import com.raoncorp.odi.demo.R;

import java.util.logging.Level;
import java.util.logging.Logger;

public class KycWebViewActivity extends AppCompatActivity {
    private WebView mWebView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kyc_webview);

        Intent intent = getIntent();
        String url = null;
        String param = null;

        if(intent.getStringExtra("url") != null){
            url = intent.getStringExtra("url");
        }

        if(intent.getStringExtra("param") != null){
            param = intent.getStringExtra("param");
        }

        mWebView = findViewById(R.id.webview);
        mWebView.setInitialScale(250);
        mWebView.setBackgroundColor(Color.TRANSPARENT);

        WebSettings webSettings = mWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setTextZoom(100);
        webSettings.setUserAgentString("Mozilla/5.0 (Android) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.5845.179 Mobile Safari/537.36");
        // webSettings.setUserAgentString("Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.5845.179 Mobile Safari/537.36");

        webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        mWebView.setLayerType(View.LAYER_TYPE_SOFTWARE, null);

        // cache set
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        //TODO Migration below deprecated functions.
        //webSettings.setAppCacheEnabled(true);
        //webSettings.setAppCachePath(getApplicationContext().getCacheDir().getAbsolutePath());
//        mWebView.setWebChromeClient(new WebChromeClient() {
//            @Override
//            public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
//                System.out.println("onJsAlert >>> " + url + " " + message + " " + result);
//                return super.onJsAlert(view, url, message, result);
//            }
//        });
        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                view.loadUrl(url);
                return true;
            }
        });

        mWebView.addJavascriptInterface(new JavaScriptInterface(), "android");

        if (url != null && param != null) {
            mWebView.postUrl(url, param.getBytes());
        } else {
            Logger.getGlobal().log(Level.WARNING, "필수 값 에러");
        }

    }
    private class JavaScriptInterface {
        @JavascriptInterface
        public void nativeCall_KycComplete(boolean isComplete, String txId) {
            Intent intent = new Intent();
            if (isComplete) {
                intent.putExtra("txid", txId);
                setResult(RESULT_OK, intent);
            } else {
                setResult(RESULT_CANCELED, intent);
            }
            finish();
        }
        @JavascriptInterface
        public void nativeCall_KycCompleteJson(boolean isComplete, String message) {
            Intent intent = new Intent();
            if (isComplete) {
                intent.putExtra("message", message);
                setResult(RESULT_OK, intent);
            } else {
                setResult(RESULT_CANCELED, intent);
            }
            finish();
        }
    }
}