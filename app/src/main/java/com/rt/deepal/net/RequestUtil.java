package com.rt.deepal.net;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Сетевой слой: обычные HTTP-запросы и потоковые (SSE). Порт из voice-deepal.
 */
public class RequestUtil {
    private Context context;

    public interface Callback {
        void callback(@Nullable Exception e, @Nullable String response);
    }

    public interface StreamingCallback {
        void onData(byte[] data, int bytesRead);

        void onComplete();

        void onError(Exception e);
    }

    public RequestUtil(Context context) {
        this.context = context;
    }

    public void makeRequest(String method, String urlString, @Nullable Map<String, String> queryParams,
                            @Nullable String requestBody, @Nullable Callback callback) {
        new Thread(() -> {
            OkHttpClient client = new OkHttpClient();
            MediaType JSON = MediaType.get("application/json; charset=utf-8");
            Request.Builder requestBuilder = new Request.Builder();
            String url = buildUrl(urlString, queryParams);

            requestBuilder.url(url);
            if (requestBody != null) {
                RequestBody body = RequestBody.create(requestBody, JSON);
                requestBuilder.method(method, body);
            } else {
                requestBuilder.method(method, null);
            }

            try (Response response = client.newCall(requestBuilder.build()).execute()) {
                Log.d("RequestUtil", "Requesting: " + url);
                String responseBody = response.body() != null ? response.body().string() : null;
                if (response.isSuccessful()) {
                    if (callback != null) {
                        callback.callback(null, responseBody);
                    }
                } else {
                    if (callback != null) {
                        callback.callback(new Exception("Error making request. Status code: " + response.code()), null);
                        Log.e("RequestUtil", "Status: " + response.code() + ", Response: " + responseBody);
                    }
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.callback(e, null);
                }
                Log.e("RequestUtil", "IOException: " + e.getMessage());
            }
        }).start();
    }

    public void makeStreamingRequest(String method, String urlString, @Nullable Map<String, String> queryParams,
                                     @Nullable String requestBody, @Nullable StreamingCallback callback) {
        new Thread(() -> {
            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(0, TimeUnit.MILLISECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();
            MediaType JSON = MediaType.get("application/json; charset=utf-8");
            Request.Builder requestBuilder = new Request.Builder();
            String url = buildUrl(urlString, queryParams);

            requestBuilder.url(url);
            if (requestBody != null) {
                RequestBody body = RequestBody.create(requestBody, JSON);
                requestBuilder.method(method, body);
            } else {
                requestBuilder.method(method, null);
            }

            try (Response response = client.newCall(requestBuilder.build()).execute()) {
                Log.d("RequestUtil", "Streaming Requesting: " + url);
                if (!response.isSuccessful()) {
                    if (callback != null) {
                        callback.onError(new Exception("Error making request. Status code: " + response.code()));
                        Log.e("RequestUtil", "Status: " + response.code());
                    }
                    return;
                }

                InputStream inputStream = response.body() != null ? response.body().byteStream() : null;
                if (inputStream == null) {
                    if (callback != null) {
                        callback.onError(new Exception("Response body is null"));
                    }
                    return;
                }

                try (BufferedInputStream bis = new BufferedInputStream(inputStream)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = bis.read(buffer)) != -1) {
                        if (callback != null) {
                            callback.onData(buffer, bytesRead);
                        }
                    }
                    if (callback != null) {
                        callback.onComplete();
                    }
                } catch (IOException e) {
                    if (callback != null) {
                        callback.onError(e);
                    }
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
                Log.e("RequestUtil", "Streaming Error: ", e);
            }
        }).start();
    }

    private String buildUrl(String urlString, @Nullable Map<String, String> queryParams) {
        if (queryParams != null && !queryParams.isEmpty()) {
            try {
                StringBuilder urlBuilder = new StringBuilder(urlString);
                if (!urlString.contains("?")) {
                    urlBuilder.append("?");
                } else if (!urlString.endsWith("&")) {
                    urlBuilder.append("&");
                }
                for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                    urlBuilder.append(URLEncoder.encode(entry.getKey(), "UTF-8"))
                            .append("=")
                            .append(URLEncoder.encode(entry.getValue(), "UTF-8"))
                            .append("&");
                }
                return urlBuilder.toString().replaceAll("&$", "");
            } catch (Exception e) {
                Log.e("RequestUtil", "Error building URL with query parameters", e);
                return urlString;
            }
        } else {
            return urlString;
        }
    }
}
