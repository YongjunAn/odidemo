package com.raoncorp.odi.demo.activity.etc;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.dialog.CustomAlertDialog;
import com.raoncorp.odi.demo.utils.PrettyJson;
import com.raonsecure.odi.wallet.utility.OmniObject;
import com.raonsecure.odi.wallet.vcmanager.VCManager;
import com.raonsecure.odi.wallet.vcmanager.data.vc.VerifiableCredential;

import java.util.ArrayList;
import java.util.List;

public class VCListFragment extends Fragment {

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
        return inflater.inflate(R.layout.fragment_vc_list, container, false);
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

        adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, items);
        list.setAdapter(adapter);

        // 선택할 수 있는 vc list에서 각 항목 item 선택 시 listener
        AdapterView.OnItemClickListener mItemClickListener = (parent, view1, position, id) -> {
            VerifiableCredential vc = vcList.get(position);
            showConfirmDialog("vc", PrettyJson.toPrettyFormat(vc.toJson()));
        };
        list.setOnItemClickListener(mItemClickListener);

        VCDeleteFragment vcDeleteFragment = new VCDeleteFragment();
        VCStatusFragment vcStatusFragment = new VCStatusFragment();

        Button button_vc_delete = view.findViewById(R.id.button_vc_delete);
        Button button_vc_status = view.findViewById(R.id.button_vc_status);

        button_vc_delete.setOnClickListener(v -> getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, vcDeleteFragment)
                .addToBackStack(null)
                .commit());

        button_vc_status.setOnClickListener(v -> getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, vcStatusFragment)
                .addToBackStack(null)
                .commit());
    }

    public void showConfirmDialog(String title, String message) {
        requireActivity().runOnUiThread(() -> customAlertDialog.showConfirmDialog(title, message));
    }
}