package com.raoncorp.odi.demo.activity.etc;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.http.HttpUtil;
import com.raoncorp.odi.demo.http.HttpUtilRes;
import com.raoncorp.odi.demo.message.MessageProcessor;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseResponse;
import com.raonsecure.odi.sdk.message.model.response.GetVcMetaResponse;
import com.raonsecure.odi.sdk.message.model.response.GetVcMetasResponse;
import com.raonsecure.odi.wallet.utility.OmniObject;
import com.raonsecure.odi.wallet.vcmanager.VCManager;
import com.raonsecure.odi.wallet.vcmanager.data.vc.VerifiableCredential;

import java.util.ArrayList;
import java.util.List;

public class VCStatusFragment extends Fragment {

    VCManager<OmniObject> vcManager;
    MessageProcessor messageProcessor;
    HttpUtil httpUtil;
    CustomAlertDialog customAlertDialog;
    List<VerifiableCredential> vcList;
    ArrayList<String> items;
    ArrayAdapter<String> adapter;
    ListView list;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_vc_status, container, false);

    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        vcManager = new VCManager<>(requireActivity().getApplicationContext().getFilesDir().getPath(), Common.VCMANAGER_WALLET, requireActivity().getApplicationContext());
        customAlertDialog = new CustomAlertDialog(requireContext());
        messageProcessor = new MessageProcessor();
        httpUtil = HttpUtil.getInstance();

        list = view.findViewById(R.id.listview_vc_list);

        try {
            vcList = vcManager.getAllCredentials();
            items = new ArrayList<String>();

            if (vcList != null) {
                for (int i = 0; i < vcList.size(); i++) {
                    String substringVcId = vcList.get(i).getId().split("-")[0];
                    String shortVcId = vcList.get(i).getSchema().getName() + " (" + substringVcId + ")";
                    items.add(shortVcId);
                }
            }
        } catch (NullPointerException e) {
            showConfirmDialog("실패", "월렛 에러 (Null) : " + e.getMessage());
        } catch (Exception e) {
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        }


        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_single_choice, items);
        list.setAdapter(adapter);
        list.setChoiceMode(ListView.CHOICE_MODE_SINGLE);

        Button button_get_status_all = view.findViewById(R.id.button_all);
        Button button_cancel = view.findViewById(R.id.button_cancel);
        Button button_complete = view.findViewById(R.id.button_complete);

        button_get_status_all.setOnClickListener(v -> getVcStatusAll());
        button_cancel.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        button_complete.setOnClickListener(v -> getVcStatus());
    }

    public void getVcStatusAll() {
        new Thread(() -> {
            try {
                if (vcList != null && vcList.size() != 0) {
                    List<String> vcIdlist = new ArrayList<>();
                    List<VerifiableCredential> vcList = vcManager.getAllCredentials();
                    for (VerifiableCredential verifiableCredential : vcList) {
                        vcIdlist.add(verifiableCredential.getId());
                    }

                    String getVcMetas = messageProcessor.getVcMetasRequest(vcIdlist);
                    HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getCommonUrl(requireContext().getApplicationContext()) + "/v1/get-vcmetas", getVcMetas, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    OdiBaseResponse odiBaseResponse = new Gson().fromJson(res, OdiBaseResponse.class);
                    String data = new Gson().toJson(odiBaseResponse.getData());
                    GetVcMetasResponse getVcMetaResponse = new Gson().fromJson(data, GetVcMetasResponse.class);

                    StringBuilder result = new StringBuilder();
                    for (int i = 0; i < getVcMetaResponse.getVcMetas().size(); i++) {
                        String vcStatus = getVcMetaResponse.getVcMetas().get(i).getStatus();
                        String substringVcId = getVcMetaResponse.getVcMetas().get(i).getId().split("-")[0];
                        String shortVcId = getVcMetaResponse.getVcMetas().get(i).getSchema().getName() + " (" + substringVcId + ")";
                        result.append(shortVcId).append(" : ").append(vcStatus).append("\n");
                    }

                    if (getVcMetaResponse.getNotFoundVcIds() != null && !getVcMetaResponse.getNotFoundVcIds().isEmpty()) {
                        result.append("\nnot found vcIds : ").append(getVcMetaResponse.getNotFoundVcIds().toString());
                    }

                    showConfirmDialog("VC 상태조회", result.toString());

                } else {
                    showConfirmDialog("실패", "조회할 VC가 없음");
                }
            } catch (NullPointerException e) {
                showConfirmDialog("알림", e.getMessage());

            } catch (Exception e) {
                showConfirmDialog("알림", e.getMessage());

            }
        }).start();
    }

    public void getVcStatus() {
        int index;
        index = list.getCheckedItemPosition(); // 리스트중 선택한 index 가져오기
        if (index != ListView.INVALID_POSITION) {
            new Thread(() -> {
                try {
                    String vcId = vcList.get(index).getId();
                    String getVcMeta = messageProcessor.getVcMetaRequest(vcId);

                    HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getCommonUrl(requireContext().getApplicationContext()) + "/v1/get-vcmeta", getVcMeta, MessageMode.PLAIN.getMsg());
                    String res = httpUtilRes.getResponse();
                    System.out.println(res);

                    OdiBaseResponse odiBaseResponse = new Gson().fromJson(res, OdiBaseResponse.class);
                    String data = new Gson().toJson(odiBaseResponse.getData());
                    GetVcMetaResponse getVcMetaResponse = new Gson().fromJson(data, GetVcMetaResponse.class);
                    String vcStatus = getVcMetaResponse.getStatus();
                    showConfirmDialog("알림", "status : " + vcStatus);
                } catch (NullPointerException e) {
                    showConfirmDialog("알림", e.getMessage());

                } catch (Exception e) {
                    showConfirmDialog("알림", e.getMessage());

                }
            }).start();

        } else {
            // 리스트 중 아이템을 선택하지 않았을 경우
            showConfirmDialog("알림", "삭제할 VC를 선택하세요");
        }
    }

    public void showConfirmDialog(String title, String message) {
        requireActivity().runOnUiThread(() -> customAlertDialog.showConfirmDialog(title, message));
    }
}