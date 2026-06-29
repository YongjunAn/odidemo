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

public class VCBottomDialog  extends BottomSheetDialogFragment {
    private View view;


    public VCBottomDialog(){
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.bottom_sheet_vc, container,  false);

        TextView title = view.findViewById(R.id.title);
        TextView subTitle = view.findViewById(R.id.subTitle);
        Button button_issuer_init = view.findViewById(R.id.button_issuer_init);
        Button button_user_init = view.findViewById(R.id.button_user_init);



        button_issuer_init.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), IssuerInitVCActivity.class);
                startActivity(intent);
                dismiss();
            }
        });

        button_user_init.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), UserInitVCActivity.class);
                startActivity(intent);
                dismiss();
            }
        });



        return view;
    }
}
