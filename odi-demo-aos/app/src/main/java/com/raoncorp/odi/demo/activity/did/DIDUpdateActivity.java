package com.raoncorp.odi.demo.activity.did;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.activity.MainActivity;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.dialog.ProgressBar;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.http.HttpUtil;
import com.raoncorp.odi.demo.http.HttpUtilException;
import com.raoncorp.odi.demo.http.HttpUtilRes;
import com.raoncorp.odi.demo.message.DIDRegMessageProcessor;
import com.raoncorp.odi.demo.models.response.RegisterDidRes;
import com.raoncorp.odi.demo.models.response.UpdateDidRes;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raonsecure.odi.sdk.message.exception.OdiMessageSdkException;
import com.raonsecure.odi.wallet.didManager.DIDManager;
import com.raonsecure.odi.wallet.didManager.didData.DIDDocument;
import com.raonsecure.odi.wallet.didManager.didData.DIDMethodType;
import com.raonsecure.odi.wallet.eoscommander.crypto.digest.Sha256;
import com.raonsecure.odi.wallet.exception.ODIException;
import com.raonsecure.odi.wallet.keyManager.KeyManager;
import com.raonsecure.odi.wallet.keyManager.keyData.AlgorithmType;
import com.raonsecure.odi.wallet.keyManager.keyData.ProofPurpose;
import com.raonsecure.odi.wallet.keyManager.keyData.ProofSignKeyInfo;
import com.raonsecure.odi.wallet.keyManager.keyData.StoreType;
import com.raonsecure.odi.wallet.keyManager.keyData.WalletKeyInfo;
import com.raonsecure.odi.wallet.keyManager.protocol.KeyGenRequestProtocol;
import com.raonsecure.odi.wallet.multibase.MultibaseEnum;
import com.raonsecure.odi.wallet.utility.OmniObject;

import java.util.ArrayList;
import java.util.List;

public class DIDUpdateActivity extends AppCompatActivity {
    KeyManager<OmniObject> keyManager;
    DIDManager<OmniObject> didManager;
    DIDRegMessageProcessor didRegMessageProcessor = new DIDRegMessageProcessor();
    HttpUtil httpUtil = HttpUtil.getInstance();
    CustomAlertDialog customAlertDialog;
    ProgressBar progressBar;
    String did;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_did_update);

        customAlertDialog = new CustomAlertDialog(this);
        progressBar = new ProgressBar(this);
        keyManager = new KeyManager<>(getApplicationContext().getFilesDir().getPath(), Common.KEYMANAGER_WALLET, getApplicationContext());
        didManager = new DIDManager<>(getApplicationContext().getFilesDir().getPath(), Common.DIDMANAGER_WALLET, getApplicationContext());

        Intent intent = getIntent();
        // 앞 화면에서 선택한 기존 DID
        did = intent.getStringExtra("did");

        generateKeyAgreement();


        // Button - DID 업데이트
        Button button_update_did = findViewById(R.id.button_update_did);
        button_update_did.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isExistPinKey() == false) {
                    showPinDialog("Pin 입력", "비밀번호로 사용할 pin을 입력하세요", "1234");
                } else {
                    showPinDialog("Pin 입력", "설정한 pin을 입력해주세요", "1234");
                }
            }
        });
    }


    ////////////////////////////////////////////////////// Protocol //////////////////////////////////////////////////////
    public void updateDid(String pin) throws Exception {
        if(keyManager.isKeyExist(Common.KEY_ID_PIN) && keyManager.isKeyExist(Common.KEY_ID_KEY_AGREE)){
            String didDoc = createSignedDids(pin);

            System.out.println("did doc : " + didDoc);

            try{
                String regsterDid = didRegMessageProcessor.updateDid(didManager.getMainDA(), MultibaseEnum.encode(didDoc.getBytes(), MultibaseEnum.BASE_16));

                new Thread() {
                    public void run() {
                        try {
                            HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getHostUrl(getApplicationContext()) + "/service/v2/update-did", regsterDid, MessageMode.ENCRYPTED.getMsg());
                            String res = httpUtilRes.getResponse();
                            System.out.println(res);
                            String header = httpUtilRes.getHeader();

                            UpdateDidRes updateDidRes = didRegMessageProcessor.updateDidRes(res, header);

                            if(updateDidRes.getStatus().equals(Common.SUCCESS)){
                                closeProgressBar();
                                showDIDsUpdateSuccessDialog();
                            } else{
                                closeProgressBar();
                                showConfirmDialog("실패", "DID 업데이트 실패");
                            }
                        } catch (HttpUtilException e) {
                            closeProgressBar();
                            showConfirmDialog("실패", "DID 업데이트 실패\n서버에러 : " + e.getErrorMsg() );
                        } catch (ODIException e) {
                            closeProgressBar();
                            showConfirmDialog("실패", "월렛 에러 : " + e.getErrorCode());
                        } catch (OdiMessageSdkException e){
                            closeProgressBar();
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
    }


    ////////////////////////////////////////////////////// OmniOneWallet SDk //////////////////////////////////////////////////////
    /*
     * PIN 키를 생성한다. (Wallet에 저장된 PIN 키가 없는 경우에 호출 됨)
     */
    public void generatePinKey(String pin) {
        KeyGenRequestProtocol keyGenInfo = new KeyGenRequestProtocol();
        keyGenInfo.setKeyId(Common.KEY_ID_PIN);
        keyGenInfo.setAlgoType(AlgorithmType.OPTION.SECP256R1);
        keyGenInfo.setStoreType(StoreType.OPTION.PIN);
        keyGenInfo.setPin(Sha256.from(pin.getBytes()).getBytes());

        try {
            keyManager.generateAndSaveKey(keyGenInfo);
            Toast.makeText(getApplicationContext(), "Pin key 생성 성공", Toast.LENGTH_SHORT).show();

        } catch (NullPointerException e) {
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        } catch (Exception e) {
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        }
    }

    /*
     * KeyAgreement 키를 생성한다. (암/복호화 용)
     */
    public void generateKeyAgreement(){
        KeyGenRequestProtocol keyGenInfo = new KeyGenRequestProtocol();
        keyGenInfo.setKeyId(Common.KEY_ID_KEY_AGREE);
        keyGenInfo.setAlgoType(AlgorithmType.OPTION.SECP256R1);
        keyGenInfo.setStoreType(StoreType.OPTION.DEFAULT);

        try {
            if (!keyManager.isSaved() || !keyManager.isKeyExist(Common.KEY_ID_KEY_AGREE)) {
                keyManager.generateAndSaveKey(keyGenInfo);
                Toast.makeText(getApplicationContext(), "keyAgreement 생성 성공", Toast.LENGTH_SHORT).show();
            }
        } catch (NullPointerException e) {
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        } catch (Exception e) {
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        }
    }

    /*
     * Wallet에 저장된 PIN 키가 있는 지 확인한다.
     */
    public boolean isExistPinKey(){
        try {
            if (!keyManager.isSaved() || !keyManager.isKeyExist(Common.KEY_ID_PIN)) {
                return false;
            } else {
                return true;
            }
        } catch (NullPointerException e) {
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
            return false;
        } catch (Exception e) {
            closeProgressBar();
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
            return false;
        }
    }

    /*
     * Wallet에 있는 PIN키를 이용하여 서명된 DID Document를 생성한다.
     */
    public String createSignedDids(String pin) throws Exception {
        didManager.createNewDocument(did, null);
        // pin key info
        WalletKeyInfo pinKeyInfo = keyManager.getKeyInfo(Common.KEY_ID_PIN);
        List<DIDMethodType.OPTION> authenticationOptionList = new ArrayList<>();
        authenticationOptionList.add(DIDMethodType.OPTION.authentication);

        // keyAgreement info
        WalletKeyInfo keyAgreeInfo = keyManager.getKeyInfo(Common.KEY_ID_KEY_AGREE);
        List<DIDMethodType.OPTION> keyAgreementOptionList = new ArrayList<>();
        keyAgreementOptionList.add(DIDMethodType.OPTION.keyAgreement);

        // dids에 추가
        didManager.addVerificationMethod(pinKeyInfo, null, authenticationOptionList);
        didManager.saveChanges();

        didManager.addVerificationMethod(keyAgreeInfo, null, keyAgreementOptionList);
        didManager.saveChanges();


        DIDDocument didDocument = didManager.getDocument();

        // did document 서명을 위한 서명키 설정
        List<ProofSignKeyInfo> keyInfoList = new ArrayList<>();

        // pin key를 sign key로 설정
        ProofSignKeyInfo signKeyInfo = new ProofSignKeyInfo(Common.KEY_ID_PIN, did, ProofPurpose.OPTION.ASSERTION);
        signKeyInfo.setPassword(Sha256.from(pin.getBytes()).getBytes());
        keyInfoList.add(signKeyInfo);

        // did document 서명
        DIDDocument signed_dids = (DIDDocument) keyManager.sign(didDocument, keyInfoList);

        return signed_dids.toJson();
    }


    ////////////////////////////////////////////////////// Dialog //////////////////////////////////////////////////////
    public void showPinDialog(String title, String message, String hint) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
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
                    if(pin == null || pin.equals("")){
                        Toast.makeText(getApplicationContext(), "PIN을 입력하지 않아 1234로 설정됩니다", Toast.LENGTH_SHORT).show();
                        // Wallet에 저장된 PIN 키가 없으면 새로 생성한다.
                        if(!isExistPinKey())
                            generatePinKey("1234");
                        try {
                            showProgressBar();
                            updateDid("1234");
                        } catch (NullPointerException e) {
                            closeProgressBar();
                            showConfirmDialog("실패", "에러 : " + e.getMessage());
                        } catch (Exception e) {
                            closeProgressBar();
                            showConfirmDialog("실패", "에러 : " + e.getMessage());
                        }
                    }else {
                        // Wallet에 저장된 PIN 키가 없으면 새로 생성한다.
                        if(!isExistPinKey())
                            generatePinKey(pin);
                        try {
                            showProgressBar();
                            updateDid(pin);
                        } catch (NullPointerException e) {
                            closeProgressBar();
                            showConfirmDialog("실패", "에러 : " + e.getMessage());
                        } catch (Exception e) {
                            closeProgressBar();
                            showConfirmDialog("실패", "에러 : " + e.getMessage());
                        }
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
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    public void showConfirmDialog(String title, String message){
        DIDUpdateActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }

    public void showProgressBar() {
        DIDUpdateActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.showDialog();
            }
        });
    }

    public void closeProgressBar() {
        DIDUpdateActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.closeDialog();
            }
        });
    }

    public void showDIDsUpdateSuccessDialog(){
        DIDUpdateActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(DIDUpdateActivity.this);
                builder.setTitle("성공");
                builder.setMessage("DID 등록 성공");

                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        // DID 등록이 성공하면 메인화면으로 돌아간다.
                        dialogInterface.dismiss();
                        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);//액티비티 스택제거
                        startActivity(intent);
                    }
                });

                AlertDialog alertDialog = builder.create();
                alertDialog.show();
            }
        });
    }


}

