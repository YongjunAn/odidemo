package com.raoncorp.odi.demo.activity.vp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.dialog.ProgressBar;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.http.HttpUtil;
import com.raoncorp.odi.demo.http.HttpUtilException;
import com.raoncorp.odi.demo.http.HttpUtilRes;
import com.raoncorp.odi.demo.message.MessageProcessor;
import com.raoncorp.odi.demo.message.VPVerifyMessageProcessor;
import com.raoncorp.odi.demo.models.info.CommandInfo;
import com.raoncorp.odi.demo.models.info.EncryptionInfo;
import com.raoncorp.odi.demo.models.response.GetDidDocRes;
import com.raoncorp.odi.demo.models.response.OfferIvpModel;
import com.raoncorp.odi.demo.models.response.PresentIvpRes;
import com.raoncorp.odi.demo.models.response.ProposeDhRes;
import com.raoncorp.odi.demo.models.response.QueryIvpRes;
import com.raoncorp.odi.demo.models.response.QueryIvpResponseRes;
import com.raoncorp.odi.demo.models.response.RequestDhRes;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raoncorp.odi.demo.utils.SharedPreferenceManager;
import com.raonsecure.odi.sdk.message.constant.OdiMessageType;
import com.raonsecure.odi.sdk.message.constant.OdiProtocolType;
import com.raonsecure.odi.sdk.message.exception.OdiMessageSdkException;
import com.raonsecure.odi.sdk.message.model.attach.OdiCommand;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseResponse;
import com.raonsecure.odi.sdk.message.model.response.GetVcMetaResponse;
import com.raonsecure.odi.wallet.didManager.DIDManager;
import com.raonsecure.odi.wallet.didManager.didData.DIDDocument;
import com.raonsecure.odi.wallet.eoscommander.crypto.digest.Sha256;
import com.raonsecure.odi.wallet.exception.ODIException;
import com.raonsecure.odi.wallet.keyManager.KeyManager;
import com.raonsecure.odi.wallet.keyManager.keyData.ProofPurpose;
import com.raonsecure.odi.wallet.keyManager.keyData.ProofSignKeyInfo;
import com.raonsecure.odi.wallet.multibase.MultibaseEnum;
import com.raonsecure.odi.wallet.utility.ODIUtility;
import com.raonsecure.odi.wallet.utility.OmniObject;
import com.raonsecure.odi.wallet.vcmanager.VCManager;
import com.raonsecure.odi.wallet.vcmanager.data.vc.VerifiableCredential;
import com.raonsecure.odi.wallet.vcmanager.data.vp.PresentationRequestInfo;
import com.raonsecure.odi.wallet.vcmanager.data.vp.SubmissionCondition;
import com.raonsecure.odi.wallet.vcmanager.data.vp.VerifiablePresentation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VPActivity extends AppCompatActivity {

    KeyManager<OmniObject> keyManager;
    DIDManager<OmniObject> didManager;
    VCManager<OmniObject> vcManager;
    HttpUtil httpUtil = HttpUtil.getInstance();
    CustomAlertDialog customAlertDialog;
    ProgressBar progressBar;
    VPVerifyMessageProcessor vpVerifyMessageProcessor = new VPVerifyMessageProcessor(this);
    MessageProcessor messageProcessor = new MessageProcessor();
    QueryIvpResponseRes queryIvpResponseRes;
    List<SubmissionCondition> conditionList;
    int selectedIndex = -1;
    VerifiableCredential selectedVc;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vp);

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
                new IntentIntegrator(VPActivity.this).setDesiredBarcodeFormats(BarcodeFormat.QR_CODE.name()).setCaptureActivity(QRScanner.class).initiateScan();
            }
        });


        // Button - Profile 조회
        Button button_profile = findViewById(R.id.button_profile);
        button_profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showProgressBar();
                queryIvp();
            }
        });

        Button button_vc_select_status = findViewById(R.id.button_vc_select_status);
        button_vc_select_status.setOnClickListener(v -> {
            if (queryIvpResponseRes != null) {
                showVcListDialog(queryIvpResponseRes);
            } else {
                closeProgressBar();
                showConfirmDialog("실패", "조회된 Profile이 없습니다.");
            }
        });


        // Button - iVP 제출
        Button button_ivp = findViewById(R.id.button_ivp);
        button_ivp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedVc != null) {
                    showPinDialog("Pin 입력", "설정한 pin을 입력해주세요", "1234");
                } else {
                    showConfirmDialog("알림", "제출을 위해 선택된 증명서가 없습니다.");
                }
            }
        });

    }


    // CallBack - kyc 인증을 수행하면 타는 callback
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (result.getContents() == null || result.getContents().equals("")) {
                Toast.makeText(getApplicationContext(), "QR 코드 스캔에 실패했습니다. 다시 시도해주세요.", Toast.LENGTH_SHORT).show();
            } else {
                System.out.println("QR:" + result.getContents());
                OfferIvpModel offerIvpModel = new Gson().fromJson(result.getContents(), OfferIvpModel.class);
                if (!offerIvpModel.getType().equals(OdiMessageType.OFFER_IVP.getMessageType())) {
                    showConfirmDialog("에러", "올바른 메시지 타입이 아닙니다.");
                } else {
                    VPVerifyMessageProcessor.mTxId = offerIvpModel.getData().getParam().getVpTxId();
                    VPVerifyMessageProcessor.mOfferId = offerIvpModel.getOfferId();
                    VPVerifyMessageProcessor.mProtoUrl = new String(MultibaseEnum.decode(offerIvpModel.getData().getProtoUrl()));
                    showConfirmDialog("성공", "QR 스캔 성공");
                }
            }
        } else {
            Toast.makeText(getApplicationContext(), "QR 코드 스캔에 실패했습니다. 다시 시도해주세요.", Toast.LENGTH_SHORT).show();
        }
    }


    /// /////////////////////////////////////////////////// Protocol //////////////////////////////////////////////////////
    public void queryIvp() {
        try {
            String queryIvp = vpVerifyMessageProcessor.queryIvp();

            new Thread() {
                public void run() {
                    try {
                        HttpUtilRes httpUtilRes = httpUtil.send(VPVerifyMessageProcessor.mProtoUrl, queryIvp, MessageMode.PLAIN.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        QueryIvpRes queryIvpRes = new Gson().fromJson(res, QueryIvpRes.class);

                        VPVerifyMessageProcessor.mCommandId = queryIvpRes.getCommand().getCmdId();
                        VPVerifyMessageProcessor.mTxId = queryIvpRes.getTxId();

                        if (queryIvpRes.getCommand().getProtoId().equals(OdiProtocolType.DH_ECIES.getProtocolType())) {
                            proposeDh(queryIvpRes.getTxId(), queryIvpRes.getCommand());
                        }
                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "Profile 조회 실패\n서버에러 : " + e.getErrorMsg());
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

    public void proposeDh(String txId, OdiCommand command) {
        CommandInfo.txId = txId;
        CommandInfo.command = command;

        try {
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
                        showConfirmDialog("실패", "Profile 조회 실패\n서버에러 : " + e.getErrorMsg());
                    } catch (OdiMessageSdkException e) {
                        showConfirmDialog("실패", "메시지 sdk 에러 : " + e.getMessage());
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
                        EncryptionInfo.dhId = requestDhRes.getData().getDhId();

                        queryIvpResponse(requestDhRes);

                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "Profile 요청 실패\n서버에러 : " + e.getErrorMsg());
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

    public void queryIvpResponse(RequestDhRes requestDhRes) {
        try {
            String queryIvpResponse = vpVerifyMessageProcessor.queryIvpResponse(requestDhRes);

            new Thread() {
                public void run() {
                    try {
                        HttpUtilRes httpUtilRes = httpUtil.send(VPVerifyMessageProcessor.mProtoUrl + "/response", queryIvpResponse, MessageMode.ENCRYPTED.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        String data = "";
                        if (httpUtilRes.getHeader().equals(MessageMode.ENCRYPTED.getMsg()) || httpUtilRes.getHeader().equals(MessageMode.SIGNEDENCRYPTED.getMsg())) {
                            data = MessageProcessor.getDecrypted(res);
                        } else {
                            data = res;
                        }

                        queryIvpResponseRes = new Gson().fromJson(data, QueryIvpResponseRes.class);

                        if (httpUtilRes.getHeader().equals(MessageMode.SIGNEDENCRYPTED) || httpUtilRes.getHeader().equals(MessageMode.SIGNED)) {
                            getDidDoc(queryIvpResponseRes);
                        } else {
                            conditionList = queryIvpResponseRes.getData().getConditionList();

                            closeProgressBar();
                            if (queryIvpResponseRes.getStatus().equals(Common.SUCCESS)) {
                                showConfirmDialog("성공", "Profile 조회 성공");
                            }
                        }
                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "Profile 조회 실패\n서버에러 : " + e.getErrorMsg());
                    } catch (ODIException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "Profile 조회 실패\n월렛에러 : " + e.getErrMsg());
                    } catch (Exception e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "Profile 조회 실패\n서버에러 : " + e.getMessage());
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

    public void getDidDoc(QueryIvpResponseRes queryIvpResponseRes) {
        try {
            String getDidDoc = vpVerifyMessageProcessor.getDidDoc(queryIvpResponseRes.getSigner());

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

                        messageProcessor.verifyAuth(serverDIDs, queryIvpResponseRes, keyManager);

                        closeProgressBar();
                        if (queryIvpResponseRes.getStatus().equals(Common.SUCCESS)) {
                            showConfirmDialog("성공", "Profile 조회 성공");
                        }
                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "Profile 조회 실패\n서버에러 : " + e.getErrorMsg());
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

    public void presentIvp(String pin) {
        try {
            List<PresentationRequestInfo> presentationRequestInfoList = new ArrayList<>();

            PresentationRequestInfo presentationRequestInfo = new PresentationRequestInfo();
            presentationRequestInfo.setCredentialId(selectedVc.getId());
            presentationRequestInfo.setClaims(selectedVc.getCredentialSubject().getClaims());
            presentationRequestInfoList.add(presentationRequestInfo);


            String expDate = ODIUtility.getUTC0Date(60);
            // unsigned vp 생성
            VerifiablePresentation vp = vcManager.makePresentation(presentationRequestInfoList, null, expDate);

            // vp 서명을 위한 서명키 설정
            List<ProofSignKeyInfo> proofSignKeyInfoList = new ArrayList<>();
            String did = didManager.getMainDA();
            ProofSignKeyInfo proofSignKeyInfo = new ProofSignKeyInfo(Common.KEY_ID_PIN, did, ProofPurpose.OPTION.ASSERTION, Sha256.from(pin.getBytes()).getBytes());
            proofSignKeyInfoList.add(proofSignKeyInfo);

            // vp 서명
            VerifiablePresentation signed_vp = (VerifiablePresentation) keyManager.sign(vp, proofSignKeyInfoList);
            String multibaseVp = MultibaseEnum.encode(signed_vp.toJson().getBytes(), MultibaseEnum.BASE_64_URL);

            String presentIvp = vpVerifyMessageProcessor.presentIvp(multibaseVp);

            new Thread() {
                public void run() {
                    try {
                        String presentIvpUrl = VPVerifyMessageProcessor.mProtoUrl.replace("query-ivp", "present-ivp");
                        HttpUtilRes httpUtilRes = httpUtil.send(presentIvpUrl, presentIvp, MessageMode.ENCRYPTED.getMsg());
                        String res = httpUtilRes.getResponse();
                        System.out.println(res);

                        String data = "";
                        if (httpUtilRes.getHeader().equals(MessageMode.ENCRYPTED.getMsg()) || httpUtilRes.getHeader().equals(MessageMode.SIGNEDENCRYPTED.getMsg())) {
                            data = MessageProcessor.getDecrypted(res);
                        } else {
                            data = res;
                        }

                        PresentIvpRes presentIvpRes = new Gson().fromJson(data, PresentIvpRes.class);

                        closeProgressBar();
                        if (presentIvpRes.getStatus().equals(Common.SUCCESS)) {
                            showVerifySuccessDialog("성공", "ivp 제출에 성공했습니다. 웹에서 결과를 확인하세요.");
                        }
                    } catch (HttpUtilException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "ivp 제출 실패\n서버에러 : " + e.getErrorMsg());
                    } catch (ODIException e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "ivp 제출 실패\\n월렛에러 : " + e.getErrMsg());
                    } catch (Exception e) {
                        closeProgressBar();
                        showConfirmDialog("실패", "ivp 제출 실패\n서버에러 : " + e.getMessage());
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


    /// /////////////////////////////////////////////////// Dialog //////////////////////////////////////////////////////
    public void showPinDialog(String title, String message, String hint) {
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
                        presentIvp("1234");
                        Toast.makeText(getApplicationContext(), "PIN을 입력하지 않아 1234로 설정됩니다", Toast.LENGTH_SHORT).show();
                    } else {
                        presentIvp(pin);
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


    public void showProgressBar() {
        VPActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.showDialog();
            }
        });
    }

    public void closeProgressBar() {
        VPActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.closeDialog();
            }
        });
    }

    public void showConfirmDialog(String title, String message) {
        VPActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }

    public void showVerifySuccessDialog(String title, String message) {
        VPActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(VPActivity.this);
                builder.setTitle(title);
                builder.setMessage(message);

                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                        finish();
                    }
                });

                AlertDialog alertDialog = builder.create();
                alertDialog.show();
            }
        });
    }

    public void showVcListDialog(QueryIvpResponseRes queryIvpResponseRes) {
        VPActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                try {
//                    List<VerifiableCredential> filteredVcList = vcManager.getCredentialsByCondition(queryIvpResponseRes.getData().getConditionList());
                    Map<String, String> map_category = new HashMap<>();
                    for (VerifiableCredential verifiableCredential : vcManager.getAllCredentials()) {
                        String vcId = verifiableCredential.getId();
                        String category = SharedPreferenceManager.getString(getApplicationContext(), vcId);
                        // vc id에 해당되는 category 가 SharedPreference에 저장되어있는 경우에만 map에 추가한다.
                        if (category != null && !category.equals("")) {
                            map_category.put(verifiableCredential.getId(), category);
                        }
                    }

                    // category와 conditionList로 필터링 한 filteredVcList 가져오기
                    List<VerifiableCredential> filteredVcList = vpVerifyMessageProcessor.filterVC(map_category, conditionList, vcManager);

                    if (filteredVcList == null || filteredVcList.size() == 0) {
                        showConfirmDialog("알림", "제출 가능한 증명서가 없습니다\n" + queryIvpResponseRes.toString());
                    } else {
                        List<String> vcIdList = new ArrayList<>();

                        for (int i = 0; i < filteredVcList.size(); i++) {
                            String substringVcId = filteredVcList.get(i).getId().split("-")[0];
                            String shortVcId = filteredVcList.get(i).getSchema().getName() + " (" + substringVcId + ")";
                            vcIdList.add(shortVcId);
                        }

                        final String[] items = vcIdList.toArray(new String[vcIdList.size()]);


                        AlertDialog.Builder alertbuilder = new AlertDialog.Builder(VPActivity.this);
                        alertbuilder.setCancelable(true);
                        alertbuilder.setTitle("제출 가능한 증명서");



                        alertbuilder.setSingleChoiceItems(items, selectedIndex, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                selectedIndex = which;
                            }
                        });

                        alertbuilder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                selectedVc = filteredVcList.get(selectedIndex);
                                getVcMeta(selectedVc);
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

    public void getVcMeta(VerifiableCredential selectedVcInfo) {
        new Thread(() -> {
            try {
                String vcId = selectedVcInfo.getId();
                String getVcMeta = messageProcessor.getVcMetaRequest(vcId);

                HttpUtilRes httpUtilRes = httpUtil.send( AppPrefs.getCommonUrl(getApplicationContext()) + "/v1/get-vcmeta", getVcMeta, MessageMode.PLAIN.getMsg());
                String res = httpUtilRes.getResponse();
                System.out.println(res);

                OdiBaseResponse odiBaseResponse = new Gson().fromJson(res, OdiBaseResponse.class);
                String data = new Gson().toJson(odiBaseResponse.getData());
                GetVcMetaResponse getVcMetaResponse = new Gson().fromJson(data, GetVcMetaResponse.class);
                String vcStatus = getVcMetaResponse.getStatus();

                Log.d("STATUS", vcStatus);

                if(vcStatus.equals("ACTIVE")) {
                    runOnUiThread(() -> {
                        closeProgressBar();
                        TextView tvSelectedVc = findViewById(R.id.textview_selected_vc);
                        String substringVcId = selectedVcInfo.getId().split("-")[0];
                        String shortVcId = selectedVcInfo.getSchema().getName() + " (" + substringVcId + ")";
                        tvSelectedVc.setText(shortVcId);
                    });
                } else {
                    closeProgressBar();
                    showConfirmDialog("알림", "유효하지 않은 VC입니다.");
                    selectedVc = null;
                }
            } catch (NullPointerException e) {
                showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
            } catch (Exception e) {
                showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
            }

        }).start();
    }
}


