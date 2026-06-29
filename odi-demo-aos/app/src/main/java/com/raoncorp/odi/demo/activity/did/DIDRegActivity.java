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
import com.raoncorp.odi.demo.models.response.ProbeDaRes;
import com.raoncorp.odi.demo.models.response.RegisterDidRes;
import com.raoncorp.odi.demo.models.response.ReserveDaRes;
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


public class DIDRegActivity extends AppCompatActivity {
    KeyManager<OmniObject> keyManager;
    DIDManager<OmniObject> didManager;
    DIDRegMessageProcessor didRegMessageProcessor = new DIDRegMessageProcessor();

    HttpUtil httpUtil = HttpUtil.getInstance();

    CustomAlertDialog customAlertDialog;
    ProgressBar progressBar;
    String userId;
    String did;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_did_reg);

        customAlertDialog = new CustomAlertDialog(this);
        progressBar = new ProgressBar(this);
        keyManager = new KeyManager<>(getApplicationContext().getFilesDir().getPath(), Common.KEYMANAGER_WALLET, getApplicationContext());
        didManager = new DIDManager<>(getApplicationContext().getFilesDir().getPath(), Common.DIDMANAGER_WALLET, getApplicationContext());


        // Button - DA 점유 확인
        Button button_probe_da = findViewById(R.id.button_probe_da);
        button_probe_da.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAccountDialog("DA 점유 확인", "사용할 계정 정보를 입력해주세요", "asdf");
            }
        });

        // Button - DA 예약
        Button button_reserve_da = findViewById(R.id.button_reserve_da);
        button_reserve_da.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reserveDa();
            }
        });

        // Button - DA 등록
        Button button_register_did = findViewById(R.id.button_register_did);
        button_register_did.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateKeyAgreement();

                try {
                    if (!isExistPinKey()) {
                        // pin 키 없으면 생성
                        showPinDialog("Pin 입력", "비밀번호로 사용할 pin을 입력하세요", "1234");
                    } else {
                        showPinDialog("Pin 입력", "설정한 pin을 입력해주세요", "1234");
                    }
                } catch (NullPointerException e) {
                    showConfirmDialog("실패", "에러 : " + e.getMessage());
                } catch (Exception e) {
                    showConfirmDialog("실패", e.getMessage());
                }
            }
        });
    }


    ////////////////////////////////////////////////////// Protocol //////////////////////////////////////////////////////
    public void probeDa(String account) {
        String probeDa = didRegMessageProcessor.probeDa(account);
        new Thread() {
            public void run() {
                try {
                    HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getHostUrl(getApplicationContext()) + "/service/v1/probe-da", probeDa, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    String header = httpUtilRes.getHeader();

                    ProbeDaRes probeDaRes = didRegMessageProcessor.probeDaRes(res, header);

                    if (probeDaRes.getStatus().equals(Common.SUCCESS)) {
                        showConfirmDialog("DA 점유 확인 성공", probeDaRes.getData().getDesc());
                        userId = account;
                    } else {
                        showConfirmDialog("DA 점유 확인 실패", probeDaRes.getData().getDesc());
                    }

                } catch (HttpUtilException e) {
                    showConfirmDialog("실패", "DA 점유 확인 실패\n서버에러 : " + e.getErrorMsg());
                } catch (ODIException e) {
                    showConfirmDialog("실패", "월렛 에러 : " + e.getErrorCode());
                } catch (OdiMessageSdkException e) {
                    showConfirmDialog("실패", "메시지 sdk 에러 : " + e.getMessage());
                }
            }
        }.start();
    }

    public void reserveDa() {
        new Thread() {
            public void run() {
                try {
                    String reserveDa = didRegMessageProcessor.reserveDa(userId);

                    HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getHostUrl(getApplicationContext()) + "/service/v1/reserve-da", reserveDa, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    String header = httpUtilRes.getHeader();

                    ReserveDaRes reserveDaRes = didRegMessageProcessor.reserveDaRes(res, header);

                    if (reserveDaRes.getStatus().equals(Common.SUCCESS)) {
                        showConfirmDialog("DA 예약 성공", reserveDaRes.getData().getDa());
                        did = reserveDaRes.getData().getDa();
                    }

                } catch (HttpUtilException e) {
                    showConfirmDialog("실패", "DA 예약 실패\n서버에러 : " + e.getErrorMsg());
                } catch (ODIException e) {
                    showConfirmDialog("실패", "월렛 에러 : " + e.getErrorCode());
                } catch (OdiMessageSdkException e) {
                    showConfirmDialog("실패", "메시지 sdk 에러 : " + e.getMessage());
                }
            }
        }.start();
    }

    public void registerDid(String pin) throws Exception {
        if (keyManager.isKeyExist(Common.KEY_ID_PIN) && keyManager.isKeyExist(Common.KEY_ID_KEY_AGREE)) {
            String didDoc = createSignedDids(pin);

            System.out.println("did doc : " + didDoc);

            try {
                String regsterDid = didRegMessageProcessor.registerDid(didManager.getMainDA(), MultibaseEnum.encode(didDoc.getBytes(), MultibaseEnum.BASE_16));

                new Thread() {
                    public void run() {
                        try {
                            HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getHostUrl(getApplicationContext()) + "/service/v2/register-did", regsterDid, MessageMode.ENCRYPTED.getMsg());
                            String res = httpUtilRes.getResponse();
                            System.out.println(res);
                            String header = httpUtilRes.getHeader();

                            RegisterDidRes registerDidRes = didRegMessageProcessor.registerDidRes(res, header);

                            if (registerDidRes.getStatus().equals(Common.SUCCESS)) {
                                closeProgressBar();
                                showDIDsRegSuccessDialog();

                            } else {
                                closeProgressBar();
                                showConfirmDialog("실패", "DID 등록 실패\n서버에러 : " + registerDidRes.getData().toString());
                            }

                        } catch (HttpUtilException e) {
                            closeProgressBar();
                            showConfirmDialog("실패", "DID 등록 실패\n서버에러 : " + e.getErrorMsg());
                        } catch (ODIException e) {
                            showConfirmDialog("실패", "월렛 에러 : " + e.getErrorCode());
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
    }




    ////////////////////////////////////////////////////// OmniOneWallet SDk //////////////////////////////////////////////////////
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
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        } catch (Exception e) {
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        }
    }

    public void generateKeyAgreement() {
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
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        } catch (Exception e) {
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        }
    }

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


    public boolean isExistPinKey() {
        try {
            if (!keyManager.isSaved() || !keyManager.isKeyExist(Common.KEY_ID_PIN)) {
                return false;
            } else {
                return true;
            }
        }
        catch (NullPointerException e) {
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
            return false;
        } catch (Exception e) {
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
            return false;
        }
    }



    ////////////////////////////////////////////////////// Dialog //////////////////////////////////////////////////////
    public void showAccountDialog(String title, String message, String hint) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);

        EditText et = new EditText(this);
        et.setHint(hint);
        builder.setView(et);

        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                String account = et.getText().toString();
                probeDa(account);
            }
        });

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    public void showConfirmDialog(String title, String message) {
        DIDRegActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }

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

                showProgressBar();
                try {
                    if (pin == null || pin.equals("")) {
                        Toast.makeText(getApplicationContext(), "PIN을 입력하지 않아 1234로 설정됩니다", Toast.LENGTH_SHORT).show();
                        if (!isExistPinKey()) {
                            generatePinKey("1234");
                            registerDid("1234");
                        }
                    } else {
                        if (!isExistPinKey()) {
                            generatePinKey(pin);
                            registerDid(pin);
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

    public void showProgressBar() {
        DIDRegActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.showDialog();
            }
        });
    }

    public void closeProgressBar() {
        DIDRegActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                progressBar.closeDialog();
            }
        });
    }

    public void showDIDsRegSuccessDialog() {
        DIDRegActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                AlertDialog.Builder builder = new AlertDialog.Builder(DIDRegActivity.this);
                builder.setTitle("성공");
                builder.setMessage("DID 등록 성공");

                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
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
