package com.raoncorp.odi.demo.activity.setting;

import static com.raoncorp.odi.demo.config.Common.COMMON_URL;
import static com.raoncorp.odi.demo.config.Common.COMMON_URL_DEV;
import static com.raoncorp.odi.demo.config.Common.DAS_URL;
import static com.raoncorp.odi.demo.config.Common.DAS_URL_DEV;
import static com.raoncorp.odi.demo.config.Common.TENANT_URL;
import static com.raoncorp.odi.demo.config.Common.TENANT_URL_DEV;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.appcompat.widget.SwitchCompat;

import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.activity.did.DIDActivity;
import com.raoncorp.odi.demo.activity.vp.VPActivity;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raoncorp.odi.demo.utils.SharedPreferenceManager;
import com.raonsecure.odi.sdk.message.model.attach.OdiSelectTable;
import com.raonsecure.odi.wallet.didManager.DIDManager;
import com.raonsecure.odi.wallet.keyManager.KeyManager;
import com.raonsecure.odi.wallet.utility.ODIUtility;
import com.raonsecure.odi.wallet.utility.OmniObject;
import com.raonsecure.odi.wallet.vcmanager.VCManager;
import com.raonsecure.odi.wallet.vcmanager.data.vc.VerifiableCredential;

import org.checkerframework.checker.units.qual.A;
import org.w3c.dom.Text;

import java.sql.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SettingActivity extends AppCompatActivity {

    CustomAlertDialog customAlertDialog;
    KeyManager<OmniObject> keyManager;
    DIDManager<OmniObject> didManager;
    VCManager<OmniObject> vcManager;
    HostItem selectedHost;
    private int index = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        customAlertDialog = new CustomAlertDialog(this);
        keyManager = new KeyManager<>(getApplicationContext().getFilesDir().getPath(), Common.KEYMANAGER_WALLET, getApplicationContext());
        didManager = new DIDManager<>(getApplicationContext().getFilesDir().getPath(), Common.DIDMANAGER_WALLET, getApplicationContext());
        vcManager = new VCManager<>(getApplicationContext().getFilesDir().getPath(), Common.VCMANAGER_WALLET, getApplicationContext());

        index = AppPrefs.getHostStatus(getApplicationContext());
        TextView tvHostStatus = findViewById(R.id.tv_host_status);
        tvHostStatus.setText(String.valueOf(HostStatus.fromValue(index)));
        // Button - HOST 변경하기
        LinearLayoutCompat llHost = findViewById(R.id.ll_host);
        llHost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<HostItem> hostList = List.of(new HostItem(DAS_URL_DEV, COMMON_URL_DEV, TENANT_URL_DEV,"Dev\n(dev-did.omnione.net)"),
                                                    new HostItem(DAS_URL, COMMON_URL, TENANT_URL, "Stage\n(stage-did.omnione.net)"),
                                                    new HostItem("","","","Custom"));

                android.app.AlertDialog.Builder alertbuilder = new android.app.AlertDialog.Builder(SettingActivity.this);
                alertbuilder.setCancelable(true);
                alertbuilder.setTitle("HOST 설정");

                List<String> hostTitleList = new ArrayList<>();

                for (int i = 0; i < hostList.size(); i++) {
                    hostTitleList.add(hostList.get(i).title);
                }

                final String[] items = hostTitleList.toArray(new String[hostList.size()]);
                selectedHost = hostList.get(index);
                alertbuilder.setSingleChoiceItems(items, index, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        selectedHost = hostList.get(which);
                        index = which;
                    }
                });


                alertbuilder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if (selectedHost == null) {
                            showConfirmDialog("알림", "선택된 Kyc가 없습니다.");
                        } else {
                            HostStatus hostStatus = HostStatus.fromValue(index);
                            AppPrefs.setHostStatus(getApplicationContext(), hostStatus);
                            AppPrefs.setHostUrl(getApplicationContext(), selectedHost.dasUrl);
                            AppPrefs.setCommonUrl(getApplicationContext(), selectedHost.commonUrl);
                            AppPrefs.setTenantUrl(getApplicationContext(), selectedHost.tenantUrl);
                            tvHostStatus.setText(String.valueOf(hostStatus));

                            if(index == HostStatus.CUSTOM.getValue()){
                                Intent intent = new Intent(getApplicationContext(), HostSettingActivity.class);
                                startActivity(intent);
                            }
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
        });

        // Button - DID 등록 시 KYC 스킵
        SwitchCompat switchSkipKyc = findViewById(R.id.switch_skip_kyc_did_register);
        switchSkipKyc.setChecked(AppPrefs.getSkipKycDidRegister(this));
        switchSkipKyc.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                AppPrefs.setSkipKycDidRegister(getApplicationContext(), isChecked);
            }
        });

        // Button - 버전
        Button button_version = findViewById(R.id.button_version);
        button_version.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                customAlertDialog.showConfirmDialog("알림", ODIUtility.getVersion());
            }
        });


        // Button - 초기화
        Button button_init = findViewById(R.id.button_init);
        button_init.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SettingActivity.this.runOnUiThread(new Runnable() {
                    public void run() {
                        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(SettingActivity.this);
                        builder.setTitle("알림");
                        builder.setMessage("정말 초기화 하시겠습니까?");


                        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.dismiss();
                                try {
                                    if(vcManager.getAllCredentials() != null) {
                                        for (VerifiableCredential verifiableCredential : vcManager.getAllCredentials()) {
                                            String vcId = verifiableCredential.getId();
                                            SharedPreferenceManager.removeKey(getApplicationContext(), vcId);
                                        }
                                        vcManager.removeAllCredentials();
                                    }
                                    if(keyManager.getAllKeyList() != null) {
                                        keyManager.removeAllKeyList();
                                    }
                                    if(didManager.isMainDASet()) {
                                        didManager.deleteAllDocuments();
                                    }
                                    AppPrefs.setAppId(getApplicationContext(), UUID.randomUUID().toString());
                                    customAlertDialog.showConfirmDialog("알림", "초기화 성공");
                                } catch (NullPointerException e) {
                                    customAlertDialog.showConfirmDialog("실패", "초기화 실패\n" + e.getMessage());
                                } catch (Exception e) {
                                    customAlertDialog.showConfirmDialog("실패", "초기화 실패\n" + e.getMessage());
                                }

                            }
                        });

                        builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int whichButton) {
                                dialog.cancel();
                            }
                        });

                        android.app.AlertDialog alertDialog = builder.create();
                        alertDialog.show();
                    }
                });
            }
        });
    }

    public void showConfirmDialog(String title, String message) {
        SettingActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }

}

