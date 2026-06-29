package com.raoncorp.odi.demo.message;

import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.models.response.ProposeDidauthRes;
import com.raonsecure.odi.sdk.message.OdiMessage;
import com.raonsecure.odi.sdk.message.constant.OdiDhEciesType;
import com.raonsecure.odi.sdk.message.constant.OdiMessageType;
import com.raonsecure.odi.sdk.message.model.attach.OdiProof;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseRequest;
import com.raonsecure.odi.sdk.message.model.request.GetDidDocRequest;
import com.raonsecure.odi.sdk.message.model.request.ProposeDidAuthRequest;
import com.raonsecure.odi.sdk.message.model.request.RequestDidAuthRequest;
import com.raonsecure.odi.wallet.keyManager.keyData.SignatureInfo;

import java.time.Instant;

public class DIDAuthMessageProcessor {
    public static String authTxId = "";
    public static String mOfferId = "";
    public static String mProtoUrl = "";
    public static String mTxId = "";

    public String proposeDidAuth(){
        ProposeDidAuthRequest data = ProposeDidAuthRequest.builder()
                .authTxId(authTxId)
                .offerId(mOfferId)
                .build();

        OdiBaseRequest<ProposeDidAuthRequest> request = OdiMessage.builder().getProposeDidAuthRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.PROPOSE_DIDAUTH)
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

}
