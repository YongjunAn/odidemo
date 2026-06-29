package com.raoncorp.odi.demo.activity.setting;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raoncorp.odi.demo.utils.SharedPreferenceManager;
import com.raonsecure.odi.wallet.didManager.DIDManager;
import com.raonsecure.odi.wallet.keyManager.KeyManager;
import com.raonsecure.odi.wallet.utility.ODIUtility;
import com.raonsecure.odi.wallet.utility.OmniObject;
import com.raonsecure.odi.wallet.vcmanager.VCManager;

import java.util.UUID;

public class HostSettingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_host_setting);

        EditText etDasUrl = findViewById(R.id.et_das_url);
        etDasUrl.setText(AppPrefs.getHostUrl(getApplicationContext()));

        EditText etCommonUrl = findViewById(R.id.et_common_url);
        etCommonUrl.setText(AppPrefs.getCommonUrl(getApplicationContext()));

        EditText etTenantUrl = findViewById(R.id.et_tenant_url);
        etTenantUrl.setText(AppPrefs.getTenantUrl(getApplicationContext()));

        Button btnSave = findViewById(R.id.btn_save);
        btnSave.setEnabled(!etDasUrl.getText().toString().isEmpty() && !etCommonUrl.getText().toString().isEmpty());

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnSave.setEnabled(!etDasUrl.getText().toString().isEmpty() && !etCommonUrl.getText().toString().isEmpty());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        };

        etDasUrl.addTextChangedListener(textWatcher);
        etCommonUrl.addTextChangedListener(textWatcher);
        etTenantUrl.addTextChangedListener(textWatcher);

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AppPrefs.setHostUrl(getApplicationContext(), etDasUrl.getText().toString());
                AppPrefs.setCommonUrl(getApplicationContext(), etCommonUrl.getText().toString());
                AppPrefs.setTenantUrl(getApplicationContext(), etTenantUrl.getText().toString());
                finish();
            }
        });

    }
}

