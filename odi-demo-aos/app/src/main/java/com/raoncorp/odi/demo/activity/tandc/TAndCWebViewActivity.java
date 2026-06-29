package com.raoncorp.odi.demo.activity.tandc;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.raoncorp.odi.demo.R;

import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TAndCWebViewActivity extends AppCompatActivity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_terms_and_conditions_webview);

        Intent intent = getIntent();
        String url = intent.getStringExtra("url");
        String issuerName = intent.getStringExtra("issuerName");
        String spName = intent.getStringExtra("spName");
        String schemaName = intent.getStringExtra("schemaName");
        ArrayList<String> claims = intent.getStringArrayListExtra("claims");

        Button btnOk = findViewById(R.id.btn_ok);
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        webView = findViewById(R.id.webview);
        webView.setInitialScale(180);
        webView.setBackgroundColor(Color.TRANSPARENT);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                String script = String.format("initTermsArguments('" + issuerName + "','" + spName + "','" + schemaName + "'," + new Gson().toJson(claims) + ")");
                view.loadUrl("javascript:" + script);
            }
        });
        if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
            webView.loadUrl(url);
        } else {
            Logger.getGlobal().log(Level.WARNING, "필수 값 에러");
        }
    }
}