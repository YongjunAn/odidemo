package com.raoncorp.odi.demo.activity.etc;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raonsecure.odi.wallet.didManager.DIDManager;
import com.raonsecure.odi.wallet.eoscommander.crypto.digest.Sha256;
import com.raonsecure.odi.wallet.keyManager.KeyManager;
import com.raonsecure.odi.wallet.utility.OmniObject;

public class EtcActivity extends AppCompatActivity {

    KeyManager<OmniObject> keyManager;
    DIDManager<OmniObject> didManager;
    CustomAlertDialog customAlertDialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_etc);

        customAlertDialog = new CustomAlertDialog(this);
        keyManager = new KeyManager<>(getApplicationContext().getFilesDir().getPath(), Common.KEYMANAGER_WALLET, getApplicationContext());
        didManager = new DIDManager<>(getApplicationContext().getFilesDir().getPath(), Common.DIDMANAGER_WALLET, getApplicationContext());


        // Button - VC LIST
        Button button_vc_list = findViewById(R.id.button_vc_list);
        button_vc_list.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), VCListActivity.class);
                startActivity(intent);
            }
        });


        // Button - PIN 변경
        Button button_pin = findViewById(R.id.button_pin);
        button_pin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(EtcActivity.this);
                builder.setTitle("Pin 변경");
                builder.setMessage("기존 Pin과 변경할 Pin을 입력하세요.");


                final EditText editText_oldPin = new EditText(EtcActivity.this);
                final EditText editText_newPin = new EditText(EtcActivity.this);

                editText_oldPin.setInputType(InputType.TYPE_CLASS_NUMBER);
                editText_newPin.setInputType(InputType.TYPE_CLASS_NUMBER);

                editText_oldPin.setHint("기존 Pin");
                editText_newPin.setHint("새로운 Pin");

                LinearLayout lay = new LinearLayout(EtcActivity.this);
                lay.setOrientation(LinearLayout.VERTICAL);
                lay.setPadding(30,0,30,0);
                lay.addView(editText_oldPin);
                lay.addView(editText_newPin);
                builder.setView(lay);

                builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {
                        //get the two inputs
                        String oldPin = editText_oldPin.getText().toString();
                        String newPin = editText_newPin.getText().toString();

                        try {
                            keyManager.changePin(Common.KEY_ID_PIN, Sha256.from(oldPin.getBytes()).getBytes(), Sha256.from(newPin.getBytes()).getBytes());
                            showConfirmDialog("성공", "Pin 변경 성공");
                        } catch (NullPointerException e) {
                            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                        } catch (Exception e) {
                            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                        }
                    }
                });

                builder.setNegativeButton("취소", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {
                        dialog.cancel();
                    }
                });
                builder.show();
            }
        });

        Button button_da = findViewById(R.id.button_da);
        button_da.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    if(!didManager.isMainDASet()){
                        showConfirmDialog("알림", "등록된 DA가 없습니다");
                    }else{
                        showConfirmDialog("사용자 da 정보", didManager.getMainDA());
                    }
                } catch (NullPointerException e) {
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                } catch (Exception e) {
                    showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                }
            }
        });
    }


    public void showConfirmDialog(String title, String message){
        EtcActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }


}

