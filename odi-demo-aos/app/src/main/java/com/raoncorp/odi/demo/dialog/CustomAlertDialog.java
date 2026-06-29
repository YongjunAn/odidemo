package com.raoncorp.odi.demo.dialog;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.widget.EditText;

public class CustomAlertDialog {

    Context context;

    private AlertDialog.Builder builder;


    public CustomAlertDialog(Context context) {
        this.context = context;
    }

    public void showConfirmDialog(String title, String message) {
        builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(message);


        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();

            }
        });


        AlertDialog alertDialog = builder.create();
        alertDialog.show();

    }

    public void showConfirmDialog(String title, String message, DialogInterface.OnClickListener onClickListener) {
        builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton("확인", onClickListener);
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    public void showCancelableDialog(String title, String message, DialogInterface.OnClickListener onClickListener) {
        builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton("확인", onClickListener);
        builder.setCancelable(true);
        builder.setNegativeButton("취소", (dialogInterface, i) -> dialogInterface.dismiss());
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    public void showInsertDialog(String title, String message, String hint) {
        builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(message);

        EditText et = new EditText(context);
        et.setHint(hint);
        builder.setView(et);


        builder.setPositiveButton("확인", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                et.getText().toString();

            }
        });


        AlertDialog alertDialog = builder.create();
        alertDialog.show();

    }

}
