package com.raoncorp.odi.demo.activity.did;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.activity.kyc.KycWebViewActivity;
import com.raoncorp.odi.demo.config.Codes;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.dialog.DIDBottomDialog;
import com.raoncorp.odi.demo.dialog.ProgressBar;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.http.HttpUtil;
import com.raoncorp.odi.demo.http.HttpUtilException;
import com.raoncorp.odi.demo.http.HttpUtilRes;
import com.raoncorp.odi.demo.message.MessageProcessor;
import com.raoncorp.odi.demo.message.DIDRegMessageProcessor;
import com.raoncorp.odi.demo.models.info.CommandInfo;
import com.raoncorp.odi.demo.models.info.EncryptionInfo;
import com.raoncorp.odi.demo.models.response.ProposeDhRes;
import com.raoncorp.odi.demo.models.response.ProposeDidRes;
import com.raoncorp.odi.demo.models.response.ProposeDidResponseRes;
import com.raoncorp.odi.demo.models.response.RequestDhRes;
import com.raoncorp.odi.demo.models.response.RequestDidRes;
import com.raoncorp.odi.demo.models.response.RequestDidResponseRes;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raoncorp.odi.demo.utils.PrettyJson;
import com.raonsecure.odi.sdk.message.constant.OdiProtocolType;
import com.raonsecure.odi.sdk.message.exception.OdiMessageSdkException;
import com.raonsecure.odi.sdk.message.model.attach.OdiCommand;
import com.raonsecure.odi.sdk.message.model.attach.OdiSelectTable;
import com.raonsecure.odi.wallet.exception.ODIException;
import com.raonsecure.odi.wallet.multibase.MultibaseEnum;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DIDActivity extends AppCompatActivity {

    HttpUtil httpUtil = HttpUtil.getInstance();
    DIDRegMessageProcessor didRegMessageProcessor = new DIDRegMessageProcessor();
    MessageProcessor messageProcessor = new MessageProcessor();
    ProgressBar progressBar;
    String txid;
    CustomAlertDialog customAlertDialog;
    OdiSelectTable odiSelectTable;
    RequestDidResponseRes requestDidResponseRes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_did);


        progressBar = new ProgressBar(this);
        customAlertDialog = new CustomAlertDialog(this);


        // Button - DID 발급 거래 요청
        Button button_propose = findViewById(R.id.button_propose);
        button_propose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                proposeDid();
            }
        });


        // Button - DID 등록 시작 요청 버튼
        Button button_request = findViewById(R.id.button_request);
        button_request.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestDid();
            }
        });


        // Button - DID 등록 시작 버튼
        Button button_request_start = findViewById(R.id.button_request_start);
        button_request_start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (requestDidResponseRes != null) {
                    // 1. 최초 등록
                    if (requestDidResponseRes.getData().getHolderDa() == null) {
                        // 최초 등록 화면으로 이동
                        Intent intent = new Intent(getApplicationContext(), DIDRegActivity.class);
                        startActivity(intent);
                    } else {
                        // 2. 최초 등록이 아닌 이미 등록된 DID가 있는 경우, 기존 DID 를 사용할 것인지 새로운 DID를 사용할 할 것인지 선택하는 팝업을 노출한다.
                        DIDBottomDialog bottomSheetDialog = new DIDBottomDialog(requestDidResponseRes.getData().getHolderDa());
                        bottomSheetDialog.show(getSupportFragmentManager(), "myBottomSheetDialog");
                    }
                } else {
                    showConfirmDialog("알림", "\"DID 등록 시작 요청\"이 정상적으로 진행되지 않았습니다.");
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
                if(data.getStringExtra("txid") != null) {
                    DIDRegMessageProcessor.kycTxId = data.getStringExtra("txid");
                    showProgressBar();
                    requestDidResponse();
                } else if(data.getStringExtra("message") != null) {
                    try {
                        String message = data.getStringExtra("message");
                        JSONObject jsonObject = new JSONObject(message);
                        DIDRegMessageProcessor.kycTxId = jsonObject.getString("kycTxId");
                        if(jsonObject.getString("provider").equals("GOOGLE")) {
                            showConfirmDialog("안내", "OAuth KYC 인증 성공.\nOAuth 정보 : \n" + PrettyJson.toPrettyFormat(message), new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    showProgressBar();
                                    requestDidResponse();
                                }
                            });
                        }
                        if(jsonObject.getString("provider").equals("SELF")){
                            showConfirmDialog("안내", "OAuth - 직접 입력으로 시작하기 선택함.\n데모앱이므로 사용자 정보 직접 입력을 스킵합니다.", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    showProgressBar();
                                    try {
                                        String baseUrl = jsonObject.getString("baseUrl");
                                        presentKyc(baseUrl);
                                    } catch (JSONException e) {
                                        showConfirmDialog("안내", "KYC 인증 실패 (JSONException)" + e.getMessage());
                                    }
                                }
                            });
                        }
                    } catch (JSONException e) {
                        showConfirmDialog("안내", "KYC 인증 실패 (JSONException)" + e.getMessage());
                    }
                }
            }
        }
    }

    ////////////////////////////////////////////////////// Protocol //////////////////////////////////////////////////////
    public void proposeDid() {
        // protocol data : propose-did
        String proposeDid = didRegMessageProcessor.proposeDid(getApplicationContext());

        System.out.println("propsoseDid : " + proposeDid);
        new Thread() {
            public void run() {
                try {
                    showProgressBar();


                    HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getHostUrl(getApplicationContext()) + "/service/v1/propose-did", proposeDid, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    ProposeDidRes proposeDidRes = new Gson().fromJson(res, ProposeDidRes.class);

                    DIDRegMessageProcessor.mTxId = proposeDidRes.getTxId();
                    DIDRegMessageProcessor.mCommandId = proposeDidRes.getCommand().getCmdId();


                    // propose-dh 수행
                    if (proposeDidRes.getCommand().getProtoId().equals(OdiProtocolType.DH_ECIES.getProtocolType())) {
                        proposeDh(proposeDidRes.getTxId(), proposeDidRes.getCommand());
                    }


                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "DID 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg());
                }
            }
        }.start();
    }

    public void proposeDh(String txId, OdiCommand command) {
        CommandInfo.txId = txId;
        CommandInfo.command = command;

        // protocol data : propose-dh
        String proposeDh = messageProcessor.proposeDh();

        new Thread() {
            public void run() {
                try {
                    String protoUrl = new String(MultibaseEnum.decode(command.getProtoUrl()));
                    HttpUtilRes httpUtilRes = httpUtil.send(protoUrl, proposeDh, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    ProposeDhRes proposeDhRes = new Gson().fromJson(res, ProposeDhRes.class);

                    String requestDhProtoUrl = protoUrl.replace("propose-dh", "request-dh");

                    requestDh(proposeDhRes, requestDhProtoUrl);

                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "DID 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg());
                } catch (OdiMessageSdkException e) {
                    showConfirmDialog("실패", "메시지 sdk 에러 : " + e.getMessage());
                }
            }
        }.start();
    }


    public void requestDh(ProposeDhRes proposeDhRes, String requestDhProtoUrl) {
        try {
            String requestDh = messageProcessor.requestDhRequest(proposeDhRes);

            new Thread() {
                public void run() {
                    try {
                        HttpUtilRes httpUtilRes = httpUtil.send(requestDhProtoUrl, requestDh, MessageMode.PLAIN.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        RequestDhRes requestDhRes = new Gson().fromJson(res, RequestDhRes.class);

                        proposeDidResponse(requestDhRes);

                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "DID 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg());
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

    public void proposeDidResponse(RequestDhRes requestDhRes) {
        try {
            // protocol data : propose-did-response
            String proposeDidResponse = didRegMessageProcessor.proposeDidResponse(requestDhRes);

            new Thread() {
                public void run() {
                    try {
                        String resultMsg = httpUtil.send(AppPrefs.getHostUrl(getApplicationContext()) + "/service/v1/propose-did/response", proposeDidResponse, MessageMode.PLAIN.getMsg()).getResponse();
                        System.out.println(resultMsg);


                        ProposeDidResponseRes proposeDidResponseRes = new Gson().fromJson(resultMsg, ProposeDidResponseRes.class);
                        EncryptionInfo.dhId = proposeDidResponseRes.getDhId();

                        closeProgressBar();
                        showConfirmDialog("성공", "DID 발급 거래 요청 성공");

                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "DID 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg());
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

    public void requestDid() {
        new Thread() {
            public void run() {
                try {
                    showProgressBar();
                    // protocol data : requiest-did
                    String requestDid = didRegMessageProcessor.requestDid();

                    HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getHostUrl(getApplicationContext()) + "/service/v2/request-did", requestDid, MessageMode.ENCRYPTED.getMsg());
                    String res = httpUtilRes.getResponse();
                    String header = httpUtilRes.getHeader();
                    System.out.println(res);


                    RequestDidRes requestDidRes = didRegMessageProcessor.requestDidRes(res, header);

                    didRegMessageProcessor.mTxId = requestDidRes.getTxId();
                    didRegMessageProcessor.mCommandId = requestDidRes.getCommand().getCmdId();

                    closeProgressBar();
                    if (requestDidRes.getCommand().getProtoId().equals(OdiProtocolType.SELECT_KYC.getProtocolType())) {
                        if(!AppPrefs.getSkipKycDidRegister(getApplicationContext())) {
                            selectKycDialog(requestDidRes);
                        }else {
                            DIDActivity.this.odiSelectTable = null;
                            for (OdiSelectTable odiSelectTable : requestDidRes.getCommand().getParam().getSelectables()) {
                                if (odiSelectTable.getProtoId().equals(OdiProtocolType.KYC_OAUTH.getProtocolType())) {
                                    DIDActivity.this.odiSelectTable = odiSelectTable;
                                }
                            }
                            if(DIDActivity.this.odiSelectTable != null){
                                selectKyc(odiSelectTable.getProtoId(),requestDidRes.getCommand().getCmdId());
                            }else{
                                showConfirmDialog("실패", "DID 등록 시작 요청 실패\nKYC 스킵 불가 - DAS KYC 정책을 확인하세요");
                            }
                        }
                    } else {
                        if(!AppPrefs.getSkipKycDidRegister(getApplicationContext())) {
                            String protoUrl = new String(MultibaseEnum.decode(requestDidRes.getCommand().getProtoUrl()));
                            String param = "kycTxId=" + requestDidRes.getCommand().getParam().getKycTxId() + "&appId=" + AppPrefs.getAppId(getApplicationContext());

                            Intent intent = new Intent(getApplicationContext(), KycWebViewActivity.class);
                            intent.putExtra("url", protoUrl);
                            intent.putExtra("param", param);
                            startActivityForResult(intent, Codes.KYC_RESULT);
                        }else{
                            String protoUrl = new String(MultibaseEnum.decode(requestDidRes.getCommand().getProtoUrl()));
                            DIDRegMessageProcessor.kycTxId = requestDidRes.getCommand().getParam().getKycTxId();
                            String param = "kycTxId=" + requestDidRes.getCommand().getParam().getKycTxId() + "&appId=" + AppPrefs.getAppId(getApplicationContext());
                            requestKyc(protoUrl, param);
                        }
                    }

                } catch (ODIException e) {
                    showConfirmDialog("실패", "월렛 에러 : " + e.getErrorCode());
                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("실패", "DID 등록 시작 요청 실패\n서버에러 : " + e.getErrorMsg());
                } catch (OdiMessageSdkException e) {
                    showConfirmDialog("실패", "메시지 sdk 에러 : " + e.getMessage());
                }
            }
        }.start();
    }

    public void selectKyc(String protoId, String commandId) {
        try {
            // protocol data : propose-did-response
            String selectKyc = didRegMessageProcessor.selectKyc(protoId, commandId);

            new Thread() {
                public void run() {
                    try {
                        HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getHostUrl(getApplicationContext()) + "/service/v2/select-kyc", selectKyc, MessageMode.ENCRYPTED.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        String data = "";
                        if (httpUtilRes.getHeader().equals(MessageMode.ENCRYPTED.getMsg())) {
                            data = MessageProcessor.getDecrypted(res);
                        } else {
                            data = res;
                        }


                        JSONObject jsonObject = new JSONObject(data);

                        if (jsonObject.get("status").equals(Common.SUCCESS)) {
                            requestDidResponse();
                        }
                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "DID 발급 거래 요청 실패\n서버에러 : " + e.getErrorMsg());
                    } catch (ODIException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "에러 : " + e.getMessage());
                    } catch (JSONException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "에러 : " + e.getMessage());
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


    public void requestDidResponse() {
        try {
            // protocol data : request-did-response
            String requestDidResponse = didRegMessageProcessor.requestDidResponse();
            new Thread() {
                public void run() {

                    try {
                        HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getHostUrl(getApplicationContext()) + "/service/v2/request-did/response", requestDidResponse, MessageMode.ENCRYPTED.getMsg());
                        String res = httpUtilRes.getResponse();
                        String header = httpUtilRes.getHeader();
                        System.out.println(res);
                        System.out.println(header);

                        requestDidResponseRes = didRegMessageProcessor.requestDidResponseRes(res, header);


                        if (requestDidResponseRes != null) {
                            if (requestDidResponseRes.getStatus().equals(Common.COMMAND)) {
                                String protoId = requestDidResponseRes.getCommand().getProtoId();
                                DIDRegMessageProcessor.mCommandId = requestDidResponseRes.getCommand().getCmdId();


                                if (protoId.equals(OdiProtocolType.DH_ECIES.getProtocolType())) {
                                    // dh 진행
                                    RequestDidRes resData = new Gson().fromJson(res, RequestDidRes.class);
                                    proposeDh(resData.getTxId(), resData.getCommand());
                                } else {
                                    if(!AppPrefs.getSkipKycDidRegister(getApplicationContext())) {
                                        String protoUrl = new String(MultibaseEnum.decode(requestDidResponseRes.getCommand().getProtoUrl()));
                                        String param = "kycTxId=" + requestDidResponseRes.getCommand().getParam().getKycTxId() + "&appId=" + AppPrefs.getAppId(getApplicationContext());
                                        Intent intent = new Intent(getApplicationContext(), KycWebViewActivity.class);
                                        intent.putExtra("url", protoUrl);
                                        intent.putExtra("param", param);
                                        startActivityForResult(intent, Codes.KYC_RESULT);
                                    }else {
                                        String protoUrl = new String(MultibaseEnum.decode(requestDidResponseRes.getCommand().getProtoUrl()));
                                        DIDRegMessageProcessor.kycTxId = requestDidResponseRes.getCommand().getParam().getKycTxId();
                                        String param = "kycTxId=" + requestDidResponseRes.getCommand().getParam().getKycTxId() + "&appId=" + AppPrefs.getAppId(getApplicationContext());
                                        requestKyc(protoUrl, param);
                                    }
                                }

                            } else if (requestDidResponseRes.getStatus().equals(Common.SUCCESS)) {
                                closeProgressBar();
                                showConfirmDialog("성공", "DID 등록 시작 요청 성공");
                            }
                        }
                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "DID 등록 시작 실패\n서버에러 : " + e.getErrorMsg());
                    } catch (ODIException e) {
                        showConfirmDialog("실패", "월렛 에러 : " + e.getErrorCode());
                    } catch (OdiMessageSdkException e) {
                        showConfirmDialog("실패", "메시지 sdk 에러 : " + e.getMessage());
                    }
                }
            }.start();


        } catch (ODIException e) {
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getErrorCode());
        } catch (OdiMessageSdkException e) {
            closeProgressBar();
            showConfirmDialog("실패", "메시지 sdk 에러 : " + e.getMessage());
        }
    }

    private void presentKyc(String baseUrl) {
        new Thread() {
            public void run() {
                try {
                    String presentKyc = didRegMessageProcessor.presentKyc();
                    HttpUtilRes httpUtilRes = httpUtil.send(baseUrl + "/present-kyc", presentKyc, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();

                    JSONObject jsonObject = new JSONObject(res);
                    if (jsonObject.get("status").equals(Common.SUCCESS)) {
                        closeProgressBar();
                        requestDidResponse();
                    }
                } catch (ODIException | JSONException e) {
                    closeProgressBar();
                    showConfirmDialog("안내", "KYC 실패" + e.getMessage());
                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("안내", "KYC 실패" + e.getErrorMsg());
                }
            }
        }.start();
    }

    private void requestKyc(String protoUrl, String param) {
        new Thread() {
            public void run() {
                try {
                    HttpUtilRes httpUtilRes = httpUtil.sendUrlParam(protoUrl, param, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();

                    closeProgressBar();
                    String baseUrl = protoUrl.replace("/request-kyc","");
                    presentKyc(baseUrl);
                } catch (HttpUtilException e) {
                    closeProgressBar();
                    showConfirmDialog("안내", "KYC 실패" + e.getMessage());
                }
            }
        }.start();
    }
    ////////////////////////////////////////////////////// Dialog //////////////////////////////////////////////////////
    public void showConfirmDialog(String title, String message) {
        DIDActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }

    public void showConfirmDialog(String title, String message, DialogInterface.OnClickListener onClickListener) {
        DIDActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message, onClickListener);
            }
        });
    }

    public void showProgressBar() {
        DIDActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.showDialog();
            }
        });
    }

    public void closeProgressBar() {
        DIDActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.closeDialog();
            }
        });
    }

    public void selectKycDialog(RequestDidRes requestDidRes) {
        DIDActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                try {
                    List<OdiSelectTable> odiSelectTableList = requestDidRes.getCommand().getParam().getSelectables();

                    if (odiSelectTableList == null || odiSelectTableList.size() == 0) {
                        showConfirmDialog("알림", "사용 가능한 Kyc 정보가 없습니다");
                    } else {
                        List<String> protoNameList = new ArrayList<>();

                        for (int i = 0; i < odiSelectTableList.size(); i++) {
                            protoNameList.add(odiSelectTableList.get(i).getProtoName());
                        }

                        final String[] items = protoNameList.toArray(new String[protoNameList.size()]);


                        AlertDialog.Builder alertbuilder = new AlertDialog.Builder(DIDActivity.this);
                        alertbuilder.setCancelable(true);
                        alertbuilder.setTitle("KYC 선택");

                        odiSelectTable = odiSelectTableList.get(0); // 초기 설정
                        alertbuilder.setSingleChoiceItems(items, 0, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                odiSelectTable = odiSelectTableList.get(which);
                            }
                        });


                        alertbuilder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                if (odiSelectTable == null) {
                                    showConfirmDialog("알림", "선택된 Kyc가 없습니다.");
                                } else {
                                    selectKyc(odiSelectTable.getProtoId(), requestDidRes.getCommand().getCmdId());
                                }
                            }
                        });

                        alertbuilder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.cancel();
                            }
                        });

                        AlertDialog alertDialog = alertbuilder.create();
                        alertDialog.show();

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
    }


}