package com.raoncorp.odi.demo.dialog;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.raoncorp.odi.demo.R;
import com.raoncorp.odi.demo.activity.vc.IssuerInitVCActivity;
import com.raoncorp.odi.demo.activity.vc.UserInitVCActivity;
import com.raoncorp.odi.demo.activity.vp.VPActivity;
import com.raoncorp.odi.demo.activity.vp.VPQrCpmActivity;

public class VPBottomDialog extends BottomSheetDialogFragment {
    private View view;

    public VPBottomDialog() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.bottom_sheet_vp, container, false);

        Button btnQrMpm = view.findViewById(R.id.btn_qr_mpm);
        Button btnQrCpm = view.findViewById(R.id.btn_qr_cpm);

        btnQrMpm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), VPActivity.class);
                startActivity(intent);
                dismiss();
            }
        });

        btnQrCpm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), VPQrCpmActivity.class);
                startActivity(intent);
                dismiss();
            }
        });

        return view;
    }
}
