package com.raoncorp.odi.demo.message;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.raoncorp.odi.demo.DemoException;
import com.raoncorp.odi.demo.enums.MessageMode;
import com.raoncorp.odi.demo.http.HttpUtilException;
import com.raoncorp.odi.demo.http.HttpUtilRes;
import com.raoncorp.odi.demo.models.info.CommandInfo;
import com.raoncorp.odi.demo.models.info.EncryptionInfo;
import com.raoncorp.odi.demo.models.response.ProposeDhRes;
import com.raoncorp.odi.demo.models.response.RequestDhRes;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raonsecure.odi.sdk.message.OdiMessage;
import com.raonsecure.odi.sdk.message.builder.OdiBaseResponseBuilder;
import com.raonsecure.odi.sdk.message.constant.OdiMessageType;
import com.raonsecure.odi.sdk.message.constant.OdiProtocolType;
import com.raonsecure.odi.sdk.message.model.attach.OdiEncryptedMessage;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseRequest;
import com.raonsecure.odi.sdk.message.model.base.OdiBaseResponse;
import com.raonsecure.odi.sdk.message.model.request.ArrangeIvpCpmRequest;
import com.raonsecure.odi.sdk.message.model.request.ArrangeIvpCpmResponseRequest;
import com.raonsecure.odi.sdk.message.model.request.GetDidDocRequest;
import com.raonsecure.odi.sdk.message.model.request.PresentIvpCpmRequest;
import com.raonsecure.odi.sdk.message.model.request.PresentIvpRequest;
import com.raonsecure.odi.sdk.message.model.request.QueryIvpRequest;
import com.raonsecure.odi.sdk.message.model.request.QueryIvpResponseRequest;
import com.raonsecure.odi.sdk.message.model.request.RefreshIvpCpmRequest;
import com.raonsecure.odi.sdk.message.model.response.ArrangeIvpCpmResponse;
import com.raonsecure.odi.sdk.message.model.response.PresentIvpCpmResponse;
import com.raonsecure.odi.sdk.message.model.response.PresentIvpResponse;
import com.raonsecure.odi.sdk.message.model.response.RefreshIvpCpmResponse;
import com.raonsecure.odi.wallet.exception.ODIException;
import com.raonsecure.odi.wallet.vcmanager.VCManager;
import com.raonsecure.odi.wallet.vcmanager.data.vc.Claim;
import com.raonsecure.odi.wallet.vcmanager.data.vc.VerifiableCredential;
import com.raonsecure.odi.wallet.vcmanager.data.vp.SubmissionCondition;
import com.raonsecure.odi.wallet.vcmanager.data.vp.SubmissionFilter;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

public class VPVerifyMessageProcessor extends MessageProcessor {
    public static String mTxId = "";
    public static String mOfferId = "";
    public static String mProtoUrl = "";
    public static String mCommandId = "";
    public static String cpmTxId = "";

    public VPVerifyMessageProcessor(Context context){
        this.context = context;
    }
    
    class WrappedVC {
        String category;
        VerifiableCredential vc;

        WrappedVC(String category, VerifiableCredential vc) {
            this.category = category;
            this.vc = vc;
        }
    }


    /**
     * query-ivp
     */

    public String queryIvp(){
        QueryIvpRequest data = QueryIvpRequest.builder()
                .offerId(mOfferId)
                .vpTxId(mTxId)
                .build();

        OdiBaseRequest<QueryIvpRequest> request = OdiMessage.builder().getQueryIvpRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.QUERY_IVP)
                .data(data)
                .build();

        return request.toJson();
    }

    public String queryIvpResponse(RequestDhRes requestDhRes) throws ODIException {
        QueryIvpResponseRequest data = QueryIvpResponseRequest.builder()
                .dhId(requestDhRes.getData().getDhId())
                .build();

        OdiBaseRequest<QueryIvpResponseRequest> request = OdiMessage.builder().getQueryIvpResponseRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.QUERY_IVP_RESPONSE)
                .txId(mTxId)
                .cmdId(mCommandId)
                .data(data)
                .build();

        String encodeEncData = MessageProcessor.getEncrypted(request.toJson());

        OdiEncryptedMessage encRequest = OdiMessage.builder().getOdiEncryptedMessageBuilder()
                .dhId(EncryptionInfo.dhId)
                .ciphertext(encodeEncData)
                .build();

        return encRequest.toJson();
    }

    /**
     * present-ivp
     */

    public String presentIvp(String encodedVpJson) throws ODIException {
        PresentIvpRequest data = PresentIvpRequest.builder()
                .vp(encodedVpJson)
                .vpTxId(mTxId)
                .build();

        OdiBaseRequest<PresentIvpRequest> request = OdiMessage.builder().getPresentIvpRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.PRESENT_IVP)
                .txId(mTxId)
                .data(data)
                .build();

        String encodeEncData = MessageProcessor.getEncrypted(request.toJson());

        OdiEncryptedMessage encRequest = OdiMessage.builder().getOdiEncryptedMessageBuilder()
                .dhId(EncryptionInfo.dhId)
                .ciphertext(encodeEncData)
                .build();

        return encRequest.toJson();
    }


    /**
     * arrange-ivp-cpm
     */

    public OdiBaseResponse<ArrangeIvpCpmResponse> processArrangeIvpCpm() throws DemoException {
        OdiBaseResponse<ArrangeIvpCpmResponse> arrangeIvpCpmResponse = arrangeIvpCpm();
        VPVerifyMessageProcessor.mTxId = arrangeIvpCpmResponse.getTxId();
        if (arrangeIvpCpmResponse.getCommand().getProtoId().equals(OdiProtocolType.DH_ECIES.getProtocolType())) {
            //
            CommandInfo.txId = arrangeIvpCpmResponse.getTxId();
            CommandInfo.command = arrangeIvpCpmResponse.getCommand();
            //
            ProposeDhRes proposeDhRes = proposeDh(arrangeIvpCpmResponse);// 커맨드에 따라 DH 제안
            RequestDhRes requestDhRes = requestDh(proposeDhRes);// 커맨드에 따라 DH 요청
            EncryptionInfo.dhId = requestDhRes.getData().getDhId();
            return arrangeIvpCpmResponse(requestDhRes);
        }
        return arrangeIvpCpmResponse;
    }

    public OdiBaseResponse<ArrangeIvpCpmResponse> arrangeIvpCpm() throws DemoException {
        CompletableFuture<OdiBaseResponse<ArrangeIvpCpmResponse>> future = CompletableFuture.supplyAsync(() -> {
            try {
                String request = arrangeIvpCpmRequest();
                HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getTenantUrl(context) + "/service/v1/arrange-ivp-cpm", request, MessageMode.PLAIN.getMsg());
                String res = httpUtilRes.getResponse();
                System.out.println(res);

                Type type = new TypeToken<OdiBaseResponse<ArrangeIvpCpmResponse>>() {
                }.getType();
                return new Gson().fromJson(res, type);
            } catch (HttpUtilException e) {
                throw new CompletionException(e.getMessage(), e.getCause());
            }
        }, executor);
        try {
            return future.get();
        } catch (ExecutionException | InterruptedException e) {
            throw new DemoException(e.getMessage());
        }
    }

    public String arrangeIvpCpmRequest() {
        ArrangeIvpCpmRequest data = ArrangeIvpCpmRequest.builder()
                .build();

        // OdiMessage를 사용하여 요청 메시지 생성
        OdiBaseRequest<ArrangeIvpCpmRequest> request = OdiMessage.builder().getArrangeIvpCpmRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.ARRANGE_IVP_CPM)
                .data(data)
                .build();

        return request.toJson();
    }

    /**
     * arrange-ivp-cpm/response
     */

    public OdiBaseResponse<ArrangeIvpCpmResponse> arrangeIvpCpmResponse(RequestDhRes requestDhRes) throws DemoException {
        CompletableFuture<OdiBaseResponse<ArrangeIvpCpmResponse>> future = CompletableFuture.supplyAsync(() -> {
            try {
                String request = arrangeIvpCpmResponseRequest(requestDhRes);
                HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getTenantUrl(context) + "/service/v1/arrange-ivp-cpm/response", request, MessageMode.PLAIN.getMsg());
                String res = httpUtilRes.getResponse();
                Type type = new TypeToken<OdiBaseResponse<ArrangeIvpCpmResponse>>() {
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

    public String arrangeIvpCpmResponseRequest(RequestDhRes requestDhRes) {
        ArrangeIvpCpmResponseRequest data = ArrangeIvpCpmResponseRequest.builder()
                .dhId(requestDhRes.getData().getDhId())
                .build();

        // OdiMessage를 사용하여 요청 메시지 생성
        OdiBaseRequest<ArrangeIvpCpmResponseRequest> request = OdiMessage.builder().getArrangeIvpCpmResponseRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .txId(VPVerifyMessageProcessor.mTxId)
                .cmdId(CommandInfo.command.getCmdId())
                .type(OdiMessageType.ARRANGE_IVP_CPM_RESPONSE)
                .data(data)
                .build();

        return request.toJson();
    }

    /**
     * present-ivp-cpm
     */

    public OdiBaseResponse<PresentIvpCpmResponse> presentIvpCpm(String multibaseVp) throws DemoException {
        CompletableFuture<OdiBaseResponse<PresentIvpCpmResponse>> future = CompletableFuture.supplyAsync(() -> {
            try {
                // vp 제출
                String presentIvpCpm = presentIvpCpmRequest(multibaseVp);
                HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getTenantUrl(context) + "/service/v1/present-ivp-cpm", presentIvpCpm, MessageMode.ENCRYPTED.getMsg());
                String res = httpUtilRes.getResponse();
                System.out.println(res);

                String data = "";
                if (httpUtilRes.getHeader().equals(MessageMode.ENCRYPTED.getMsg()) || httpUtilRes.getHeader().equals(MessageMode.SIGNEDENCRYPTED.getMsg())) {
                    data = MessageProcessor.getDecrypted(res);
                } else {
                    data = res;
                }
                Type type = new TypeToken<OdiBaseResponse<PresentIvpCpmResponse>>() {}.getType();
                return new Gson().fromJson(data, type);
            } catch (ODIException | HttpUtilException e) {
                throw new CompletionException(e.getMessage(), e.getCause());
            }
        }, executor);
        try {
            return future.get();
        } catch (ExecutionException | InterruptedException e) {
            throw new DemoException(e.getMessage());
        }
    }

    public String presentIvpCpmRequest(String encodedVpJson) throws ODIException {
        PresentIvpCpmRequest data = PresentIvpCpmRequest.builder()
                .vp(encodedVpJson)
                .build();

        OdiBaseRequest<PresentIvpCpmRequest> request = OdiMessage.builder().getPresentIvpCpmRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.PRESENT_IVP_CPM)
                .txId(mTxId)
                .data(data)
                .build();

        String encodeEncData = MessageProcessor.getEncrypted(request.toJson());

        OdiEncryptedMessage encRequest = OdiMessage.builder().getOdiEncryptedMessageBuilder()
                .dhId(EncryptionInfo.dhId)
                .ciphertext(encodeEncData)
                .build();

        return encRequest.toJson();
    }

    /**
     * refresh-ivp-cpm
     */

    public OdiBaseResponse<RefreshIvpCpmResponse> refreshIvpCpm() throws DemoException {
        CompletableFuture<OdiBaseResponse<RefreshIvpCpmResponse>> future = CompletableFuture.supplyAsync(() -> {
            try {
                String refreshIvpCpm = refreshIvpCpmRequest();
                HttpUtilRes httpUtilRes = httpUtil.send(AppPrefs.getTenantUrl(context) + "/service/v1/refresh-ivp-cpm", refreshIvpCpm, MessageMode.ENCRYPTED.getMsg());
                String res = httpUtilRes.getResponse();
                System.out.println(res);

                String data = "";
                if (httpUtilRes.getHeader().equals(MessageMode.ENCRYPTED.getMsg()) || httpUtilRes.getHeader().equals(MessageMode.SIGNEDENCRYPTED.getMsg())) {
                    data = MessageProcessor.getDecrypted(res);
                } else {
                    data = res;
                }

                Type type = new TypeToken<OdiBaseResponse<RefreshIvpCpmResponse>>() {
                }.getType();
                return new Gson().fromJson(data, type);
            } catch (HttpUtilException | ODIException e) {
                throw new CompletionException(e);
            }
        },executor);
        try {
            return future.get();
        } catch (ExecutionException | InterruptedException e) {
            throw new DemoException(e.getMessage());
        }
    }

    public String refreshIvpCpmRequest() throws ODIException {
        RefreshIvpCpmRequest data = RefreshIvpCpmRequest.builder()
                .cpmTxId(cpmTxId)
                .build();

        OdiBaseRequest<RefreshIvpCpmRequest> request = OdiMessage.builder().getRefreshIvpCpmRequestBuilder()
                .id(MessageProcessor.getMsgId())
                .type(OdiMessageType.REFRESH_IVP_CPM)
                .txId(mTxId)
                .data(data)
                .build();

        String encodeEncData = MessageProcessor.getEncrypted(request.toJson());

        OdiEncryptedMessage encRequest = OdiMessage.builder().getOdiEncryptedMessageBuilder()
                .dhId(EncryptionInfo.dhId)
                .ciphertext(encodeEncData)
                .build();

        return encRequest.toJson();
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

    public List<VerifiableCredential> filterVC(Map<String, String> map_category,
                                                      List<SubmissionCondition> conditionList,
                                                      VCManager vcmanager) throws Exception {

        // 모든 저장된 VC 가져오기
        List<VerifiableCredential> vcList = vcmanager.getAllCredentials();
        if (vcList == null) {
            return null;
        }

        List<WrappedVC> wrappedVCList = new ArrayList<>();

        // category와 vc를 매핑한 객체의 배열 만들기
        for (VerifiableCredential vc : vcList) {
            String category = map_category.get(vc.getId());
            if (category == null) {
                throw new Exception("저장된 VC Category가 없음. VC ID: " + vc.getId());
            }

            wrappedVCList.add(new WrappedVC(category, vc));
        }

        // conditionList로 필터링한 WrappedVC의 배열 만들기
        List<WrappedVC> filteredList = new ArrayList<>();
        for (WrappedVC wrappedVC : wrappedVCList) {
            boolean passedConditions = false;

            for (SubmissionCondition condition : conditionList) {

                // category 조건 확인
                if (!condition.getCategory().isEmpty() && !condition.getCategory().equals(wrappedVC.category)) {
                    continue;
                }

                // schema 조건 확인
                if (!condition.getSchemaList().isEmpty() && !condition.getSchemaList().contains(wrappedVC.vc.getSchema().getId())) {
                    continue;
                }

                // condition.filter 조건 확인
                if (condition.getFilter() != null) {
                    SubmissionFilter filter = condition.getFilter();

                    // al(Assurance Level) 조건 확인
                    if (filter.getAlList() != null && !filter.getAlList().isEmpty()
                            && !filter.getAlList().contains(wrappedVC.vc.getEvidenceLevel())) {
                        continue;
                    }

                    // issuer 조건 확인
                    if (filter.getIssuerList() != null && !filter.getIssuerList().isEmpty()
                            && !filter.getIssuerList().contains(wrappedVC.vc.getIssuer().getId())) {
                        continue;
                    }

                    // claim 조건 확인
                    if (filter.getRequiredClaimList() != null) {
                        Set<String> vcClaims = new HashSet<>();
                        for (Claim claim : wrappedVC.vc.getCredentialSubject().getClaims()) {
                            vcClaims.add(claim.getCode());
                        }

                        if (!vcClaims.containsAll(filter.getRequiredClaimList())) {
                            continue;
                        }
                    }
                }

                passedConditions = true;
                break;
            }

            if (passedConditions) {
                filteredList.add(wrappedVC);
            }
        }

        if (filteredList.isEmpty()) {
            return null;
        }

        List<VerifiableCredential> filteredVcList = new ArrayList<>();
        for (WrappedVC wrappedVC : filteredList) {
            filteredVcList.add(wrappedVC.vc);
        }

        return filteredVcList;
    }

}
