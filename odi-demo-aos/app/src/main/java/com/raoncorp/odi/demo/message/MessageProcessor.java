package com.raoncorp.odi.demo.message;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.raoncorp.odi.demo.DemoException;
import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.http.HttpUtil;
import com.raoncorp.odi.demo.http.HttpUtilException;
import com.raoncorp.odi.demo.http.HttpUtilRes;
import com.raoncorp.odi.demo.models.info.CommandInfo;
import com.raoncorp.odi.demo.models.info.EncryptionInfo;
import com.raoncorp.odi.demo.models.response.AbstractProof;
import com.raoncorp.odi.demo.models.response.EncryptedMessageRes;
import com.raoncorp.odi.demo.models.response.ProposeDhRes;
import com.raoncorp.odi.demo.models.response.RequestDhRes;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raonsecure.odi.sdk.message.OdiMessage;
import com.raonsecure.odi.sdk.message.builder.RequestDhEciesRequestBuilder;
import com.raonsecure.odi.sdk.message.constant.OdiDhEciesType;
import com.raonsecure.odi.sdk.message.constant.OdiMessageType;
import com.raonsecure.odi.sdk.message.exception.OdiMessageSdkException;
import com.raonsecure.odi.sdk.message.model.attach.OdiCommand;
import com.raonsecure.odi.sdk.message.model.attach.OdiDhTestVector;
import com.raonsecure.odi.sdk.message.model.attach.OdiMessageCandidateEcies;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseRequest;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseResponse;
import com.raonsecure.odi.sdk.message.model.request.GetDidDocRequest;
import com.raonsecure.odi.sdk.message.model.request.GetVcMetaRequest;
import com.raonsecure.odi.sdk.message.model.request.GetVcMetasRequest;
import com.raonsecure.odi.sdk.message.model.request.ProposeDhEciesRequest;
import com.raonsecure.odi.sdk.message.model.request.RequestDhEciesRequest;
import com.raonsecure.odi.sdk.message.model.response.ArrangeIvpCpmResponse;
import com.raonsecure.odi.sdk.message.model.response.GetVcMetaResponse;
import com.raonsecure.odi.wallet.crypto.CryptoSuites;
import com.raonsecure.odi.wallet.crypto.data.KeyPairInfo;
import com.raonsecure.odi.wallet.didManager.didData.DIDDocument;
import com.raonsecure.odi.wallet.didManager.didData.VerificationMethod;
import com.raonsecure.odi.wallet.exception.ODIException;
import com.raonsecure.odi.wallet.keyManager.KeyManager;
import com.raonsecure.odi.wallet.keyManager.keyData.AlgorithmType;
import com.raonsecure.odi.wallet.multibase.MultibaseEnum;
import com.raonsecure.odi.wallet.vcmanager.data.vc.VerifiableCredential;

import org.bouncycastle.util.encoders.Hex;

import java.lang.reflect.Type;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MessageProcessor {
    protected final ExecutorService executor = Executors.newFixedThreadPool(4);
    protected Context context;
    private String protoUrl;

    HttpUtil httpUtil = HttpUtil.getInstance();

    public MessageProcessor() {

    }

    public MessageProcessor(Context context){
        this.context = context;
    }

    //
    public ProposeDhRes proposeDh(OdiBaseResponse<ArrangeIvpCpmResponse> arrangeIvpCpmResponse) throws DemoException {
        CompletableFuture<ProposeDhRes> future = CompletableFuture.supplyAsync(() -> {
            try {
                String request = proposeDh();
                OdiCommand command = arrangeIvpCpmResponse.getCommand();

                protoUrl = new String(MultibaseEnum.decode(command.getProtoUrl()));

                HttpUtilRes httpUtilRes = httpUtil.send(protoUrl, request, MessageMode.PLAIN.getMsg());
                String res = httpUtilRes.getResponse();
                System.out.println(res);

                return new Gson().fromJson(res, ProposeDhRes.class);
            } catch (HttpUtilException | OdiMessageSdkException e) {
                throw new CompletionException(e.getMessage(), e.getCause());
            }
        },executor);
        try {
            return future.get();
        } catch (ExecutionException | InterruptedException e) {
            throw new DemoException(e.getMessage());
        }
    }

    /**
     *
     * @return
     */
    public String proposeDh() {
        List<OdiDhEciesType.AES_TYPE> aesList = new ArrayList<>();
        aesList.add(OdiDhEciesType.AES_TYPE.AES_256);
        aesList.add(OdiDhEciesType.AES_TYPE.AES_128);

        List<OdiDhEciesType.CURVE_TYPE> algList = new ArrayList<>();
        algList.add(OdiDhEciesType.CURVE_TYPE.SECP_256_R1);
        algList.add(OdiDhEciesType.CURVE_TYPE.SECP_256_K1);

        // OdiMessageCandidateEcies 객체 생성
        OdiMessageCandidateEcies candidate = OdiMessageCandidateEcies.builder()
                .aesTypeList(aesList)
                .algTypeList(algList)
                .build();

        // ProposeDhEciesRequest 객체 생성
        ProposeDhEciesRequest data = ProposeDhEciesRequest.builder()
                .candidate(candidate)
                .build();

        // OdiMessage를 사용하여 요청 메시지 생성
        OdiBaseRequest<ProposeDhEciesRequest> request = OdiMessage.builder().getProposeDhEciesRequestBuilder()
                .id(getMsgId())
                .type(OdiMessageType.PROPOSE_DH_ECIES)
                .cmdId(CommandInfo.command.getCmdId())
                .data(data)
                .build();

        return request.toJson();
    }

    public String getDidDoc(String da) {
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


    public RequestDhRes requestDh(ProposeDhRes proposeDhRes) throws DemoException {
        CompletableFuture<RequestDhRes> future = CompletableFuture.supplyAsync(() -> {
            try {
                String request = requestDhRequest(proposeDhRes);
                String requestDhProtoUrl = protoUrl.replace("propose-dh", "request-dh");

                HttpUtilRes httpUtilRes = httpUtil.send(requestDhProtoUrl, request, MessageMode.PLAIN.getMsg());
                String res = httpUtilRes.getResponse();

                return new Gson().fromJson(res, RequestDhRes.class);
            } catch (HttpUtilException | OdiMessageSdkException | ODIException e) {
                throw new CompletionException(e.getMessage(), e.getCause());
            }
        },executor);
        try {
            return future.get();
        } catch (ExecutionException | InterruptedException e) {
            throw new DemoException(e.getMessage());
        }
    }

    public String requestDhRequest(ProposeDhRes proposeDhRes) throws ODIException {
        KeyPairInfo keyPairInfo = CryptoSuites.generateKeyPair(AlgorithmType.OPTION.SECP256R1);

        byte[] symmetricKey = generateSymmetricKey(proposeDhRes, keyPairInfo);

        // aes encrypt
        byte[] aesEnc = CryptoSuites.aesEncrypt(Common.DH_PLAIN_TEXT.getBytes(), symmetricKey, CryptoSuites.KeySizeType.SIZE256);

        // protocol data : requeset-dh
        String encodedPlain = MultibaseEnum.encode(Common.DH_PLAIN_TEXT.getBytes(), MultibaseEnum.BASE_16);
        String encodedEnc = MultibaseEnum.encode(aesEnc, MultibaseEnum.BASE_16);


        OdiDhTestVector vector = OdiDhTestVector.builder()
                .plaintext(encodedPlain)
                .ciphertext(encodedEnc)
                .build();

        RequestDhEciesRequest.RequestDhEciesRequestBuilder dataBuilder = RequestDhEciesRequest.builder();

        if (proposeDhRes.getData().isUseDidKey()) {
            dataBuilder.da(proposeDhRes.getData().getDa());
            dataBuilder.kid(proposeDhRes.getData().getKid());
        } else {
            dataBuilder.pubKey(keyPairInfo.publicKey);
        }

        dataBuilder.testVector(vector);

        RequestDhEciesRequest data = dataBuilder.build();

        RequestDhEciesRequestBuilder requestBuilder = OdiMessage.builder().getRequestDhEciesRequestBuilder();
        requestBuilder.id(getMsgId())
                .type(OdiMessageType.REQUEST_DH_ECIES)
                .txId(proposeDhRes.getTxId())
                .cmdId(CommandInfo.command.getCmdId())
                .data(data);

        OdiBaseRequest<RequestDhEciesRequest> request = requestBuilder.build();

        return request.toJson();
    }


    public static byte[] generateSymmetricKey(ProposeDhRes proposeDhRes, KeyPairInfo keyPairInfo) throws ODIException {
        // ecdh
        byte[] ecdh = CryptoSuites.getECDHSharedSecret(AlgorithmType.OPTION.SECP256R1, keyPairInfo.privateKey, proposeDhRes.getData().getPubKey());
        EncryptionInfo.ecdh = ecdh;

        // nonce
        byte[] nonce = MultibaseEnum.decode(proposeDhRes.getData().getNonce());
        EncryptionInfo.nonce = nonce;

        // nonce + ecdh
        byte[] symmetricKey = new byte[nonce.length + ecdh.length];
        System.arraycopy(nonce, 0, symmetricKey, 0, nonce.length);
        System.arraycopy(ecdh, 0, symmetricKey, nonce.length, ecdh.length);

        return symmetricKey;
    }

    public static byte[] getSymmetricKey() {
        // nonce + ecdh
        byte[] symmetricKey = new byte[EncryptionInfo.nonce.length + EncryptionInfo.ecdh.length];
        System.arraycopy(EncryptionInfo.nonce, 0, symmetricKey, 0, EncryptionInfo.nonce.length);
        System.arraycopy(EncryptionInfo.ecdh, 0, symmetricKey, EncryptionInfo.nonce.length, EncryptionInfo.ecdh.length);

        return symmetricKey;
    }


    public static String getEncrypted(String plainData) throws ODIException {
        // plain text to hex byte array
        String hexEncoded = Hex.toHexString(plainData.getBytes());

        // encrypt
        byte[] encData = CryptoSuites.aesEncrypt(hexEncoded.getBytes(), getSymmetricKey(), CryptoSuites.KeySizeType.SIZE256);
        String encodedEncData = MultibaseEnum.encode(encData, MultibaseEnum.BASE_16);

        return encodedEncData;
    }


    public static String getDecrypted(String cipherData) throws ODIException {
        EncryptedMessageRes encData = new Gson().fromJson(cipherData, EncryptedMessageRes.class);

        byte[] cipher = MultibaseEnum.decode(encData.getCiphertext());

        byte[] plainData = CryptoSuites.aesDecrypt(cipher, getSymmetricKey(), CryptoSuites.KeySizeType.SIZE256);

        byte[] decodedPlainData = Hex.decode(new String(plainData));

        return new String(decodedPlainData);


    }


    public static String getMsgId() {
        long currentTime = Calendar.getInstance(TimeZone.getTimeZone("UTC")).getTimeInMillis();

        SimpleDateFormat dataFormat1 = new SimpleDateFormat("yyyyMMdd");
        String yyyymmdd = dataFormat1.format(currentTime); // 20230324

        SimpleDateFormat dataFormat2 = new SimpleDateFormat("hhmmss");
        String hhmmss = dataFormat2.format(currentTime); // 173824

        SimpleDateFormat dataFormat3 = new SimpleDateFormat("SSSSSS");
        String microSecfrac = dataFormat3.format(currentTime); // 123456

        String shortRandom = getRandomHexString(8);

        StringBuilder builder = new StringBuilder();
        builder.append(yyyymmdd);
        builder.append(hhmmss);
        builder.append(microSecfrac);
        builder.append(shortRandom);

        return builder.toString();
    }

    private static String getRandomHexString(int length) {
        SecureRandom secureRandom = new SecureRandom();
        String HEX_CHARS = "0123456789ABCDEF";
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = secureRandom.nextInt(HEX_CHARS.length());
            builder.append(HEX_CHARS.charAt(index));
        }
        return builder.toString();
    }

    public void verifyAuth(DIDDocument didDoc, AbstractProof auth, KeyManager keyManager) throws Exception {
        if (auth.getProof() == null) {
            throw new Exception("서버 응답 프로퍼티 누락 : DID Auth 포맷 누락");
        }

        String sigEncoded = auth.getProof().getSignature();
        String sigType = auth.getProof().getSigType();
        String signer = auth.getSigner();
        String kid = auth.getProof().getKid();

        if (sigEncoded == null || sigType == null || signer == null || kid == null) {
            throw new Exception("서버 응답 프로퍼티 누락 : DID Auth 포맷 누락");
        }

        AlgorithmType.OPTION algoType = null;

        if (sigType.equals("Secp256r1")) {
            algoType = AlgorithmType.OPTION.SECP256R1;
        } else {
            throw new Exception("DID Auth 검증 단계 - 지원하지 않는 서명 알고리즘");
        }

//        if (didDoc.getAuthentication() == null) {
//            throw new Exception("DID Auth 검증 단계 - DID 문서에 authentication 항목 누락");
//        }

        List<VerificationMethod> verificationMethodList = didDoc.getVerificationMethod();
        String publicKeyMultibase = null;
        for (VerificationMethod verificationMethod : verificationMethodList) {
            if (verificationMethod.getId().equals(kid)) {
                publicKeyMultibase = verificationMethod.getPublicKeyMultibase();
            }
        }
        if (publicKeyMultibase == null) {
            throw new Exception("DID Auth 검증 단계 - DID 문서에 kid와 일치하는 공개키 없음");
        }

        byte[] decodedPublicKey = MultibaseEnum.decode(publicKeyMultibase);

        if (decodedPublicKey == null) {
            throw new Exception("DID Auth 검증 단계 - DID 문서의 공개키 디코딩 실패");
        }


        auth.getProof().setKid(null);
        auth.getProof().setSigType(null);
        auth.getProof().setSignature(null);

        byte[] signature = MultibaseEnum.decode(sigEncoded);

        if (signature == null) {
            throw new Exception("DID Auth 검증 단계 - signature 디코딩 에러");
        }

        byte[] source = auth.toJson().getBytes();
        keyManager.verify(signature, source, decodedPublicKey, algoType);
    }

    public Boolean isValidVcMetaStatus(VerifiableCredential selectedVc) throws DemoException {
        OdiBaseResponse<GetVcMetaResponse> vcMeta = getVcMeta(selectedVc.getId());
        if(vcMeta == null || vcMeta.getData() == null || vcMeta.getStatus() == null){
            return false;
        }
        return vcMeta.getData().getStatus().equals("ACTIVE");
    }

    public OdiBaseResponse<GetVcMetaResponse> getVcMeta(String vcId) throws DemoException {
        CompletableFuture<OdiBaseResponse<GetVcMetaResponse>> future = CompletableFuture.supplyAsync(() -> {
            try {
                String vcMeta = getVcMetaRequest(vcId);

                HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getCommonUrl(context) + "/v1/get-vcmeta", vcMeta, MessageMode.PLAIN.getMsg());
                String res = httpUtilRes.getResponse();
                System.out.println(res);

                Type type = new TypeToken<OdiBaseResponse<GetVcMetaResponse>>() {
                }.getType();
                return new Gson().fromJson(res, type);
            } catch (HttpUtilException e) {
                throw new CompletionException(e.getMessage(), e.getCause());
            }
        },executor);
        try {
            return future.get();
        } catch (ExecutionException | InterruptedException e) {
            throw new DemoException(e.getMessage());
        }
    }

    public String getVcMetasRequest(List<String> vcIds) {
        GetVcMetasRequest data = GetVcMetasRequest.builder()
                .vcIds(vcIds)
                .build();

        OdiBaseRequest<GetVcMetasRequest> request = OdiMessage.builder().getGetVcMetasRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.GET_VCMETAS)
                .data(data)
                .build();

        return request.toJson();
    }

    public String getVcMetaRequest(String vcId) {
        GetVcMetaRequest data = GetVcMetaRequest.builder()
                .vcId(vcId)
                .build();

        OdiBaseRequest<GetVcMetaRequest> request = OdiMessage.builder().getGetVcMetaRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.GET_VCMETA)
                .data(data)
                .build();

        return request.toJson();
    }
}