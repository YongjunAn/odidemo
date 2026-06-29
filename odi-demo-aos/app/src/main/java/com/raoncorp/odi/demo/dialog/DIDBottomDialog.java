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
import com.raoncorp.odi.demo.activity.did.DIDRegActivity;
import com.raoncorp.odi.demo.activity.did.DIDUpdateActivity;

public class DIDBottomDialog extends BottomSheetDialogFragment {
    private View view;

    String did;

    public DIDBottomDialog(String did){
        this.did = did;
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.bottom_sheet_did, container,  false);

        TextView title = view.findViewById(R.id.title);
        TextView subTitle = view.findViewById(R.id.subTitle);
        Button button1 = view.findViewById(R.id.button_1);
        Button button2 = view.findViewById(R.id.button_2);


        button1.setText("기존 did 사용\n" + did);


        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    Intent intent = new Intent(getActivity(), DIDUpdateActivity.class);
                    intent.putExtra("did", did);
                    startActivity(intent);

            }
        });

        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    Intent intent = new Intent(getActivity(), DIDRegActivity.class);
                    startActivity(intent);
            }
        });



        return view;
    }
}
