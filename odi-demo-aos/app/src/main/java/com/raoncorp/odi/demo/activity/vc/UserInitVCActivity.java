package com.raoncorp.odi.demo.activity.vc;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.activity.MainActivity;
import com.raoncorp.odi.demo.activity.kyc.KycWebViewActivity;
import com.raoncorp.odi.demo.adapter.CustomListAdapter;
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
import com.raoncorp.odi.demo.models.ProposeIvcResponseRes;
import com.raoncorp.odi.demo.models.TenantSchemeModel;
import com.raoncorp.odi.demo.models.VcSchemeIssuerModel;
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
import com.raoncorp.odi.demo.models.response.ServiceUrlRes;
import com.raoncorp.odi.demo.models.response.VcSchemeIssuerRes;
import com.raoncorp.odi.demo.models.response.VcTenantSchemeRes;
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

public class UserInitVCActivity extends AppCompatActivity {
    KeyManager<OmniObject> keyManager;
    DIDManager<OmniObject> didManager;
    VCManager<OmniObject> vcManager;
    HttpUtil httpUtil = HttpUtil.getInstance();
    CustomAlertDialog customAlertDialog;
    ProgressBar progressBar;
    String infoItem = "";
    TextView textview_issuers, textView_schemas;
    List<VcSchemeIssuerModel> vcSchemeIssuerModelList;
    List<TenantSchemeModel> tenantSchemeModelList;
    int index_selected_issuer = 0, index_selected_schema = 0;
    String selected_schema;
    String service_url;
    DIDDocument issuerDidDocument;
    VCIssueMessageProcessor vcIssueMessageProcessor = new VCIssueMessageProcessor();
    MessageProcessor messageProcessor = new MessageProcessor();

    public enum INFO_TYPE {
        ISSUERS(0), SCHEMAS(1);

        private int value;
        private INFO_TYPE(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        public static INFO_TYPE fromValue(int value) {
            for (INFO_TYPE INFOType : values()) {
                if (INFOType.getValue() == value) {
                    return INFOType;
                }
            }
            return null;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vc_userinit);

        customAlertDialog = new CustomAlertDialog(this);
        progressBar = new ProgressBar(this);
        keyManager = new KeyManager<>(getApplicationContext().getFilesDir().getPath(), Common.KEYMANAGER_WALLET, getApplicationContext());
        didManager = new DIDManager<>(getApplicationContext().getFilesDir().getPath(), Common.DIDMANAGER_WALLET, getApplicationContext());
        vcManager = new VCManager<>(getApplicationContext().getFilesDir().getPath(), Common.VCMANAGER_WALLET, getApplicationContext());

        textview_issuers = findViewById(R.id.textview_issuers);
        textView_schemas = findViewById(R.id.textview_schemas);


        // Button - Issuer 정보 조회
        Button button_issuers = findViewById(R.id.button_issuers);
        button_issuers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                issuers();
            }
        });

        // Button - Schema 정보 조회
        Button button_schemas = findViewById(R.id.button_schemas);
        button_schemas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                schemas();
            }
        });


        // Button - iVC 정보 조회 및 발급 거래 요청
        Button button_query_ivc = findViewById(R.id.button_query_ivc);
        button_query_ivc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (tenantSchemeModelList == null) {
                    showConfirmDialog("실패", "조회된 Schema가 없습니다.");
                } else if (service_url == null) {
                    showConfirmDialog("실패", "조회된 Service-url이 없습니다.");
                } else {
                    showProgressBar();
                    queryIvc();
                }
            }
        });
    }


    // CallBack - kyc 인증을 수행하면 타는 callback
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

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
        }
    }



    ////////////////////////////////////////////////////// Protocol //////////////////////////////////////////////////////

    // 비표준프로토콜
    public void issuers(){
        new Thread() {
            public void run() {
                try {
                    String res = httpUtil.getJson(AppPrefs.getHostUrl(getApplicationContext()) + "/service/vc/schema/issuers");
                    System.out.println(res);


                    VcSchemeIssuerRes vcSchemeIssuerRes = new Gson().fromJson(res, VcSchemeIssuerRes.class);
                    vcSchemeIssuerModelList = vcSchemeIssuerRes.getData().getIssuerList();

                    if(vcSchemeIssuerModelList != null){
                        List<String> tenantNameList = new ArrayList<>();
                        for(int i=0; i<vcSchemeIssuerModelList.size(); i++){
                            tenantNameList.add(vcSchemeIssuerModelList.get(i).getTenantName());
                        }
                        showItemSelectDialog(tenantNameList, INFO_TYPE.ISSUERS);
                    }

                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "Issuer 정보 조회 실패\n서버에러 : " + e.getErrorMsg() );
                }
            }
        }.start();
    }

    // 비표준프로토콜
    public void schemas(){
        new Thread() {
            public void run() {
                if(vcSchemeIssuerModelList != null){
                    try {
                        showProgressBar();
                        String res = httpUtil.getJson(AppPrefs.getHostUrl(getApplicationContext())+ "/service/vc/tenant/" + vcSchemeIssuerModelList.get(index_selected_issuer).getTenantIdentifier() + "/schemas");
                        System.out.println(res);

                        VcTenantSchemeRes vcTenantSchemeRes = new Gson().fromJson(res, VcTenantSchemeRes.class);
                        tenantSchemeModelList = vcTenantSchemeRes.getData().getSchemaList();

                        if(tenantSchemeModelList != null){
                            closeProgressBar();
                            List<String> schemaNameList = new ArrayList<>();
                            for(int i=0; i<tenantSchemeModelList.size(); i++){
                                schemaNameList.add(tenantSchemeModelList.get(i).getSchemaName());
                            }
                            showItemSelectDialog(schemaNameList, INFO_TYPE.SCHEMAS);
                        }

                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "Schema 정보 조회 실패\n서버에러 : " + e.getErrorMsg() );
                    }
                } else {
                    closeProgressBar();
                    showConfirmDialog("실패", "조회된 Issuer 정보가 없습니다.");
                }
            }
        }.start();
    }

    public void queryIvc(){
        new Thread() {
            public void run() {
                try {
                    String queryIvc = vcIssueMessageProcessor.queryIvc(tenantSchemeModelList.get(index_selected_schema).getSchemaIdentifier(), OdiMessageType.QUERY_IVC_USER_INIT);

                    HttpUtilRes httpUtilRes = httpUtil.send(service_url+"/v1/query-ivc", queryIvc, MessageMode.PLAIN.getMsg());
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
    }

    public void getDidDoc(String da, QueryIvcRes queryIvcRes){
        new Thread() {
            public void run() {
                HttpUtilRes httpUtilRes = null;
                try {
                    String getDidDoc = vcIssueMessageProcessor.getDidDoc(da);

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
    }

    public void proposeIvc(QueryIvcRes queryIvcRes){
        new Thread() {
            public void run() {
                try {
                    String proposeIvc = vcIssueMessageProcessor.proposeIvc(getApplicationContext(), queryIvcRes.getTxId());

                    HttpUtilRes httpUtilRes = httpUtil.send(service_url+"/v1/propose-ivc", proposeIvc, MessageMode.PLAIN.getMsg());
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
                }
            }
        }.start();
    }

    public void proposeDidAuth(ProposeIvcRes proposeIvcRes){
        new Thread() {
            public void run() {
                try {
                    String proposeDidAuth = vcIssueMessageProcessor.proposeDidAuth(proposeIvcRes.getCommand().getCmdId());

                    HttpUtilRes  httpUtilRes = httpUtil.send(service_url+"/v1/propose-didauth", proposeDidAuth, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    ProposeDidauthRes proposeDidauthRes = new Gson().fromJson(res, ProposeDidauthRes.class);
                    closeProgressBar();
                    UserInitVCActivity.this.runOnUiThread(new Runnable() {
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

    public void requestDidauth(ProposeDidauthRes proposeDidauthRes, String pin)  {
        try {
            // Message SDK - 서명을 위한 원문 데이터 생성
            String da = didManager.getMainDA();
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
                        HttpUtilRes  httpUtilRes = httpUtil.send(service_url+"/v1/request-didauth", requestDidauth, MessageMode.PLAIN.getMsg());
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
        } catch(Exception e){
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        }
    }

    public void proposeIvcResponse(MessageMode messageMode, String dhId) throws ODIException {
        new Thread() {
            public void run() {
                try {
                    String proposeIvcResponse = vcIssueMessageProcessor.proposeIvcResponse(dhId);

                    HttpUtilRes  httpUtilRes = httpUtil.send(service_url+"/v1/propose-ivc/response", proposeIvcResponse, messageMode.getMsg());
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

        new Thread() {
            public void run() {
                try {
                    // protocol data : propose-dh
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

                    HttpUtilRes httpUtilRes = httpUtil.send(service_url + "/v1/request-ivc", requestIvc, MessageMode.ENCRYPTED.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    String data = "";
                    if (httpUtilRes.getHeader().equals(MessageMode.ENCRYPTED.getMsg())) {
                        data = MessageProcessor.getDecrypted(res);
                    } else {
                        data = res;
                    }


                    RequestIvcRes requestIvcRes = new Gson().fromJson(data, RequestIvcRes.class);
                    VCIssueMessageProcessor.mCommandId = requestIvcRes.getCommand().getCmdId();

                    String protoUrl = new String(MultibaseEnum.decode(requestIvcRes.getCommand().getProtoUrl()));
                    String param = "kycTxId=" + requestIvcRes.getCommand().getParam().getKycTxId() + "&appId=" + AppPrefs.getAppId(getApplicationContext());

                    Intent intent = new Intent(getApplicationContext(), KycWebViewActivity.class);
                    intent.putExtra("url", protoUrl);
                    intent.putExtra("param", param);
                    startActivityForResult(intent, Codes.KYC_RESULT);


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

    public void requestIvcResponse() throws ODIException {
        new Thread() {
            public void run() {
                try {
                    String requestIvcResponse = vcIssueMessageProcessor.requestIvcResponse();

                    HttpUtilRes httpUtilRes = httpUtil.send(service_url + "/v1/request-ivc/response", requestIvcResponse, MessageMode.ENCRYPTED.getMsg());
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

    /*
     * Issuer/Schema 정보 리스트를 조회한 후 리스트 항목 중 사용자가 원하는 항목을 선택할 수 있는 Dialog
     */
    private void showItemSelectDialog(List<String> itemList, INFO_TYPE infoType){
        UserInitVCActivity.this.runOnUiThread(new Runnable() {
            public void run() {

                AlertDialog.Builder builder = new AlertDialog.Builder(UserInitVCActivity.this);
                LayoutInflater inflater = getLayoutInflater();
                View view = inflater.inflate(R.layout.alert_list, null);
                builder.setView(view);

                final ListView listview = (ListView)view.findViewById(R.id.listview_alterdialog_list);
                final TextView textview_title = (TextView)view.findViewById(R.id.textview_title);
                final TextView textview_subtitle = (TextView)view.findViewById(R.id.textview_subtitle);

                if(infoType == INFO_TYPE.SCHEMAS){
                    textview_title.setText("Schema 정보 조회 성공");
                    textview_subtitle.setText("발급 요청할 Schema를 선택하세요.");
                }

                final AlertDialog dialog = builder.create();

                final CustomListAdapter customListAdapter = new CustomListAdapter();

                if(itemList != null && itemList.size()!=0) {
                    for (int i = 0; i< itemList.size(); i++){
                        String tenantName = itemList.get(i);
                        customListAdapter.addItem(tenantName);
                    }
                    listview.setAdapter(customListAdapter);
                }

                listview.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        infoItem = itemList.get(position);

                        switch (infoType) {
                            case ISSUERS:
                                textview_title.setText("Issuer 정보 조회 성공");
                                textview_subtitle.setText("발급 요청할 Issuer를 선택하세요.");
                                textview_issuers.setText(infoItem);
                                textview_issuers.setTextColor(Color.RED);
                                index_selected_issuer = position;
                                new Thread() {
                                    public void run() {
                                        String res = null;
                                        try {
                                            String tenantIdentifier = vcSchemeIssuerModelList.get(position).getTenantIdentifier();
                                            res = httpUtil.getJson(AppPrefs.getHostUrl(getApplicationContext()) + "/service/das/tenant/" + tenantIdentifier + "/service-url");
                                            System.out.println(res);

                                            ServiceUrlRes serviceUrlRes = new Gson().fromJson(res, ServiceUrlRes.class);
                                            service_url = serviceUrlRes.getData().getServiceUrl();

                                            showConfirmDialog("성공", "Issuer 정보 조회 성공");

                                        } catch (HttpUtilException e) {
                                            showConfirmDialog("실패", "service-url 정보 조회 실패\n서버에러 : " + e.getErrorMsg() );
                                        }
                                    }
                                }.start();
                                break;
                            case SCHEMAS:
                                textview_title.setText("Schema 정보 조회 성공");
                                textview_subtitle.setText("아래에서 발급받을 증명서를 선택하세요.");
                                textView_schemas.setText(infoItem);
                                textView_schemas.setTextColor(Color.RED);
                                selected_schema = infoItem;
                                index_selected_schema = position;
                                break;
                            default:
                                break;
                        }

                        dialog.dismiss();
                    }
                });

                dialog.setCancelable(true);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.show();
            }
        });
    }

    public void showConfirmDialog(String title, String message){
        UserInitVCActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }

    public void showConfirmAndGoToMainActivity(String title, String message){
        UserInitVCActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(UserInitVCActivity.this);
                builder.setTitle(title);
                builder.setMessage(message);


                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();

                        Intent intent = new Intent(UserInitVCActivity.this, MainActivity.class);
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
        UserInitVCActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.showDialog();
            }
        });
    }

    public void closeProgressBar() {
        UserInitVCActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.closeDialog();
            }
        });
    }


}
