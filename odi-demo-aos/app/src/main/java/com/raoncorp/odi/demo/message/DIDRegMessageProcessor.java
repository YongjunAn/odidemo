package com.raoncorp.odi.demo.message;

import android.content.Context;
import android.text.TextUtils;

import com.google.gson.Gson;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.models.info.EncryptionInfo;
import com.raoncorp.odi.demo.models.response.ProbeDaRes;
import com.raoncorp.odi.demo.models.response.RegisterDidRes;
import com.raoncorp.odi.demo.models.response.RequestDhRes;
import com.raoncorp.odi.demo.models.response.RequestDidRes;
import com.raoncorp.odi.demo.models.response.RequestDidResponseRes;
import com.raoncorp.odi.demo.models.response.ReserveDaRes;
import com.raoncorp.odi.demo.models.response.UpdateDidRes;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raonsecure.odi.sdk.message.OdiMessage;
import com.raonsecure.odi.sdk.message.builder.OdiEncryptedMessageBuilder;
import com.raonsecure.odi.sdk.message.builder.OdiMessageBuilder;
import com.raonsecure.odi.sdk.message.builder.PresentKycRequestBuilder;
import com.raonsecure.odi.sdk.message.builder.ProbeDaRequestBuilder;
import com.raonsecure.odi.sdk.message.builder.ProposeDidResponseRequestBuilder;
import com.raonsecure.odi.sdk.message.builder.RegisterDidRequestBuilder;
import com.raonsecure.odi.sdk.message.builder.RequestDidRequestBuilder;
import com.raonsecure.odi.sdk.message.builder.RequestDidResponseRequestBuilder;
import com.raonsecure.odi.sdk.message.builder.ReserveDaRequestBuilder;
import com.raonsecure.odi.sdk.message.builder.SelectKycRequestBuilder;
import com.raonsecure.odi.sdk.message.constant.OdiAppOsType;
import com.raonsecure.odi.sdk.message.constant.OdiMessageType;
import com.raonsecure.odi.sdk.message.model.attach.OdiEncryptedMessage;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseRequest;
import com.raonsecure.odi.sdk.message.model.request.PresentKycRequest;
import com.raonsecure.odi.sdk.message.model.request.ProbeDaRequest;
import com.raonsecure.odi.sdk.message.model.request.ProposeDidRequest;
import com.raonsecure.odi.sdk.message.model.request.ProposeDidResponseRequest;
import com.raonsecure.odi.sdk.message.model.request.RegisterDidRequest;
import com.raonsecure.odi.sdk.message.model.request.RequestDidRequest;
import com.raonsecure.odi.sdk.message.model.request.RequestDidResponseRequest;
import com.raonsecure.odi.sdk.message.model.request.ReserveDaRequest;
import com.raonsecure.odi.sdk.message.model.request.SelectKycRequest;
import com.raonsecure.odi.sdk.message.model.request.UpdateDidRequest;
import com.raonsecure.odi.wallet.exception.ODIException;

public class DIDRegMessageProcessor {

    public static String mTxId = "";
    public static String mCommandId = "";

    public static String kycTxId;



    public DIDRegMessageProcessor() {

    }

    public String proposeDid(Context context){
        ProposeDidRequest data = ProposeDidRequest.builder()
                .appId(AppPrefs.getAppId(context))
                .pushToken("AndroidToken") // FCM 을 통해 받아온 Token을 설정한다.
                .os(1) // OdiAppOsType.ANDROID.getNumber()
                .build();

        OdiBaseRequest<ProposeDidRequest> request = OdiMessage.builder().getProposeDidRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.PROPOSE_DID)
                .data(data)
                .build();


        return request.toJson();
    }


    public String proposeDidResponse(RequestDhRes requestDhRes){
        ProposeDidResponseRequest.ProposeDidResponseRequestBuilder dataBuilder = ProposeDidResponseRequest.builder()
                .dhId(requestDhRes.getData().getDhId()); // Assuming getData() returns an instance of ProposeDidResponseRequest.Data

        ProposeDidResponseRequestBuilder requestBuilder = OdiMessage.builder().getProposeDidResponseRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .txId(mTxId)
                .type(OdiMessageType.PROPOSE_DID_RESPONSE)
                .cmdId(mCommandId)
                .data(dataBuilder.build());

        OdiBaseRequest<ProposeDidResponseRequest> request = requestBuilder.build();

        return request.toJson();
    }

    public String requestDid() throws ODIException {
        RequestDidRequest.RequestDidRequestBuilder dataBuilder = RequestDidRequest.builder();

        RequestDidRequestBuilder requestBuilder = OdiMessage.builder().getRequestDidRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.REQUEST_DID)
                .txId(mTxId)
                .data(dataBuilder.build());

        OdiBaseRequest<RequestDidRequest> request = requestBuilder.build();
        String encodedEncData = MessageProcessor.getEncrypted(request.toJson());

        OdiEncryptedMessage encRequest = OdiMessage.builder().getOdiEncryptedMessageBuilder()
                .dhId(EncryptionInfo.dhId)
                .ciphertext(encodedEncData)
                .build();

        return encRequest.toJson();

    }

    public RequestDidRes requestDidRes(String res, String header) throws ODIException {
        String data;
        if(header.equals(MessageMode.ENCRYPTED.getMsg())) {
            data = MessageProcessor.getDecrypted(res);
        } else {
            data = res;
        }
        RequestDidRes requestDidRes = new Gson().fromJson(data, RequestDidRes.class);

        return requestDidRes;
    }

    public String requestDidResponse() throws ODIException {
        RequestDidResponseRequest data = RequestDidResponseRequest.builder().build();
        if (!TextUtils.isEmpty(kycTxId)) {
            RequestDidResponseRequest temp = RequestDidResponseRequest.builder()
                    .kycTxId(kycTxId)
                    .build();
            data = temp;
        }

        OdiMessageBuilder requestBuilder = OdiMessage.builder();
        RequestDidResponseRequestBuilder requestDidResponseRequestBuilder = requestBuilder.getRequestDidResponseRequestBuilder();
        OdiBaseRequest<RequestDidResponseRequest> request = requestDidResponseRequestBuilder
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.REQUEST_DID_RESPONSE)
                .txId(mTxId)
                .cmdId(mCommandId)
                .data(data)
                .build();


        String encodeEncData = MessageProcessor.getEncrypted(request.toJson());

        OdiMessageBuilder encRequestBuilder = OdiMessage.builder();
        OdiEncryptedMessage encRequest = encRequestBuilder.getOdiEncryptedMessageBuilder()
                .dhId(EncryptionInfo.dhId)
                .ciphertext(encodeEncData)
                .build();

        return encRequest.toJson();
    }

    public String selectKyc(String protoId, String commandId) throws ODIException {
        SelectKycRequest.SelectKycRequestBuilder dataBuilder = SelectKycRequest.builder();
        dataBuilder.protoId(protoId);
        SelectKycRequest data = dataBuilder.build();

        SelectKycRequestBuilder requestBuilder = OdiMessage.builder().getSelectKycRequestBuilder();
        requestBuilder.id(MessageProcessor.getMsgId());
        requestBuilder.type(OdiMessageType.SELECT_KYC);
        requestBuilder.cmdId(commandId);
        requestBuilder.data(data);
        OdiBaseRequest<SelectKycRequest> request = requestBuilder.build();

        String requestJson = request.toJson();
        String encodeEncData = MessageProcessor.getEncrypted(requestJson);

        OdiEncryptedMessageBuilder encRequestBuilder = OdiMessage.builder().getOdiEncryptedMessageBuilder();
        encRequestBuilder.dhId(EncryptionInfo.dhId);
        encRequestBuilder.ciphertext(encodeEncData);
        OdiEncryptedMessage encRequest = encRequestBuilder.build();

        return encRequest.toJson();
    }

    public RequestDidResponseRes requestDidResponseRes(String res, String header) throws ODIException {
        String data;
        if(header.equals(MessageMode.ENCRYPTED.getMsg())) {
            data = MessageProcessor.getDecrypted(res);
        } else {
            data = res;
        }

        RequestDidResponseRes requestDidResponseRes = new Gson().fromJson(data, RequestDidResponseRes.class);
        return requestDidResponseRes;
    }


    public String probeDa(String userId){
        ProbeDaRequest data = ProbeDaRequest.builder()
                .userId(userId) // Da의 account
                .build();

        OdiMessageBuilder requestBuilder = OdiMessage.builder();
        ProbeDaRequestBuilder probeDaRequestBuilder = requestBuilder.getProbeDaRequestBuilder();
        probeDaRequestBuilder.id(MessageProcessor.getMsgId())
                .type(OdiMessageType.PROBE_DA)
                .txId(mTxId)
                .data(data);

        return probeDaRequestBuilder.build().toJson();

    }


    public ProbeDaRes probeDaRes(String res, String header) throws ODIException {
        String data;
        if(header.equals(MessageMode.ENCRYPTED.getMsg())) {
            data = MessageProcessor.getDecrypted(res);
        } else {
            data = res;
        }

        ProbeDaRes probeDaRes = new Gson().fromJson(data, ProbeDaRes.class);
        return probeDaRes;
    }

    public String reserveDa(String userId){
        ReserveDaRequest data = ReserveDaRequest.builder()
                .userId(userId) // Da의 account
                .build();

        OdiMessageBuilder requestBuilder = OdiMessage.builder();
        ReserveDaRequestBuilder reserveDaRequestBuilder = requestBuilder.getReserveDaRequestBuilder();
        reserveDaRequestBuilder.id(MessageProcessor.getMsgId())
                .type(OdiMessageType.RESERVE_DA)
                .txId(mTxId)
                .data(data);


        return reserveDaRequestBuilder.build().toJson();
    }

    public ReserveDaRes reserveDaRes(String res, String header) throws ODIException {
        String data;
        if(header.equals(MessageMode.ENCRYPTED.getMsg())) {
            data = MessageProcessor.getDecrypted(res);
        } else {
            data = res;
        }

        ReserveDaRes reserveDaRes = new Gson().fromJson(data, ReserveDaRes.class);
        return reserveDaRes;
    }

    public String registerDid(String did, String encodedDidDoc) throws ODIException {
        RegisterDidRequest data = RegisterDidRequest.builder()
                .da(did)
                .diddoc(encodedDidDoc)
                .build();

        OdiMessageBuilder requestBuilder = OdiMessage.builder();
        RegisterDidRequestBuilder registerDidRequestBuilder = requestBuilder.getRegisterDidRequestBuilder();
        registerDidRequestBuilder.id(MessageProcessor.getMsgId())
                .type(OdiMessageType.REGISTER_DID)
                .txId(mTxId)
                .data(data);

        String request = registerDidRequestBuilder.build().toJson();


        String encodeEncData = MessageProcessor.getEncrypted(request);

        OdiMessageBuilder encRequestBuilder = OdiMessage.builder();
        OdiEncryptedMessageBuilder odiEncryptedMessageBuilder = encRequestBuilder.getOdiEncryptedMessageBuilder();
        odiEncryptedMessageBuilder.dhId(EncryptionInfo.dhId)
                .ciphertext(encodeEncData);


        return odiEncryptedMessageBuilder.build().toJson();

    }

    public RegisterDidRes registerDidRes(String res, String header) throws ODIException {
        String data;
        if(header.equals(MessageMode.ENCRYPTED.getMsg())) {
            data = MessageProcessor.getDecrypted(res);
        } else {
            data = res;
        }

        RegisterDidRes registerDidRes = new Gson().fromJson(data, RegisterDidRes.class);
        return registerDidRes;
    }


    public String updateDid(String did, String encodedDidDoc) throws ODIException {
        UpdateDidRequest data = UpdateDidRequest.builder()
                .da(did)
                .diddoc(encodedDidDoc)
                .build();

        String msgId = MessageProcessor.getMsgId();

        OdiBaseRequest<UpdateDidRequest> request = OdiMessage.builder().getUpdateDidDocRequestBuilder()
                .id(msgId)
                .txId(mTxId)
                .type(OdiMessageType.UPDATE_DID)
                .data(data)
                .build();

        String encodeEncData = MessageProcessor.getEncrypted(request.toJson());

        OdiEncryptedMessage encRequest = OdiMessage.builder().getOdiEncryptedMessageBuilder()
                .dhId(EncryptionInfo.dhId)
                .ciphertext(encodeEncData)
                .build();

        return encRequest.toJson();

    }

    public UpdateDidRes updateDidRes(String res, String header) throws ODIException {
        String data;
        if(header.equals(MessageMode.ENCRYPTED.getMsg())) {
            data = MessageProcessor.getDecrypted(res);
        } else {
            data = res;
        }

        UpdateDidRes updateDidRes = new Gson().fromJson(data, UpdateDidRes.class);
        return updateDidRes;
    }

    public String presentKyc() throws ODIException {
        PresentKycRequest.PresentKycRequestBuilder dataBuilder = PresentKycRequest.builder()
                .kycTxId(kycTxId);

        PresentKycRequestBuilder requestBuilder = OdiMessage.builder().getPresentKycRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.PRESENT_KYC_OAUTH)
                .data(dataBuilder.build());

        OdiBaseRequest<PresentKycRequest> request = requestBuilder.build();
        return request.toJson();
    }
}
