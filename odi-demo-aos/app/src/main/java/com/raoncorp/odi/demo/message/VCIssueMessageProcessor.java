package com.raoncorp.odi.demo.message;

import android.content.Context;
import android.text.TextUtils;

import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.models.info.EncryptionInfo;
import com.raoncorp.odi.demo.models.response.ProposeDidauthRes;
import com.raoncorp.odi.demo.utils.SharedPreferenceManager;
import com.raonsecure.odi.sdk.message.OdiMessage;
import com.raonsecure.odi.sdk.message.builder.OdiEncryptedMessageBuilder;
import com.raonsecure.odi.sdk.message.builder.OdiMessageBuilder;
import com.raonsecure.odi.sdk.message.builder.SelectKycRequestBuilder;
import com.raonsecure.odi.sdk.message.constant.OdiDhEciesType;
import com.raonsecure.odi.sdk.message.constant.OdiMessageType;
import com.raonsecure.odi.sdk.message.model.attach.OdiEncryptedMessage;
import com.raonsecure.odi.sdk.message.model.attach.OdiProof;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseRequest;
import com.raonsecure.odi.sdk.message.model.request.GetDidDocRequest;
import com.raonsecure.odi.sdk.message.model.request.ProposeDidAuthRequest;
import com.raonsecure.odi.sdk.message.model.request.ProposeIvcRequest;
import com.raonsecure.odi.sdk.message.model.request.ProposeIvcResponseRequest;
import com.raonsecure.odi.sdk.message.model.request.QueryIvcIssuerInitRequest;
import com.raonsecure.odi.sdk.message.model.request.QueryIvcUserInitRequest;
import com.raonsecure.odi.sdk.message.model.request.RequestDidAuthRequest;
import com.raonsecure.odi.sdk.message.model.request.RequestIvcRequest;
import com.raonsecure.odi.sdk.message.model.request.RequestIvcResponseRequest;
import com.raonsecure.odi.sdk.message.model.request.SelectKycRequest;
import com.raonsecure.odi.wallet.exception.ODIException;
import com.raonsecure.odi.wallet.keyManager.keyData.SignatureInfo;

import java.time.Instant;

public class VCIssueMessageProcessor {
    public static String mTxId = "";
    public static String mCommandId = "";
    public static String kycTxId;

    public static String mOfferId = "";


    public String queryIvc(String identifier, OdiMessageType odiMessageType){
        String request = "";
        if(odiMessageType.equals(OdiMessageType.QUERY_IVC_USER_INIT)) {
            QueryIvcUserInitRequest dataUser = QueryIvcUserInitRequest.builder()
                    .schemaId(identifier)
                    .build();

            OdiMessageBuilder requestUserBuilder = OdiMessage.builder();
            OdiBaseRequest<QueryIvcUserInitRequest> requestUser = requestUserBuilder.getQueryIvcUserInitRequestBuilder()
                    .data(dataUser)
                    .id(MessageProcessor.getMsgId())
                    .type(OdiMessageType.QUERY_IVC_USER_INIT)
                    .data(dataUser)
                    .build();
            request = requestUser.toJson();
        } else if(odiMessageType.equals(OdiMessageType.QUERY_IVC_ISSUER_INIT)){
            QueryIvcIssuerInitRequest data = QueryIvcIssuerInitRequest.builder()
                    .offerId(mOfferId)
                    .build();

            OdiMessageBuilder requestUserBuilder = OdiMessage.builder();
            OdiBaseRequest<QueryIvcIssuerInitRequest> requestIssuer = requestUserBuilder.getQueryIvcIssuerInitRequestBuilder()
                    .data(data)
                    .id(MessageProcessor.getMsgId())
                    .type(OdiMessageType.QUERY_IVC_ISSUER_INIT)
                    .build();

            request = requestIssuer.toJson();
        }

        return request;
    }



    public String proposeIvc(Context context, String txId){
        String appId = SharedPreferenceManager.getString(context, Common.APP_ID);

        ProposeIvcRequest data = ProposeIvcRequest.builder()
                .appId(appId)
                .build();

        OdiBaseRequest<ProposeIvcRequest> request = OdiMessage.builder().getProposeIvcRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.PROPOSE_IVC)
                .txId(txId)
                .data(data)
                .build();

        return request.toJson();
    }

    public String getDidDoc(String da){
        GetDidDocRequest data = GetDidDocRequest.builder()
                .da(da)
                .build();

        OdiBaseRequest<GetDidDocRequest> request = OdiMessage.builder().getRequestDidDocRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.GET_DIDDOC)
                .data(data)
                .build();

       return request.toJson();
    }


    public String proposeDidAuth(String commandId){
        ProposeDidAuthRequest data = ProposeDidAuthRequest.builder()
                .authTxId(mTxId)
                .build();

        OdiBaseRequest<ProposeDidAuthRequest> request = OdiMessage.builder().getProposeDidAuthRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.PROPOSE_DIDAUTH)
                .cmdId(commandId)
                .data(data)
                .build();

        return request.toJson();
    }

    public OdiBaseRequest<RequestDidAuthRequest> requestDidauth_source(ProposeDidauthRes proposeDidauthRes, String da){
        RequestDidAuthRequest data = RequestDidAuthRequest.builder()
                .nonce(proposeDidauthRes.getData().getNonce())
                .build();

        OdiProof proof = OdiProof.builder()
                .created(Instant.now().toString())
                .build();

        OdiBaseRequest<RequestDidAuthRequest> request = OdiMessage.builder().getRequestDidAuthRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.REQUEST_DIDAUTH)
                .txId(proposeDidauthRes.getTxId())
                .signer(da)
                .data(data)
                .proof(proof)
                .build();

        return request;
    }

    public String requestDidAuth(OdiBaseRequest<RequestDidAuthRequest> request, ProposeDidauthRes proposeDidauthRes, SignatureInfo signatureInfo, String da){
        OdiProof proofSinged = OdiProof.builder()
                .created(request.getProof().getCreated())
                .kid(da + "#" + Common.KEY_ID_PIN)
                .signature(signatureInfo.getSignature())
                .sigType(OdiDhEciesType.CURVE_TYPE.SECP_256_R1.getCurveType())
                .build();

        OdiBaseRequest<RequestDidAuthRequest> request2 = OdiMessage.builder().getRequestDidAuthRequestBuilder()
                .id(request.getId())
                .type(OdiMessageType.REQUEST_DIDAUTH)
                .txId(proposeDidauthRes.getTxId())
                .signer(da)
                .data(request.getData())
                .proof(proofSinged)
                .build();

        return request2.toJson();
    }

    public String proposeIvcResponse(String dhId) throws ODIException {
        String plain_request = "";
        if(TextUtils.isEmpty(dhId)){
            ProposeIvcResponseRequest data = ProposeIvcResponseRequest.builder().build();

            OdiBaseRequest<ProposeIvcResponseRequest> request = OdiMessage.builder().getProposeIvcResponseRequestBuilder()
                    .id(MessageProcessor.getMsgId())
                    .type(OdiMessageType.PROPOSE_IVC_RESPONSE)
                    .txId(mTxId)
                    .cmdId(mCommandId)
                    .data(data)
                    .build();

            return request.toJson();
        } else {
            ProposeIvcResponseRequest data = ProposeIvcResponseRequest.builder()
                    .dhId(dhId)
                    .build();


            OdiBaseRequest<ProposeIvcResponseRequest> request = OdiMessage.builder().getProposeIvcResponseRequestBuilder()
                    .id(MessageProcessor.getMsgId())
                    .type(OdiMessageType.PROPOSE_IVC_RESPONSE)
                    .txId(mTxId)
                    .cmdId(mCommandId)
                    .data(data)
                    .build();

            plain_request = request.toJson();

            String encodeEncData = MessageProcessor.getEncrypted(plain_request);

            OdiEncryptedMessage encRequest = OdiMessage.builder().getOdiEncryptedMessageBuilder()
                    .dhId(dhId)
                    .ciphertext(encodeEncData)
                    .build();

            return encRequest.toJson();
        }
    }

    public String requestIvc() throws ODIException {
        RequestIvcRequest data = RequestIvcRequest.builder()
                .build();

        OdiBaseRequest<RequestIvcRequest> request = OdiMessage.builder().getRequestIvcRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.REQUEST_IVC)
                .txId(mTxId)
                .data(data)
                .build();

        String encodeEncData = MessageProcessor.getEncrypted(request.toJson());

// Create encrypted OdiMessage object
        OdiEncryptedMessage encRequest = OdiMessage.builder().getOdiEncryptedMessageBuilder()
                .dhId(EncryptionInfo.dhId)
                .ciphertext(encodeEncData)
                .build();

        return encRequest.toJson();
    }

    public String requestIvcResponse() throws ODIException {
        RequestIvcResponseRequest data = RequestIvcResponseRequest.builder()
                .kycTxId(kycTxId)
                .build();

        OdiMessageBuilder requestBuilder = OdiMessage.builder();
        OdiBaseRequest<RequestIvcResponseRequest> request = requestBuilder.getRequestIvcResponseRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.REQUEST_IVC_RESPONSE)
                .txId(mTxId)
                .cmdId(mCommandId)
                .data(data)
                .build();

        String requestJson = request.toJson();
        String encodeEncData = MessageProcessor.getEncrypted(requestJson);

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


}
