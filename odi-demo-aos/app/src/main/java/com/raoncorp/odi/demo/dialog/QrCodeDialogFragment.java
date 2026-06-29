package com.raoncorp.odi.demo.dialog;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.gson.Gson;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.raoncorp.odi.demo.DemoException;
import com.raoncorp.odi.demo.R;
import com.raonsecure.odi.sdk.message.model.attach.OdiIvpQrCpmMessage;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class QrCodeDialogFragment extends DialogFragment {

//    private static final long INITIAL_TIME_MS = 30000; // 30초
    private static final long COUNTDOWN_INTERVAL = 1000; // 1초 간격

    private TextView tvTimer;
    private ImageView imgQrCode;
    private Button btnRefresh;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 0;

    private static final String ARG_QR_STRING = "QR_STRING"; // Bundle 키 정의
    private String qrData;
    private View qrContainer;
    private QrCodeUpdateListener updateListener;

    // 1. 다이얼로그 -> Activity 요청
    public interface QrCodeUpdateListener {
        void onQrRefreshRequested();
    }

    public static QrCodeDialogFragment newInstance(String qrString, QrCodeUpdateListener listener) {
        QrCodeDialogFragment fragment = new QrCodeDialogFragment();
        fragment.updateListener = listener;
        Bundle args = new Bundle();
        args.putString(ARG_QR_STRING, qrString); // Bundle에 데이터 저장
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 타이틀바 제거
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        }

        if (getArguments() != null) {
            qrData = getArguments().getString(ARG_QR_STRING);
        } else {
            // 데이터가 없을 경우 처리 (예: 기본값 설정 또는 오류 로그)
            qrData = "Default_Error_Data";
        }

        return inflater.inflate(R.layout.dialog_qr_code, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        qrContainer = view.findViewById(R.id.ll_qr_container);
        tvTimer = view.findViewById(R.id.tv_timer);
        imgQrCode = view.findViewById(R.id.img_qr_code);
        btnRefresh = view.findViewById(R.id.btn_refresh);

        // 초기 QR 코드 생성 및 타이머 시작
        updateQrCodeImage(qrData);

        // 갱신 버튼 클릭 이벤트 설정
        btnRefresh.setOnClickListener(v -> {
            // 타이머 재시작
//            resetTimer();
            if (updateListener != null) {
                // Activity의 서버 통신 시작을 요청
                updateListener.onQrRefreshRequested();
            }
        });

        // 레이아웃이 측정된 후 실행되도록 ViewTreeObserver를 사용
        qrContainer.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                // 1. 측정된 너비(픽셀)를 가져옵니다.
                int width = qrContainer.getWidth();

                // 2. 높이를 너비와 동일하게 설정합니다.
                qrContainer.getLayoutParams().height = width;

                // 3. 레이아웃을 다시 그리도록 요청합니다.
                qrContainer.requestLayout();

                // 리스너 중복 실행 방지 (API 레벨에 따라 제거)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.JELLY_BEAN) {
                    qrContainer.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                } else {
                    qrContainer.getViewTreeObserver().removeGlobalOnLayoutListener(this);
                }
            }
        });
    }

    private void generateAndDisplayQrCode(String data) {
        try {
            MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
            BitMatrix bitMatrix = multiFormatWriter.encode(
                    data,
                    BarcodeFormat.QR_CODE,
                    700, // 너비 (pixels)
                    700  // 높이 (pixels)
            );

            // BitMatrix를 Bitmap으로 변환 (zxing-android-embedded 라이브러리의 BarcodeEncoder 사용 예)
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);

            imgQrCode.setImageBitmap(bitmap);
            imgQrCode.setAlpha(1.0f); // 활성화 상태
        } catch (WriterException e) {
            Toast.makeText(requireContext(), "올바르지 않은 QR", Toast.LENGTH_SHORT).show();
        }
    }

    public void updateQrCodeImage(String strQr) {
        generateAndDisplayQrCode(strQr);
        btnRefresh.setEnabled(true);
        //
        OdiIvpQrCpmMessage odiIvpQrCpmMessage = new Gson().fromJson(strQr, OdiIvpQrCpmMessage.class);
        String expireDate = odiIvpQrCpmMessage.getExpireDate();
        //
        timeLeftInMillis = getStrUTC0RemainTime(expireDate);
        updateCountDownText();
        resetTimer();
    }

    public long getStrUTC0RemainTime(String strExpireDate){
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS'Z'");
        simpleDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            // 만료시간
            Date expireDate = simpleDateFormat.parse(strExpireDate);
            // 현재시간
            Date currentDate = new Date(System.currentTimeMillis());
            return (expireDate.getTime() - currentDate.getTime());
        } catch (ParseException e) {
            Toast.makeText(requireContext(), "올바르지 않은 날짜포맷", Toast.LENGTH_SHORT).show();
        }
        return 0;
    }

    // --- 타이머 관련 메소드 ---
    public void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, COUNTDOWN_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }

            @Override
            public void onFinish() {
                timeLeftInMillis = 0;
                updateCountDownText();
                expireQrCode(); // 타이머 종료 시 QR 비활성화
            }
        }.start();
    }

    private void updateCountDownText() {
        int min = (int) (timeLeftInMillis / 1000 / 60);
        int seconds = (int) (timeLeftInMillis / 1000 % 60);
        String timeLeftFormatted = String.format(Locale.getDefault(), "유효기간  %02d:%02d", min, seconds);
        tvTimer.setText(timeLeftFormatted);
    }

    private void expireQrCode() {
        imgQrCode.setVisibility(View.GONE);
        tvTimer.setText("유효기간  00:00");
        btnRefresh.setEnabled(true); // 만료되어도 갱신 버튼은 누를 수 있도록 설정
    }

    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        imgQrCode.setVisibility(View.VISIBLE);
        startTimer();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // 메모리 누수 방지를 위해 다이얼로그가 닫힐 때 타이머 취소
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }


}
