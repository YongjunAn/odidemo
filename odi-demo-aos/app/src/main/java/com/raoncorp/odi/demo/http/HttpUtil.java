package com.raoncorp.odi.demo.http;

import android.content.Context;

import com.raoncorp.odi.demo.config.Common;
import com.raoncorp.odi.demo.utils.AppPrefs;
import com.raonsecure.odi.wallet.utility.ODILogger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.cert.Certificate;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSession;

/**
 * HTTP Client
 */
public class HttpUtil {

    /**
     * HTTP Connection READ_TIMEOUT
     */
    public static int READ_TIMEOUT = 60000;

    /**
     * HTTP Connection CONNECT_TIMEOUT
     */
    public static int CONNECT_TIMEOUT = 60000;

    /**
     * HTTPS Valid Check
     */
    public static boolean VALID_HTTPS = false;

    private static HttpUtil instance;
    private final String appId;

    private HttpUtil(Context context){
        this.appId = AppPrefs.getAppId(context.getApplicationContext());
    }

    public static HttpUtil getInstance() {
        if (instance == null) {
            // 초기화되지 않았을 경우, RuntimeException 발생
            throw new IllegalStateException("HttpUtil must be initialized in Application.onCreate()");
        }
        return instance;
    }

    // GET
    public String getJson(String serverUrl) throws HttpUtilException {

        ODILogger.print("serverUrl", serverUrl);
        String url = serverUrl;

        InputStream is = null;
        OutputStream writer = null;
        HttpURLConnection connection = null;
        String resultMsg = "";
        int code = 0;

        InputStreamReader isr = null;
        BufferedReader rd = null;
        try {
            URL urlO = new URL(url);
            connection = getConnection(urlO);

            connection.setRequestProperty("Content-Type", Common.CONTENT_TYPE);
            connection.setRequestProperty("ODI-App-Version", "1.0.1");
            connection.setRequestProperty("ODI-App-Os", "ANDROID");
            connection.setRequestProperty("ODI-App-Id", appId);
            connection.setRequestProperty("Accept-Language", "ko");
            connection.setRequestProperty("Content-Length", "0");
            connection.setDoInput(true);
            connection.setDoOutput(false);
            connection.setUseCaches(false);
            connection.setDefaultUseCaches(false);
            connection.setRequestMethod(Common.METHOD_GET);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.connect();


            code = connection.getResponseCode();
            if (code < HttpURLConnection.HTTP_BAD_REQUEST) {
                is = connection.getInputStream();
            } else {
                is = connection.getErrorStream();
            }

            String line = null;
            StringBuffer resp = new StringBuffer();
            isr = new InputStreamReader(is, "UTF-8");
            rd = new BufferedReader(isr);
            while ((line = rd.readLine()) != null) {
                resp.append(line);
            }

            resultMsg = resp.toString();

        } catch (MalformedURLException e) {
            throw new HttpUtilException("Invalid URL format: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new HttpUtilException("I/O error during HTTP request: " + e.getMessage(), e);
        } finally {
            try {
                if (is != null) is.close();
                if (isr != null) isr.close();
                if (rd != null) rd.close();
                if (writer != null) writer.close();
            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, e.getMessage());
            }
            if (connection != null) {
                connection.disconnect();
            }

        }

        if (code >= HttpURLConnection.HTTP_BAD_REQUEST) {
            ODILogger.debug("HTTP ERROR CODE: " + code);
            ODILogger.debug(resultMsg);
            throw new HttpUtilException(code, resultMsg);
        }
        ODILogger.print("HTTP RECV Data Length", resultMsg.getBytes().length + "");
        ODILogger.debug(resultMsg);
        return resultMsg;
    }


    // POST
    public HttpUtilRes send(String serverUrl, String json, String header) throws HttpUtilException {
        InputStream is = null;
        OutputStream writer = null;
        HttpURLConnection connection = null;

        String resultMsg = "";
        int code = 0;
        HttpUtilRes httpUtilRes;

        InputStreamReader isr = null;
        BufferedReader rd = null;

        try {
            URL urlO = new URL(serverUrl);
            connection = getConnection(urlO);
            connection.setRequestProperty("Content-Type", Common.CONTENT_TYPE);
            connection.setRequestProperty("ODI-App-Version", "1.0.5");
            connection.setRequestProperty("ODI-App-Os", "ANDROID");
            connection.setRequestProperty("ODI-App-Id", appId);
            connection.setRequestProperty("Accept-Language", "ko");
            connection.setRequestProperty("Content-Length",
                    String.valueOf(json.getBytes(Common.CHARSET).length));
            connection.setRequestProperty("Connection", Common.CONNECTION);
            connection.setRequestProperty("ODI-Message-Mode", header);
            connection.setDoInput(true);
            connection.setDoOutput(true);
            connection.setUseCaches(false);
            connection.setDefaultUseCaches(false);
            connection.setRequestMethod(Common.METHOD_POST);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setConnectTimeout(CONNECT_TIMEOUT);

            writer = connection.getOutputStream();
            writer.write(json.getBytes(Common.CHARSET));
            writer.flush();
            writer.close();

            code = connection.getResponseCode();


            if (code < HttpURLConnection.HTTP_BAD_REQUEST) {
                is = connection.getInputStream();
            } else {
                is = connection.getErrorStream();
            }

            String line = null;
            StringBuffer resp = new StringBuffer();
            isr = new InputStreamReader(is, "UTF-8");
            rd = new BufferedReader(isr);
            while ((line = rd.readLine()) != null) {
                resp.append(line);
            }

            resultMsg = resp.toString();

            Map<String, List<String>> map = connection.getHeaderFields();
            String responseHeader = null;
            if (map.get("ODI-Message-Mode") != null && map.get("ODI-Message-Mode").size() > 0) {
                responseHeader = map.get("ODI-Message-Mode").get(0).toString();
            }

            httpUtilRes = new HttpUtilRes(responseHeader, resultMsg);

        } catch (MalformedURLException e) {
            throw new HttpUtilException("Invalid URL format: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new HttpUtilException("I/O error during HTTP request: " + e.getMessage(), e);
        } finally {
            try {
                if (is != null) is.close();
                if (isr != null) isr.close();
                if (rd != null) rd.close();
                if (writer != null) writer.close();
            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, e.getMessage());
            }
            if (connection != null) {
                connection.disconnect();
            }
        }

        if (code >= HttpURLConnection.HTTP_BAD_REQUEST) {
            ODILogger.print("HTTP ERROR CODE", code + "");
            throw new HttpUtilException(code, resultMsg);
        }

        return httpUtilRes;
    }

    public static void initialize(Context context) {
        if (instance == null) {
            // synchronized로 동시성 문제 방지
            synchronized (HttpUtil.class) {
                if (instance == null) {
                    instance = new HttpUtil(context);
                }
            }
        }
    }

    public HttpUtilRes sendUrlParam(String serverUrl, String param, String header) throws HttpUtilException {
        InputStream is = null;
        OutputStream writer = null;
        HttpURLConnection connection = null;

        String resultMsg = "";
        int code = 0;
        HttpUtilRes httpUtilRes;

        InputStreamReader isr = null;
        BufferedReader rd = null;

        try {
            URL urlO = new URL(serverUrl);
            connection = getConnection(urlO);
            connection.setRequestMethod(Common.METHOD_POST);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setConnectTimeout(CONNECT_TIMEOUT);

            writer = connection.getOutputStream();
            writer.write(param.getBytes(Common.CHARSET));
            writer.flush();
            writer.close();

            code = connection.getResponseCode();

            if (code < HttpURLConnection.HTTP_BAD_REQUEST) {
                is = connection.getInputStream();
            } else {
                is = connection.getErrorStream();
            }

            String line = null;
            StringBuffer resp = new StringBuffer();
            isr = new InputStreamReader(is, "UTF-8");
            rd = new BufferedReader(isr);
            while ((line = rd.readLine()) != null) {
                resp.append(line);
            }

            resultMsg = resp.toString();

            String responseHeader = null;
            httpUtilRes = new HttpUtilRes(responseHeader, resultMsg);

        } catch (MalformedURLException e) {
            throw new HttpUtilException("Invalid URL format: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new HttpUtilException("I/O error during HTTP request: " + e.getMessage(), e);
        } finally {
            try {
                if (is != null) is.close();
                if (isr != null) isr.close();
                if (rd != null) rd.close();
                if (writer != null) writer.close();
            } catch (IOException e) {
                Logger.getGlobal().log(Level.WARNING, e.getMessage());
            }
            if (connection != null) {
                connection.disconnect();
            }
        }

        if (code >= HttpURLConnection.HTTP_BAD_REQUEST) {
            ODILogger.print("HTTP ERROR CODE", code + "");
            throw new HttpUtilException(code, resultMsg);
        }

        return httpUtilRes;
    }

    private static HttpURLConnection getConnection(URL urlO) throws IOException {
        if (urlO.getProtocol().toLowerCase().equals("https")) {
            if (!VALID_HTTPS) {
                HttpsURLConnection conn = (HttpsURLConnection) urlO.openConnection();
                conn.setSSLSocketFactory(HttpsURLConnection.getDefaultSSLSocketFactory());
                conn.setHostnameVerifier(new HostnameVerifier() {
                    public boolean verify(String paramString, SSLSession paramSSLSession) {
                        try {
                            java.security.cert.Certificate[] peerCertificates = paramSSLSession.getPeerCertificates();
                            if (peerCertificates == null || peerCertificates.length == 0) {
                                return false; // 인증서가 없는 경우 실패
                            }
                            Certificate x509Certificate = peerCertificates[0];
                            // 기본 HostnameVerifier 사용 (가장 안전하고 권장되는 방법)
                            javax.net.ssl.HostnameVerifier defaultVerifier = javax.net.ssl.HttpsURLConnection.getDefaultHostnameVerifier();
                            return defaultVerifier.verify(paramString, paramSSLSession);

                            // 또는 더 엄격한 사용자 정의 검증 로직 구현 (SafeHostnameVerifier 참고)
                        } catch (javax.net.ssl.SSLException e) {
                            return false;
                        }
                    }
                });
                return conn;
            }
        }
        return (HttpURLConnection) urlO.openConnection();
    }
}
