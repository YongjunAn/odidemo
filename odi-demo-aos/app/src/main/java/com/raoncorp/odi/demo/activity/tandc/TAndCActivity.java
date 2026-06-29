package com.raoncorp.odi.demo.activity.tandc;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.raoncorp.odi.demo.DemoException;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.http.HttpUtil;
import com.raoncorp.odi.demo.http.HttpUtilException;
import com.raonsecure.odi.wallet.utility.OmniObject;
import com.raonsecure.odi.wallet.vcmanager.VCManager;
import com.raonsecure.odi.wallet.vcmanager.data.vc.Claim;
import com.raonsecure.odi.wallet.vcmanager.data.vc.VerifiableCredential;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

public class TAndCActivity extends AppCompatActivity {

    private HttpUtil httpUtil = HttpUtil.getInstance();
    private CustomAlertDialog customAlertDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_terms_and_conditions);

        Button btnGetTermsAndConditionsAgree = findViewById(R.id.btn_get_terms_and_conditions_agree);
        btnGetTermsAndConditionsAgree.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = null;
                try {
                    url = requestTermsAndConditionUrl();
                } catch (DemoException e) {
                    showConfirmDialog("에러", e.getMessage());
                }

                /**
                 * QR CPM
                 * 1. VC선택 및 상태조회
                 * 2. 선택된 VC로부터 값 추출
                 *  - issuerName : issuer > name
                 *  - schemaName : schema > name
                 *  - claims : credentialSubject > claims > caption 전체 목록
                 * 3. 고정값
                 *   - spName : "(주)라온시큐어"
                 */
                /**
                 * QR MPM
                 * 1. query-ivp 요청
                 * 2. query-ivp 응답값으로 부터 추출
                 *  - spName : data > spName
                 * 3. 선택한 VC로 부터 추출
                 *  - issuerName : issuer > name
                 *  - schemaName : schema > name
                 *  - claims : credentialSubject > claims > caption 전체 목록
                 */

                String issuerName = "증명서 발급 기관명";
                String spName = "(주)라온시큐어";
                String schemaName = "증명서명";
                ArrayList<String> claims = new ArrayList<>(Arrays.asList("나이", "생년월일", "회사명", "성명", "역할", "성별", "portrait", "PDF"));

                Intent intent = new Intent(getApplicationContext(), TAndCWebViewActivity.class);
                intent.putExtra("url", url);
                intent.putExtra("issuerName", issuerName);
                intent.putExtra("spName", spName);
                intent.putExtra("schemaName", schemaName);
                intent.putStringArrayListExtra("claims", claims);

                startActivity(intent);
            }
        });
    }

    private String requestTermsAndConditionUrl() throws DemoException {
        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
            try {
                String response = httpUtil.getJson("https://das.did.omnione.net/service/das/info/terms/link");
                System.out.println(response);
                JSONObject jsonObject = new JSONObject(response);
                JSONObject dataObj = jsonObject.getJSONObject("data");
                JSONArray termList = dataObj.getJSONArray("termList");

                for (int i = 0; i < termList.length(); i++) {
                    JSONObject o = (JSONObject) termList.get(i);
                    if (o.getString("type").equals("THIRD_PARTY_INFO_CONSENT")) {
                        return o.getString("url");
                    }
                }
                return null;
            } catch (HttpUtilException | JSONException e) {
                throw new CompletionException(e.getMessage(), e.getCause());
            }
        });
        try {
            return future.get();
        } catch (ExecutionException | InterruptedException e) {
            throw new DemoException(e.getMessage());
        }
    }

    public void showConfirmDialog(String title, String message) {
        runOnUiThread(new Runnable() {
            public void run() {
                customAlertDialog.showConfirmDialog(title, message);
            }
        });
    }
}
