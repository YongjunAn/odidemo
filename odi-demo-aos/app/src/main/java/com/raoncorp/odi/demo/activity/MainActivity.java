package com.raoncorp.odi.demo.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.raoncorp.odi.demo.activity.did.DIDActivity;
import com.raoncorp.odi.demo.activity.did.DIDAuthActivity;
import com.raoncorp.odi.demo.activity.etc.EtcActivity;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.activity.setting.SettingActivity;
import com.raoncorp.odi.demo.activity.tandc.TAndCActivity;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.dialog.VCBottomDialog;
import com.raoncorp.odi.demo.dialog.VPBottomDialog;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.http.HttpUtil;
import com.raoncorp.odi.demo.http.HttpUtilRes;
import com.raoncorp.odi.demo.message.VCIssueMessageProcessor;
import com.raoncorp.odi.demo.models.response.GetDidDocRes;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raonsecure.odi.wallet.didManager.DIDManager;
import com.raonsecure.odi.wallet.didManager.didData.DIDDocument;
import com.raonsecure.odi.wallet.keyManager.KeyManager;
import com.raonsecure.odi.wallet.multibase.MultibaseEnum;
import com.raonsecure.odi.wallet.utility.OmniObject;

import java.util.UUID;

public class MainActivity extends AppCompatActivity {
    CustomAlertDialog customAlertDialog;
    KeyManager<OmniObject> keyManager;
    DIDManager<OmniObject> didManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        customAlertDialog = new CustomAlertDialog(this);
        keyManager = new KeyManager<>(getApplicationContext().getFilesDir().getPath(), Common.KEYMANAGER_WALLET, getApplicationContext());
        didManager = new DIDManager<>(getApplicationContext().getFilesDir().getPath(), Common.DIDMANAGER_WALLET, getApplicationContext());


        // 저장된 app id가 없으면 새로 생성
        if(AppPrefs.getAppId(getApplicationContext()).equals("")){
            AppPrefs.setAppId(getApplicationContext(), UUID.randomUUID().toString());
        }



        Button button_did = findViewById(R.id.button_did);
        button_did.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(didManager.isMainDASet()){
                    customAlertDialog.showConfirmDialog("알림",  "이미 DID 등록을 진행했습니다.");
                    try {
                        String walletDids = didManager.getDocument().toJson();
                        System.out.println(" wallet >>> : " + walletDids);

                        String getDidDoc = new VCIssueMessageProcessor().getDidDoc("did:omn:j64");
                        new Thread() {
                            public void run() {
                                HttpUtilRes httpUtilRes = null;
                                try {
                                    httpUtilRes = HttpUtil.getInstance().send(AppPrefs.getCommonUrl(getApplicationContext()) + "/v1/get-diddoc", getDidDoc, MessageMode.PLAIN.getMsg());
                                    String res = httpUtilRes.getResponse();
                                    GetDidDocRes getDidDocRes = new Gson().fromJson(res, GetDidDocRes.class);

                                    String issuerDoc = new String(MultibaseEnum.decode(getDidDocRes.getData().getDiddoc()));
                                    System.out.println(" bc >>> : " + issuerDoc);
                                }catch (Exception e){
                                    e.printStackTrace();
                                }
                            }
                        }.start();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Intent intent = new Intent(getApplicationContext(), DIDActivity.class);
                    startActivity(intent);
                }
            }
        });


        Button button_vc = findViewById(R.id.button_vc);
        button_vc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                VCBottomDialog bottomSheetDialog = new VCBottomDialog();
                bottomSheetDialog.show(getSupportFragmentManager(), "myBottomSheetDialog");
            }
        });


        Button button_vp = findViewById(R.id.button_vp);
        button_vp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                VPBottomDialog bottomSheetDialog = new VPBottomDialog();
                bottomSheetDialog.show(getSupportFragmentManager(), "myVpBottomSheetDialog");
            }
        });

        Button button_didauth = findViewById(R.id.button_didauth);
        button_didauth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), DIDAuthActivity.class);
                startActivity(intent);
            }
        });


        Button button_etc = findViewById(R.id.button_etc);
        button_etc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), EtcActivity.class);
                startActivity(intent);
            }
        });

        Button button_setting = findViewById(R.id.button_setting);
        button_setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), SettingActivity.class);
                startActivity(intent);
            }
        });

        Button button_get_terms_and_conditions = findViewById(R.id.button_get_terms_and_conditions);
        button_get_terms_and_conditions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), TAndCActivity.class);
                startActivity(intent);
            }
        });


    }
}