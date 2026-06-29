package com.raoncorp.odi.demo.activity.etc;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import com.raoncorp.odi.demo.DemoException;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.utils.SharedPreferenceManager;
import com.raonsecure.odi.wallet.utility.OmniObject;
import com.raonsecure.odi.wallet.vcmanager.VCManager;
import com.raonsecure.odi.wallet.vcmanager.data.vc.VerifiableCredential;

import java.util.ArrayList;
import java.util.List;

public class VCDeleteFragment extends Fragment {

    VCManager<OmniObject> vcManager;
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
        return inflater.inflate(R.layout.fragment_vc_delete, container, false);

    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        vcManager = new VCManager<>(requireActivity().getApplicationContext().getFilesDir().getPath(), Common.VCMANAGER_WALLET, requireActivity().getApplicationContext());
        customAlertDialog = new CustomAlertDialog(requireContext());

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

        Button button_delete_all = view.findViewById(R.id.button_all);
        Button button_cancel = view.findViewById(R.id.button_cancel);
        Button button_complete = view.findViewById(R.id.button_complete);

        button_delete_all.setOnClickListener(v -> deleteAllVC());
        button_cancel.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        button_complete.setOnClickListener(v -> deleteCheckVC());
    }

    // VC 리스트 중 선택한 vc 삭제
    public void deleteCheckVC() {
        int index;
        index = list.getCheckedItemPosition(); // 리스트중 선택한 index 가져오기
        if (index != ListView.INVALID_POSITION) {
            try {
                showCancelableDialog("VC 삭제", "선택한 VC를 삭제하시겠습니까?", (dialogInterface, i) -> {
                    try {
                        vcManager.removeCredential(vcList.get(index).getId());
                        SharedPreferenceManager.removeKey(requireContext().getApplicationContext(), vcList.get(index).getId());
                    } catch (DemoException e) {
                        showConfirmDialog("실패", "에러 : " + e.getMessage());
                    } catch (Exception e) {
                        showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
                    }
                    getParentFragmentManager().popBackStack();
                });
            } catch (NullPointerException e) {
                showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
            } catch (Exception e) {
                showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
            }

        } else {
            // 리스트 중 아이템을 선택하지 않았을 경우
            showConfirmDialog("알림", "삭제할 VC를 선택하세요");
        }
    }

    // VC 전체 삭제
    public void deleteAllVC() {
        try {
            if (vcList != null && vcList.size() != 0) {
                List<String> vcIdlist = new ArrayList<>();
                List<VerifiableCredential> vcList = vcManager.getAllCredentials();
                for (VerifiableCredential verifiableCredential : vcList) {
                    vcIdlist.add(verifiableCredential.getId());
                }

                showCancelableDialog("VC 삭제", "모든 VC 삭제하시겠습니까?", (dialogInterface, i) -> {
                    getParentFragmentManager().popBackStack();
                    for (String vcId : vcIdlist) {
                        SharedPreferenceManager.removeKey(requireContext().getApplicationContext(), vcId);
                    }
                });

            } else {
                showConfirmDialog("실패", "삭제할 vc 없음");
            }
        } catch (NullPointerException e) {
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        } catch (Exception e) {
            showConfirmDialog("실패", "월렛 에러 : " + e.getMessage());
        }
    }

    public void showConfirmDialog(String title, String message) {
        requireActivity().runOnUiThread(() -> customAlertDialog.showConfirmDialog(title, message));
    }

    public void showCancelableDialog(String title, String message, DialogInterface.OnClickListener onClickListener) {
        requireActivity().runOnUiThread(() -> customAlertDialog.showCancelableDialog(title, message, onClickListener));
    }
}