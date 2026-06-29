package com.raoncorp.odi.demo.activity.vp;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

//import com.raoncorp.odi.demo.manager.QrCpm;
import com.google.gson.Gson;
import com.raoncorp.odi.demo.DemoException;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.dialog.ProgressBar;
import com.raoncorp.odi.demo.dialog.QrCodeDialogFragment;
//import com.raoncorp.odi.demo.manager.QrCpm;
import com.raoncorp.odi.demo.message.MessageProcessor;
import com.raoncorp.odi.demo.message.VPVerifyMessageProcessor;
import com.raoncorp.odi.demo.models.response.ProposeDhRes;
import com.raoncorp.odi.demo.models.response.RequestDhRes;
import com.raonsecure.odi.sdk.message.constant.OdiProtocolType;
import com.raonsecure.odi.sdk.message.model.attach.OdiIvpQrCpmMessage;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseResponse;
import com.raonsecure.odi.sdk.message.model.response.ArrangeIvpCpmResponse;
import com.raonsecure.odi.sdk.message.model.response.GetVcMetaResponse;
import com.raonsecure.odi.sdk.message.model.response.PresentIvpCpmResponse;
import com.raonsecure.odi.sdk.message.model.response.RefreshIvpCpmResponse;
import com.raonsecure.odi.wallet.didManager.DIDManager;
import com.raonsecure.odi.wallet.eoscommander.crypto.digest.Sha256;
import com.raonsecure.odi.wallet.exception.ODIErrorCode;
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
import com.raonsecure.odi.wallet.vcmanager.data.vp.VerifiablePresentation;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class VPQrCpmActivity extends AppCompatActivity {
    private ProgressBar progressBar;
    private CustomAlertDialog customAlertDialog;
    private TextView tvSelectedVc;
    private int selectedIndex;

    private QrCodeDialogFragment dialogFragment;

    //
    private VCManager<OmniObject> vcManager;
    private DIDManager<OmniObject> didManager;
    private KeyManager<OmniObject> keyManager;

    //
    private final VPVerifyMessageProcessor vpVerifyMessageProcessor = new VPVerifyMessageProcessor(this);
    private VerifiableCredential selectedVc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vp_qr_cpm);

        // Wallet SDK 초기화
        vcManager = new VCManager<>(getApplicationContext().getFilesDir().getPath(), Common.VCMANAGER_WALLET, getApplicationContext());
        didManager = new DIDManager<>(getApplicationContext().getFilesDir().getPath(), Common.DIDMANAGER_WALLET, getApplicationContext());
        keyManager = new KeyManager<>(getApplicationContext().getFilesDir().getPath(), Common.KEYMANAGER_WALLET, getApplicationContext());

        // UI 초기화
        progressBar = new ProgressBar(this);
        customAlertDialog = new CustomAlertDialog(this);
        tvSelectedVc = findViewById(R.id.tv_selected_vc);

        /// VP 제출 - QR CPM > VC 선택 및 상태 조회
        Button btnSelectVcAndGetStatus = findViewById(R.id.btn_select_vc_and_get_status);
        btnSelectVcAndGetStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    //
                    List<VerifiableCredential> vcList = vcManager.getAllCredentials();
                    if (vcList == null || vcList.size() == 0) {
                        showConfirmDialog("에러", "VC 존재하지 않음");
                    }
                    // VC 목록 팝업
                    showVcListDialog(vcList);
                } catch (DemoException e) {
                    showConfirmDialog("에러", e.getMessage());
                } catch (Exception e) {
                    showConfirmDialog("에러", e.getMessage());
                }
            }
        });

        /// VP 제출 - QR CPM > QR 요청
        Button btnRequestQr = findViewById(R.id.btn_request_qr);
        btnRequestQr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 중개 거래 요청
                try {
                    OdiBaseResponse<ArrangeIvpCpmResponse> arrangeIvpCpmResponse = vpVerifyMessageProcessor.processArrangeIvpCpm();
                } catch (DemoException e) {
                    showConfirmDialog("에러", e.getMessage());
                    return;
                }
                // PIN 입력
                showPinDialog("PIN 입력", "PIN 4자리를 입력해주세요", "1234", new InputDialogListener() {
                    @Override
                    public void onFinishInputDialog(String inputText) {
                        try {
                            // VP 생성
                            VerifiablePresentation vp = makeVerifiablePresentation();

                            // VP 서명
                            String pin = inputText;
                            String signedMultiBaseVp = signVerifiablePresentation(vp, pin);

                            // VP 제출
                            String strQr = requestQr(signedMultiBaseVp);
                            showQrCodeDialog(strQr);
//                                String strQr = "{\"type\":\"omn-di/1.0/acknowledge-ivp-cpm\",\"offerId\":\"<uuid> offer id\",\"expireDate\":\"2025-11-03T11:50:00.000Z\",\"cpmTxId\":\"<uuid> iVP transaction id\"}";
//                                showQrCodeDialog(strQr);
                        } catch (DemoException e) {
                            showConfirmDialog("에러", e.getMessage());
                        } catch (Exception e) {
                            showConfirmDialog("에러", e.getMessage());
                        }
                    }
                });
            }
        });
    }

    private String requestQr(String signedMultiBaseVp) throws Exception {
        OdiBaseResponse<PresentIvpCpmResponse> presentIvpCpmResponse = vpVerifyMessageProcessor.presentIvpCpm(signedMultiBaseVp);
        VPVerifyMessageProcessor.cpmTxId = presentIvpCpmResponse.getData().getMsg().getCpmTxId();
        if (presentIvpCpmResponse.getStatus().getResponseStatus().equals(Common.SUCCESS)) {
            if(presentIvpCpmResponse.getData().getFinished()) {
                return presentIvpCpmResponse.getData().getMsg().toJson();
            }
            throw new DemoException("서버 응답 에러 : presentIvpCpmResponse finished");
        }
        throw new DemoException("서버 응답 에러 : presentIvpCpmResponse status");
    }


    public interface InputDialogListener {
        void onFinishInputDialog(String inputText);
    }

    public void showPinDialog(String title, String message, String hint, InputDialogListener listener) {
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
                try {
                    if (pin == null || pin.equals("")) {
                        Toast.makeText(getApplicationContext(), "PIN을 입력하지 않아 1234로 설정됩니다", Toast.LENGTH_SHORT).show();
                        listener.onFinishInputDialog("1234");
                    } else {
                        listener.onFinishInputDialog(pin);
                    }
                } catch (NullPointerException e) {
                    showConfirmDialog("실패", "에러 : " + e.getMessage());
                } catch (Exception e) {
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        });
        androidx.appcompat.app.AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    public void showVcListDialog(List<VerifiableCredential> vcList) {
        List<String> vcInfoList = new ArrayList<>();
        for (VerifiableCredential verifiableCredential : vcList) {
            String vcId = verifiableCredential.getId();
            String shortVcId = vcId.split("-")[0];
            vcInfoList.add(verifiableCredential.getSchema().getName() + " (" + shortVcId + ")");
        }
        final String[] items = vcInfoList.toArray(new String[vcInfoList.size()]);

        AlertDialog.Builder alertbuilder = new AlertDialog.Builder(this);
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
                try {
                    if (vcList.size() == 0) {
                        showConfirmDialog("알림", "제출을 위해 선택된 증명서가 없습니다.");
                    } else {
                        selectedVc = vcList.get(selectedIndex);
                        String selectedVcInfo = vcInfoList.get(selectedIndex);
                        // VC 상태체크
                        Boolean isValidVc = vpVerifyMessageProcessor.isValidVcMetaStatus(selectedVc);
                        if (isValidVc) {
                            tvSelectedVc.setText(selectedVcInfo);
                        } else {
                            showConfirmDialog("알림", "유효하지 않은 VC입니다.");
                        }
                    }
                } catch (DemoException e) {
                    showConfirmDialog("실패", e.getMessage());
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



    public void showProgressBar() {
        runOnUiThread(new Runnable() {
            public void run() {
                progressBar.showDialog();
            }
        });
    }

    public void closeProgressBar() {
        runOnUiThread(new Runnable() {
            public void run() {
                progressBar.closeDialog();
            }
        });
    }

    public void showConfirmDialog(String title, String message) {
        runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }

    private void showQrCodeDialog(String strQr) {
        QrCodeDialogFragment.QrCodeUpdateListener listener = new QrCodeDialogFragment.QrCodeUpdateListener() {
            @Override
            public void onQrRefreshRequested() {
                try {
                    OdiBaseResponse<RefreshIvpCpmResponse> response = vpVerifyMessageProcessor.refreshIvpCpm();
                    String strNewQr = response.getData().getMsg().toJson();
                    dialogFragment.updateQrCodeImage(strNewQr);
//                String strNewQr = "{\"type\":\"omn-di/1.0/acknowledge-ivp-cpm\",\"offerId\":\"<uuid> offer id\",\"expireDate\":\"2025-11-03T11:50:00.000Z\",\"cpmTxId\":\"<uuid> iVP transaction id\"}";
//                dialogFragment.updateQrCodeImage(strNewQr);
                } catch (DemoException e) {
                    showConfirmDialog("에러", e.getMessage());
                }
            }
        };
        dialogFragment = QrCodeDialogFragment.newInstance(strQr, listener);
        dialogFragment.show(getSupportFragmentManager(), "QrCodeDialog");
    }

    //
    private VerifiablePresentation makeVerifiablePresentation() throws Exception {
        List<PresentationRequestInfo> presentationRequestInfoList = new ArrayList<>();
        PresentationRequestInfo presentationRequestInfo = new PresentationRequestInfo();
        presentationRequestInfo.setCredentialId(selectedVc.getId());
        presentationRequestInfo.setClaims(selectedVc.getCredentialSubject().getClaims());
        presentationRequestInfoList.add(presentationRequestInfo);

        String expDate = ODIUtility.getUTC0Date(60);
        // unsigned vp 생성
        return vcManager.makePresentation(presentationRequestInfoList, null, expDate);
    }

    //
    private String signVerifiablePresentation(VerifiablePresentation vp, String pin) throws Exception {
        // vp 서명을 위한 서명키 설정
        List<ProofSignKeyInfo> proofSignKeyInfoList = new ArrayList<>();
        String did = didManager.getMainDA();
        ProofSignKeyInfo proofSignKeyInfo = new ProofSignKeyInfo(Common.KEY_ID_PIN, did, ProofPurpose.OPTION.ASSERTION, Sha256.from(pin.getBytes()).getBytes());
        proofSignKeyInfoList.add(proofSignKeyInfo);

        // vp 서명
        VerifiablePresentation signed_vp = keyManager.sign(vp, proofSignKeyInfoList);
        return MultibaseEnum.encode(signed_vp.toJson().getBytes(), MultibaseEnum.BASE_64_URL);
    }
}
