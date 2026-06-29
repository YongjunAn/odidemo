package com.raoncorp.odi.demo.activity.did;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.activity.vp.QRScanner;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.dialog.ProgressBar;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.http.HttpUtil;
import com.raoncorp.odi.demo.http.HttpUtilException;
import com.raoncorp.odi.demo.http.HttpUtilRes;
import com.raoncorp.odi.demo.message.DIDAuthMessageProcessor;
import com.raoncorp.odi.demo.message.MessageProcessor;
import com.raoncorp.odi.demo.models.IvcScanModel;
import com.raoncorp.odi.demo.models.response.GetDidDocRes;
import com.raoncorp.odi.demo.models.response.ProposeDidauthRes;
import com.raoncorp.odi.demo.models.response.RequestDidauthRes;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raonsecure.odi.sdk.message.constant.OdiMessageType;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseRequest;
import com.raonsecure.odi.sdk.message.model.request.RequestDidAuthRequest;
import com.raonsecure.odi.wallet.didManager.DIDManager;
import com.raonsecure.odi.wallet.didManager.didData.DIDDocument;
import com.raonsecure.odi.wallet.eoscommander.crypto.digest.Sha256;
import com.raonsecure.odi.wallet.exception.ODIException;
import com.raonsecure.odi.wallet.keyManager.KeyManager;
import com.raonsecure.odi.wallet.keyManager.keyData.RawSignKeyInfo;
import com.raonsecure.odi.wallet.keyManager.keyData.SignatureInfo;
import com.raonsecure.odi.wallet.multibase.MultibaseEnum;
import com.raonsecure.odi.wallet.utility.OmniObject;
import com.raonsecure.odi.wallet.vcmanager.VCManager;

import java.util.ArrayList;
import java.util.List;

public class DIDAuthActivity extends AppCompatActivity {

    KeyManager<OmniObject> keyManager;
    DIDManager<OmniObject> didManager;
    VCManager<OmniObject> vcManager;
    HttpUtil httpUtil = HttpUtil.getInstance();
    CustomAlertDialog customAlertDialog;
    ProgressBar progressBar;
    MessageProcessor messageProcessor = new MessageProcessor();
    DIDAuthMessageProcessor didAuthMessageProcessor = new DIDAuthMessageProcessor();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_didauth);

        progressBar = new ProgressBar(this);
        keyManager = new KeyManager<>(getApplicationContext().getFilesDir().getPath(), Common.KEYMANAGER_WALLET, getApplicationContext());
        didManager = new DIDManager<>(getApplicationContext().getFilesDir().getPath(), Common.DIDMANAGER_WALLET, getApplicationContext());
        vcManager = new VCManager<>(getApplicationContext().getFilesDir().getPath(), Common.VCMANAGER_WALLET, getApplicationContext());
        customAlertDialog = new CustomAlertDialog(this);


        // Button - QR 스캔
        Button button_qr = findViewById(R.id.button_qr);
        button_qr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // QR 스캔 Activity
                new IntentIntegrator(DIDAuthActivity.this).setDesiredBarcodeFormats(BarcodeFormat.QR_CODE.name()).setCaptureActivity(QRScanner.class).initiateScan();
            }
        });

        // Button - DID Auth 검증 요청
        Button button_didauth_request = findViewById(R.id.button_didauth_request);
        button_didauth_request.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showProgressBar();
                proposeDidAuth();
            }
        });
    }


    // CallBack - QR 스캔한 데이터가 들어오는 callback
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(resultCode, data);
        if (resultCode == Activity.RESULT_OK ) {
            if (result.getContents() == null || result.getContents().equals("")) {
                Toast.makeText(getApplicationContext(), "QR 코드 스캔에 실패했습니다. 다시 시도해주세요.", Toast.LENGTH_SHORT).show();
            } else {
                System.out.println("QR:" + result.getContents());
                IvcScanModel ivcScanModel = new Gson().fromJson(result.getContents(), IvcScanModel.class);
                if(!ivcScanModel.getType().equals(OdiMessageType.OFFER_DIDAUTH.getMessageType())){
                    showConfirmDialog("에러", "올바른 메시지 타입이 아닙니다.");
                } else{
                    DIDAuthMessageProcessor.authTxId = ivcScanModel.getData().getParam().getAuthTxId();
                    DIDAuthMessageProcessor.mOfferId = ivcScanModel.getOfferId();
                    DIDAuthMessageProcessor.mProtoUrl = new String(MultibaseEnum.decode(ivcScanModel.getData().getProtoUrl()));
                    showConfirmDialog("성공", "QR 스캔 성공");
                }
            }
        } else {
            Toast.makeText(getApplicationContext(), "QR 코드 스캔에 실패했습니다. 다시 시도해주세요.", Toast.LENGTH_SHORT).show();
        }
    }


    ////////////////////////////////////////////////////// Protocol //////////////////////////////////////////////////////
    public void proposeDidAuth(){
        try{
            String proposeDidAuth = didAuthMessageProcessor.proposeDidAuth();

            new Thread() {
                public void run() {
                    try {
                        HttpUtilRes httpUtilRes = httpUtil.send(DIDAuthMessageProcessor.mProtoUrl, proposeDidAuth, MessageMode.PLAIN.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        ProposeDidauthRes proposeDidauthRes = new Gson().fromJson(res, ProposeDidauthRes.class);
                        DIDAuthMessageProcessor.mTxId = proposeDidauthRes.getTxId();

                        closeProgressBar();
                        DIDAuthActivity.this.runOnUiThread(new Runnable() {
                            public void run() {
                                showPinDialog("Pin 입력", "설정한 pin을 입력해주세요", "1234", proposeDidauthRes);
                            }
                        });
                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "Profile 요청 실패\n서버에러 : " + e.getErrorMsg());
                    }
                }
            }.start();
        } catch (NullPointerException e) {
            closeProgressBar();
            showConfirmDialog("실패", "Profile 요청 실패\n메시지 sdk 에러 : " + e.getMessage());
        } catch(Exception e){
            closeProgressBar();
            showConfirmDialog("실패", "Profile 요청 실패\n메시지 sdk 에러 : " + e.getMessage());
        }
    }

    public void requestDidAuth(ProposeDidauthRes proposeDidauthRes, String pin){
        try {
            String da = didManager.getMainDA();
            OdiBaseRequest<RequestDidAuthRequest> request = didAuthMessageProcessor.requestDidauth_source(proposeDidauthRes, da);

            String source = request.toJson();
            List<RawSignKeyInfo> list = new ArrayList<>();
            RawSignKeyInfo pinKey = new RawSignKeyInfo(Common.KEY_ID_PIN, Sha256.from(pin.getBytes()).getBytes());
            list.add(pinKey);
            List<SignatureInfo> proof = keyManager.sign(source.getBytes(), list);

            String requestDidauth = didAuthMessageProcessor.requestDidAuth(request, proposeDidauthRes, proof.get(0), da);
            System.out.println(requestDidauth);

            new Thread() {
                public void run() {
                    try {
                        String url = DIDAuthMessageProcessor.mProtoUrl.replace("propose-didauth", "request-didauth");
                        HttpUtilRes  httpUtilRes = httpUtil.send(url, requestDidauth, MessageMode.PLAIN.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        closeProgressBar();

                        RequestDidauthRes requestDidauthRes = new Gson().fromJson(res, RequestDidauthRes.class);
                        if(httpUtilRes.getHeader().equals(MessageMode.SIGNED.getMsg())){
                            getDidDoc(requestDidauthRes);
                        } else {
                            if(requestDidauthRes.getStatus().equals(Common.SUCCESS)){
                                showConfirmDialog("성공", "DID Auth 검증 요청 성공");
                            } else{
                                showConfirmDialog("실패", "DID Auth 검증 요청 실패\n서버에러 : " + requestDidauthRes.getStatus());
                            }
                        }

                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "DID Auth 검증 요청 실패\n서버에러 : " + e.getErrorMsg() );
                    }
                }
            }.start();
        } catch (NullPointerException e) {
            closeProgressBar();
            showConfirmDialog("실패", "에러 : " + e.getMessage());
        } catch (Exception e) {
            closeProgressBar();
            showConfirmDialog("실패", "에러 : " + e.getMessage());
        }
    }

    public void getDidDoc(RequestDidauthRes requestDidauthRes) {
        try {
            String getDidDoc = didAuthMessageProcessor.getDidDoc(requestDidauthRes.getSigner());

            new Thread() {
                public void run() {
                    HttpUtilRes httpUtilRes = null;
                    try {
                        httpUtilRes = httpUtil.send(AppPrefs.getCommonUrl(getApplicationContext()) + "/v1/get-diddoc", getDidDoc, MessageMode.PLAIN.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        String data = "";
                        if (httpUtilRes.getHeader() == MessageMode.ENCRYPTED.getMsg()) {
                            data = MessageProcessor.getDecrypted(res);
                        } else {
                            data = res;
                        }

                        GetDidDocRes getDidDocRes = new Gson().fromJson(data, GetDidDocRes.class);
                        String stringServerDIDs = new String(MultibaseEnum.decode(getDidDocRes.getData().getDiddoc()));
                        DIDDocument serverDIDs = new DIDDocument();
                        serverDIDs.fromJson(stringServerDIDs);

                        messageProcessor.verifyAuth(serverDIDs, requestDidauthRes, keyManager);

                        closeProgressBar();
                        if (requestDidauthRes.getStatus().equals(Common.SUCCESS)) {
                            showConfirmDialog("성공", "DID Auth 검증 요청 성공");
                        }
                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "DID Auth 검증 요청 실패\n서버에러 : " + e.getErrorMsg());
                    } catch (ODIException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                    } catch (Exception e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                    }
                }
            }.start();
        } catch (NullPointerException e) {
            closeProgressBar();
            showConfirmDialog("실패", "에러 : " + e.getMessage());
        } catch (Exception e) {
            closeProgressBar();
            showConfirmDialog("실패", "에러 : " + e.getMessage());
        }
    }


    ////////////////////////////////////////////////////// Dialog //////////////////////////////////////////////////////
    public void showConfirmDialog(String title, String message){
        DIDAuthActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }

    public void showProgressBar() {
        DIDAuthActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.showDialog();
            }
        });
    }

    public void closeProgressBar() {
        DIDAuthActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.closeDialog();
            }
        });
    }

    public void showPinDialog(String title, String message, String hint, ProposeDidauthRes proposeDidauthRes) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);

        EditText et = new EditText(this);
        et.setHint(hint);
        et.setInputType(InputType.TYPE_CLASS_NUMBER);
        builder.setView(et);

        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                String pin = et.getText().toString();
                showProgressBar();

                try {
                    if(pin == null || pin.equals("")){
                        requestDidAuth(proposeDidauthRes, "1234");
                        Toast.makeText(getApplicationContext(), "PIN을 입력하지 않아 1234로 설정됩니다", Toast.LENGTH_SHORT).show();
                    }else {
                        requestDidAuth(proposeDidauthRes, pin);
                    }
                } catch (NullPointerException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "에러 : " + e.getMessage());
                } catch (Exception e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        });
        androidx.appcompat.app.AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }


}

