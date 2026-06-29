package com.raoncorp.odi.demo.activity.vc;

import android.app.AlertDialog;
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
import com.raoncorp.odi.demo.activity.MainActivity;
import com.raoncorp.odi.demo.activity.kyc.KycWebViewActivity;
import com.raoncorp.odi.demo.activity.vp.QRScanner;
import com.raoncorp.odi.demo.config.Codes;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.dialog.ProgressBar;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.http.HttpUtil;
import com.raoncorp.odi.demo.http.HttpUtilException;
import com.raoncorp.odi.demo.http.HttpUtilRes;
import com.raoncorp.odi.demo.message.MessageProcessor;
import com.raoncorp.odi.demo.message.VCIssueMessageProcessor;
import com.raoncorp.odi.demo.models.IvcScanModel;
import com.raoncorp.odi.demo.models.ProposeIvcResponseRes;
import com.raoncorp.odi.demo.models.info.CommandInfo;
import com.raoncorp.odi.demo.models.info.EncryptionInfo;
import com.raoncorp.odi.demo.models.response.GetDidDocRes;
import com.raoncorp.odi.demo.models.response.ProposeDhRes;
import com.raoncorp.odi.demo.models.response.ProposeDidauthRes;
import com.raoncorp.odi.demo.models.response.ProposeIvcRes;
import com.raoncorp.odi.demo.models.response.QueryIvcRes;
import com.raoncorp.odi.demo.models.response.RequestDhRes;
import com.raoncorp.odi.demo.models.response.RequestDidauthRes;
import com.raoncorp.odi.demo.models.response.RequestIvcRes;
import com.raoncorp.odi.demo.models.response.RequestIvcResponseRes;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raoncorp.odi.demo.utils.SharedPreferenceManager;
import com.raonsecure.odi.sdk.message.constant.OdiMessageType;
import com.raonsecure.odi.sdk.message.constant.OdiProtocolType;
import com.raonsecure.odi.sdk.message.exception.OdiMessageSdkException;
import com.raonsecure.odi.sdk.message.model.attach.OdiCommand;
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
import com.raonsecure.odi.wallet.vcmanager.data.vc.VerifiableCredential;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class IssuerInitVCActivity extends AppCompatActivity {
    KeyManager<OmniObject> keyManager;
    DIDManager<OmniObject> didManager;
    VCManager<OmniObject> vcManager;
    HttpUtil httpUtil = HttpUtil.getInstance();
    CustomAlertDialog customAlertDialog;
    ProgressBar progressBar;
    String service_url;
    DIDDocument issuerDidDocument;
    VCIssueMessageProcessor vcIssueMessageProcessor = new VCIssueMessageProcessor();
    MessageProcessor messageProcessor = new MessageProcessor();
    String protoUrl;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vc_issuerinit);

        customAlertDialog = new CustomAlertDialog(this);
        progressBar = new ProgressBar(this);
        keyManager = new KeyManager<>(getApplicationContext().getFilesDir().getPath(), Common.KEYMANAGER_WALLET, getApplicationContext());
        didManager = new DIDManager<>(getApplicationContext().getFilesDir().getPath(), Common.DIDMANAGER_WALLET, getApplicationContext());
        vcManager = new VCManager<>(getApplicationContext().getFilesDir().getPath(), Common.VCMANAGER_WALLET, getApplicationContext());


        // Button - QR 스캔
        Button button_qr = findViewById(R.id.button_qr);
        button_qr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new IntentIntegrator(IssuerInitVCActivity.this).setDesiredBarcodeFormats(BarcodeFormat.QR_CODE.name()).setCaptureActivity(QRScanner.class).initiateScan();
            }
        });



        // Button - iVC 정보 조회 및 발급 거래 요청
        Button button_query_ivc = findViewById(R.id.button_query_ivc);
        button_query_ivc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showProgressBar();
                queryIvc();
            }
        });
    }



    // CallBack - QR 스캔 및 kyc 인증을 수행하면 타는 callback
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // KYC 인증 시 들어오는 콜백
        if (requestCode == Codes.KYC_RESULT) {
            if (resultCode == RESULT_OK) {
                showConfirmDialog("성공", "kyc 인증 성공");
                VCIssueMessageProcessor.kycTxId = data.getStringExtra("txid");

                try {
                    showProgressBar();
                    requestIvcResponse();
                } catch (ODIException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        } else {
            IntentResult result = IntentIntegrator.parseActivityResult(resultCode, data);
            if (result.getContents() == null || result.getContents().equals("")) {
                Toast.makeText(getApplicationContext(), "QR 코드 스캔에 실패했습니다. 다시 시도해주세요.", Toast.LENGTH_SHORT).show();
            } else {
                System.out.println("QR:" + result.getContents());
                IvcScanModel ivcScanModel = new Gson().fromJson(result.getContents(), IvcScanModel.class);
                if(!ivcScanModel.getType().equals(OdiMessageType.OFFER_IVC.getMessageType())){
                    showConfirmDialog("에러", "올바른 메시지 타입이 아닙니다.");
                } else{
                    VCIssueMessageProcessor.mTxId = ivcScanModel.getData().getParam().getVcTxId();
                    VCIssueMessageProcessor.mOfferId = ivcScanModel.getOfferId();
                    protoUrl = new String(MultibaseEnum.decode(ivcScanModel.getData().getProtoUrl()));
                    showConfirmDialog("성공", "QR 스캔 성공");
                }
            }
        }
    }



    ////////////////////////////////////////////////////// Protocol //////////////////////////////////////////////////////


    public void queryIvc(){
        try{
            String queryIvc = vcIssueMessageProcessor.queryIvc(null, OdiMessageType.QUERY_IVC_ISSUER_INIT);
            new Thread() {
                public void run() {
                    try {
                        HttpUtilRes httpUtilRes = httpUtil.send(protoUrl, queryIvc, MessageMode.PLAIN.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        QueryIvcRes queryIvcRes = new Gson().fromJson(res, QueryIvcRes.class);
                        VCIssueMessageProcessor.mTxId = queryIvcRes.getTxId();

                        String issuerDa = queryIvcRes.getSigner();

                        if(httpUtilRes.getHeader().equals(MessageMode.SIGNED.getMsg())) {  // 서버 응답 데이터에 proof(서명)가 포함된 모드. 클라이언트에서 서명 검증을 진행한다.
                            getDidDoc(issuerDa, queryIvcRes);
                        } else {
                            proposeIvc(queryIvcRes);
                        }

                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "iVC 정보 조회 및 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg() );
                    }
                }
            }.start();
        } catch (NullPointerException e) {
            closeProgressBar();
            showConfirmDialog("실패", e.getMessage());
        } catch (Exception e){
            closeProgressBar();
            showConfirmDialog("실패", e.getMessage());
        }
    }

    public void getDidDoc(String da, QueryIvcRes queryIvcRes){
        try {

            String getDidDoc = vcIssueMessageProcessor.getDidDoc(da);

            new Thread() {
                public void run() {
                    HttpUtilRes httpUtilRes = null;
                    try {
                        httpUtilRes = httpUtil.send(AppPrefs.getCommonUrl(getApplicationContext())+"/v1/get-diddoc", getDidDoc, MessageMode.PLAIN.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        String data = "";
                        if (httpUtilRes.getHeader() ==  MessageMode.ENCRYPTED.getMsg()) {
                            data = MessageProcessor.getDecrypted(res);
                        } else {
                            data = res;
                        }


                        GetDidDocRes getDidDocRes = new Gson().fromJson(data, GetDidDocRes.class);

                        String issuerDoc = new String(MultibaseEnum.decode(getDidDocRes.getData().getDiddoc()));
                        issuerDidDocument = new DIDDocument();
                        issuerDidDocument.fromJson(issuerDoc);

                        // 서명 검증
                        messageProcessor.verifyAuth(issuerDidDocument, queryIvcRes, keyManager);
                        proposeIvc(queryIvcRes);

                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "ivc 요청 실패\n서버에러 : " + e.getErrorMsg() );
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
            showConfirmDialog("실패", e.getMessage());
        } catch (Exception e){
            closeProgressBar();
            showConfirmDialog("실패", e.getMessage());
        }
    }

    public void proposeIvc(QueryIvcRes queryIvcRes){
        new Thread() {
            public void run() {
                try {
                    String proposeIvc = vcIssueMessageProcessor.proposeIvc(getApplicationContext(), queryIvcRes.getTxId());

                    protoUrl = protoUrl.replace("/v1/query-ivc", "");

                    HttpUtilRes httpUtilRes = httpUtil.send(protoUrl+"/v1/propose-ivc", proposeIvc, MessageMode.PLAIN.getMsg());
//                    HttpUtilRes httpUtilRes = httpUtil.send(protoUrl, proposeIvc, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    ProposeIvcRes proposeIvcRes = new Gson().fromJson(res, ProposeIvcRes.class);
                    // didauth 진행
                    if(proposeIvcRes.getCommand().getProtoId().equals(OdiProtocolType.DID_AUTH.getProtocolType())){
                        VCIssueMessageProcessor.mCommandId = proposeIvcRes.getCommand().getCmdId();
                        proposeDidAuth(proposeIvcRes);
                    }

                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "ivc 요청 실패\n서버에러 : " + e.getErrorMsg() );
                } catch (Exception e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        }.start();
    }

    public void proposeDidAuth(ProposeIvcRes proposeIvcRes){
        new Thread() {
            public void run() {
                try {
                    String proposeDidAuth = vcIssueMessageProcessor.proposeDidAuth(proposeIvcRes.getCommand().getCmdId());

                    HttpUtilRes  httpUtilRes = httpUtil.send(protoUrl+"/v1/propose-didauth", proposeDidAuth, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    ProposeDidauthRes proposeDidauthRes = new Gson().fromJson(res, ProposeDidauthRes.class);
                    closeProgressBar();
                    IssuerInitVCActivity.this.runOnUiThread(new Runnable() {
                        public void run() {
                            showPinDialog("Pin 입력", "설정한 pin을 입력해주세요", "1234", proposeDidauthRes);
                        }
                    });

                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "ivc 요청 실패\n서버에러 : " + e.getErrorMsg() );
                } catch (Exception e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        }.start();
    }

    public void requestDidauth(ProposeDidauthRes proposeDidauthRes, String pin) {
        // Message SDK - 서명을 위한 원문 데이터 생성
        try {
            String da  = didManager.getMainDA();

            OdiBaseRequest<RequestDidAuthRequest> request = vcIssueMessageProcessor.requestDidauth_source(proposeDidauthRes, da);
            String source = request.toJson();

            // OmniWallet SDk - PIN 키로 위 원문을 서명하여 서명 데이터 생성
            List<RawSignKeyInfo> list = new ArrayList<>();
            RawSignKeyInfo pinKey = new RawSignKeyInfo(Common.KEY_ID_PIN, Sha256.from(pin.getBytes()).getBytes());
            list.add(pinKey);
            List<SignatureInfo> proof = keyManager.sign(source.getBytes(), list);

            // Message SDK - 서명 데이터를 포함하여 request-didauth request data 생성
            String requestDidauth = vcIssueMessageProcessor.requestDidAuth(request, proposeDidauthRes, proof.get(0), da);
            System.out.println(requestDidauth);

            new Thread() {
                public void run() {
                    try {
                        HttpUtilRes  httpUtilRes = httpUtil.send(protoUrl+"/v1/request-didauth", requestDidauth, MessageMode.PLAIN.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        RequestDidauthRes requestDidauthRes = new Gson().fromJson(res, RequestDidauthRes.class);
                        if(requestDidauthRes.getStatus().equals(Common.SUCCESS)){
                            proposeIvcResponse(MessageMode.PLAIN, null);
                        } else{
                            showConfirmDialog("실패", "didauth 요청 실패\n서버에러 : " + requestDidauthRes.getStatus());
                        }

                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "iVC 정보 조회 및 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg() );
                    } catch (ODIException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                    }
                }
            }.start();
        } catch (NullPointerException e) {
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        } catch (Exception e) {
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        }

    }

    public void proposeIvcResponse(MessageMode messageMode, String dhId) throws ODIException {
        new Thread() {
            public void run() {
                try {
                    String proposeIvcResponse = vcIssueMessageProcessor.proposeIvcResponse(dhId);

                    HttpUtilRes  httpUtilRes = httpUtil.send(protoUrl+"/v1/propose-ivc/response", proposeIvcResponse, messageMode.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    JSONObject jsonObject = new JSONObject(res);

                    if (!jsonObject.has("status")) {
                        String decodePlainData = MessageProcessor.getDecrypted(res);

                        ProposeIvcResponseRes resData = new Gson().fromJson(new String(decodePlainData), ProposeIvcResponseRes.class);
                        if (resData != null) {
                            requestIvc();
                        } else {
                            closeProgressBar();
                            showConfirmDialog("실패", "iVC 정보 조회 및 발급 거래 요청 실패");
                        }
                    } else {
                        ProposeIvcResponseRes data = new Gson().fromJson(res, ProposeIvcResponseRes.class);

                        VCIssueMessageProcessor.mCommandId = data.getCommand().getCmdId();
                        if(data.getCommand().getProtoId().equals(OdiProtocolType.DH_ECIES.getProtocolType())){
                            proposeDhRequest(VCIssueMessageProcessor.mTxId, data.getCommand());
                        }
                    }
                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "iVC 정보 조회 및 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg() );
                } catch (JSONException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "droposeIvcResponse 요청 실패\nJSONException : " + e.getMessage() );
                } catch (ODIException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        }.start();
    }

    public void proposeDhRequest(String txId, OdiCommand command){
        CommandInfo.txId = txId;
        CommandInfo.command = command;

        // protocol data : propose-dh

        new Thread() {
            public void run() {
                try {
                    String proposeDh = messageProcessor.proposeDh();

                    String protoUrl = new String(MultibaseEnum.decode(command.getProtoUrl()));
                    HttpUtilRes httpUtilRes = httpUtil.send(protoUrl, proposeDh, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    ProposeDhRes proposeDhRes = new Gson().fromJson(res, ProposeDhRes.class);
                    String requestDhProtoUrl = protoUrl.replace("propose-dh", "request-dh");

                    requestDh(proposeDhRes, requestDhProtoUrl);
                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "iVC 정보 조회 및 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg() );
                } catch (ODIException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getErrMsg());
                } catch (OdiMessageSdkException e){
                    closeProgressBar();
                    showConfirmDialog("실패", "메시지 sdk 에러 : " + e.getMessage());
                }
            }
        }.start();
    }

    public void requestDh(ProposeDhRes proposeDhRes, String requestDhProtoUrl) throws ODIException {
        new Thread() {
            public void run() {
                try {
                    String requestDh = messageProcessor.requestDhRequest(proposeDhRes);

                    HttpUtilRes httpUtilRes = httpUtil.send(requestDhProtoUrl, requestDh, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    RequestDhRes requestDhRes = new Gson().fromJson(res, RequestDhRes.class);
                    EncryptionInfo.dhId = requestDhRes.getData().getDhId();
                    proposeIvcResponse(MessageMode.ENCRYPTED, requestDhRes.getData().getDhId());


                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "iVC 정보 조회 및 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg() );
                } catch (ODIException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        }.start();
    }

    public void requestIvc() throws ODIException {
        new Thread() {
            public void run() {
                try {
                    String requestIvc = vcIssueMessageProcessor.requestIvc();

                    HttpUtilRes httpUtilRes = httpUtil.send(protoUrl + "/v1/request-ivc", requestIvc, MessageMode.ENCRYPTED.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    String data = "";
                    if (httpUtilRes.getHeader().equals(MessageMode.ENCRYPTED.getMsg())) {
                        data = MessageProcessor.getDecrypted(res);
                    } else {
                        data = res;
                    }


                    RequestIvcRes requestIvcRes = new Gson().fromJson(data, RequestIvcRes.class);
                    if(requestIvcRes.getStatus().equals(Common.SUCCESS)){
                        RequestIvcResponseRes requestIvcResponseRes = new Gson().fromJson(data, RequestIvcResponseRes.class);

                        vcManager.addCredential(requestIvcResponseRes.getData().getVc(), issuerDidDocument);

                        String vcJson = new String(MultibaseEnum.decode(requestIvcResponseRes.getData().getVc()));

                        // vcId 별 category 정보를 SharedPreference에 저장
                        VerifiableCredential vc = new VerifiableCredential();
                        vc.fromJson(vcJson);
                        SharedPreferenceManager.setString(getApplicationContext(), vc.getId(), requestIvcResponseRes.getData().getCategoryId());

                        showConfirmAndGoToMainActivity("성공", "iVC 발급 및 저장 성공\n\n");

                        closeProgressBar();

                    } else {
                        VCIssueMessageProcessor.mCommandId = requestIvcRes.getCommand().getCmdId();

                        String protoUrl = new String(MultibaseEnum.decode(requestIvcRes.getCommand().getProtoUrl()));
                        String param = "kycTxId=" + requestIvcRes.getCommand().getParam().getKycTxId() + "&appId=" + AppPrefs.getAppId(getApplicationContext());

                        Intent intent = new Intent(getApplicationContext(), KycWebViewActivity.class);
                        intent.putExtra("url", protoUrl);
                        intent.putExtra("param", param);
                        startActivityForResult(intent, Codes.KYC_RESULT);
                    }

                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "iVC 정보 조회 및 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg() );
                } catch (ODIException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                } catch (Exception e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        }.start();
    }

    public void requestIvcResponse() throws ODIException {
        new Thread() {
            public void run() {
                try {
                    String requestIvcResponse = vcIssueMessageProcessor.requestIvcResponse();

                    HttpUtilRes httpUtilRes = httpUtil.send(protoUrl + "/v1/request-ivc/response", requestIvcResponse, MessageMode.ENCRYPTED.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    String data = "";
                    if (httpUtilRes.getHeader().equals(MessageMode.ENCRYPTED.getMsg())) {
                        data = MessageProcessor.getDecrypted(res);
                    } else {
                        data = res;
                    }

                    RequestIvcResponseRes requestIvcResponseRes = new Gson().fromJson(data, RequestIvcResponseRes.class);

                    vcManager.addCredential(requestIvcResponseRes.getData().getVc(), issuerDidDocument);

                    String vcJson = new String(MultibaseEnum.decode(requestIvcResponseRes.getData().getVc()));

                    // vcId 별 category 정보를 SharedPreference에 저장
                    VerifiableCredential vc = new VerifiableCredential();
                    vc.fromJson(vcJson);
                    SharedPreferenceManager.setString(getApplicationContext(), vc.getId(), requestIvcResponseRes.getData().getCategoryId());

                    showConfirmAndGoToMainActivity("성공", "iVC 발급 및 저장 성공\n\n");


                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "iVC 정보 조회 및 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg() );
                } catch (ODIException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                } catch (Exception e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        }.start();
    }


    ////////////////////////////////////////////////////// Dialog //////////////////////////////////////////////////////
    /*
     * PIN 키로 서명하기 위해 PIN을 입력받는다.
     */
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
                    if (pin == null || pin.equals("")) {
                        Toast.makeText(getApplicationContext(), "PIN을 입력하지 않아 1234로 설정됩니다", Toast.LENGTH_SHORT).show();
                        requestDidauth(proposeDidauthRes, "1234");
                    } else {
                        requestDidauth(proposeDidauthRes, pin);
                    }
                } catch (NullPointerException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                } catch (Exception e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }

            }
        });

        androidx.appcompat.app.AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }


    public void showConfirmDialog(String title, String message){
        IssuerInitVCActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }

    public void showConfirmAndGoToMainActivity(String title, String message){
        IssuerInitVCActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(IssuerInitVCActivity.this);
                builder.setTitle(title);
                builder.setMessage(message);


                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();

                        Intent intent = new Intent(IssuerInitVCActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);//액티비티 스택제거
                        startActivity(intent);
                    }
                });


                AlertDialog alertDialog = builder.create();
                alertDialog.show();
            }
        });
    }

    public void showProgressBar() {
        IssuerInitVCActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.showDialog();
            }
        });
    }

    public void closeProgressBar() {
        IssuerInitVCActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.closeDialog();
            }
        });
    }

}
