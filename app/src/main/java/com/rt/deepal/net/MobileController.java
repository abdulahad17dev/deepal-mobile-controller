package com.rt.deepal.net;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.rt.deepal.car.CommandExecutor;
import com.rt.deepal.car.VehicleStateReader;
import com.rt.deepal.config.GlobalKeys;
import com.rt.deepal.model.StreamResponse;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Сторона управляемого устройства (Deepal): получает токен, слушает команды по SSE
 * и периодически отправляет состояние. Порт из voice-deepal с устойчивым
 * переподключением (из xanavi) и прямым вызовом CommandExecutor.
 */
public class MobileController {
    private static final String TAG = "MobileController";

    private static MobileController instance;
    private static final Object lock = new Object();

    private final GlobalKeys globalKeys;
    private final Context mContext;
    private final String userId;
    private final RequestUtil requestUtil;

    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());
    private Runnable timeoutRunnable;
    private static final int TIMEOUT_DURATION = 4000;   // нет данных дольше — реконнект
    private static final int RECONNECT_DELAY = 10000;
    private int reconnectAttempts = 0;
    private boolean isConnecting = false;
    private boolean statesStarted = false;

    private String latitude = "0.0";
    private String longitude = "0.0";

    public interface TokenCallback {
        void onTokenReceived(boolean success);
    }

    /** Колбэк для UI: показать код привязки и сигнал, что управление активно. */
    public interface PairingListener {
        void onPairingCode(String codeToken);

        /** Вызывается, когда пришла команда (телефон привязан и управляет) — можно убрать код. */
        default void onControlActive() {}
    }

    private static volatile PairingListener pairingListener;

    public static void setPairingListener(PairingListener listener) {
        pairingListener = listener;
    }

    @SuppressLint("NewApi")
    private MobileController(Context context) {
        this.mContext = context.getApplicationContext();
        this.globalKeys = new GlobalKeys(this.mContext);
        this.userId = (String) globalKeys.get("USER_ID");
        this.requestUtil = new RequestUtil(this.mContext);
        Log.d(TAG, "userId: " + userId);
    }

    public static MobileController getInstance(Context context) {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new MobileController(context);
                }
            }
        }
        return instance;
    }

    public void initializeWithToken() {
        getToken(userId, success -> {
            if (success) {
                Log.d(TAG, "Token received, starting SSE and States");
                ConnectSSE();
                StartStates();
            } else {
                Log.d(TAG, "Token not received, skipping SSE/States");
            }
        });
    }

    public void getToken(String userId, TokenCallback callback) {
        Map<String, String> query = new HashMap<>();
        query.put("userId", userId);
        requestUtil.makeRequest("GET", GlobalKeys.GET_TOKEN, query, null, (e, response) -> {
            boolean tokenReceived = false;
            if (response != null) {
                try {
                    JSONObject jsonObject = new JSONObject(response);
                    String uValue = jsonObject.getString("t");
                    if (uValue != null && !uValue.isEmpty()) {
                        globalKeys.save("TOKEN", uValue);
                        tokenReceived = true;
                    } else {
                        globalKeys.save("TOKEN", "");
                    }
                } catch (Exception e1) {
                    Log.e(TAG, "Error parsing token: " + e1.getMessage());
                    globalKeys.save("TOKEN", "");
                }
            }
            if (e != null) {
                Log.e(TAG, "Error getting token: " + e.getMessage());
                globalKeys.save("TOKEN", "");
            }
            final boolean finalTokenReceived = tokenReceived;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (callback != null) callback.onTokenReceived(finalTokenReceived);
            });
        });
    }

    public void ConnectSSE() {
        if (isConnecting) {
            Log.d(TAG, "Connection already in progress, skipping...");
            return;
        }

        String carToken = (String) globalKeys.get("TOKEN");
        if (carToken == null || carToken.isEmpty()) {
            Log.e(TAG, "Cannot connect SSE: Token is null or empty");
            return;
        }

        isConnecting = true;
        Map<String, String> query = new HashMap<>();
        query.put("carToken", carToken);

        startTimeout();

        requestUtil.makeStreamingRequest("GET", GlobalKeys.CAR_SSE, query, null, new RequestUtil.StreamingCallback() {
            @Override
            public void onData(byte[] data, int bytesRead) {
                resetTimeout();
                String eventMessage = new String(data, 0, bytesRead);

                new Handler(Looper.getMainLooper()).post(() -> {
                    if (eventMessage.trim().startsWith("data:")) {
                        String dataContent = eventMessage.trim().substring(5).trim();
                        if (!dataContent.isEmpty()) {
                            try {
                                JSONObject jsonObject = new JSONObject(dataContent);

                                // Успешная регистрация телефона → убрать код с экрана
                                if (jsonObject.optBoolean("registered", false)) {
                                    Log.d(TAG, "registered=true → привязка завершена, убираем код");
                                    PairingListener reg = pairingListener;
                                    if (reg != null) reg.onControlActive();
                                    return;
                                }

                                String code = jsonObject.optString("code", "").trim();
                                String codeToken = jsonObject.optString("codeToken", "").trim();

                                // Маршрутизация по значению (сервер может слать и code, и codeToken вместе):
                                //  - команда железу всегда начинается с буквы: A8, U9, T8...
                                //  - код привязки — цифры: 946297
                                boolean looksLikeCommand = !code.isEmpty()
                                        && Character.isLetter(code.charAt(0));

                                if (looksLikeCommand) {
                                    PairingListener l = pairingListener;
                                    if (l != null) l.onControlActive(); // команда → телефон привязан, убрать код
                                    String commands = code.toUpperCase().replace("|", "").trim();
                                    String[] result = commands.split(",");
                                    for (String command : result) {
                                        StreamResponse streamResponse = new StreamResponse(command);
                                        CommandExecutor.getInstance().executeCommand(streamResponse);
                                        Log.d(TAG, "Executed: " + command);
                                        try {
                                            Thread.sleep(200);
                                        } catch (InterruptedException ie) {
                                            Thread.currentThread().interrupt();
                                            break;
                                        }
                                    }
                                } else {
                                    // код привязки: берём codeToken, иначе code (если он цифровой)
                                    String pairing = !codeToken.isEmpty() ? codeToken : code;
                                    if (!pairing.isEmpty()) {
                                        Log.d(TAG, "codeToken (pairing): " + pairing);
                                        PairingListener l = pairingListener;
                                        if (l != null) l.onPairingCode(pairing);
                                    }
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing SSE data: " + e.getMessage());
                            }
                        }
                    }
                });
            }

            @Override
            public void onComplete() {
                Log.d(TAG, "SSE streaming completed.");
                isConnecting = false;
                stopTimeout();
                scheduleReconnect();
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error during SSE streaming: " + e.getMessage());
                isConnecting = false;
                stopTimeout();
                scheduleReconnect();
            }
        });
    }

    private void startTimeout() {
        stopTimeout();
        timeoutRunnable = () -> {
            Log.w(TAG, "No data within " + TIMEOUT_DURATION + "ms, reconnecting...");
            isConnecting = false;
            scheduleReconnect();
        };
        timeoutHandler.postDelayed(timeoutRunnable, TIMEOUT_DURATION);
    }

    private void resetTimeout() {
        stopTimeout();
        startTimeout();
    }

    private void stopTimeout() {
        if (timeoutRunnable != null) {
            timeoutHandler.removeCallbacks(timeoutRunnable);
            timeoutRunnable = null;
        }
    }

    private void scheduleReconnect() {
        reconnectAttempts++;
        Log.i(TAG, "Scheduling reconnection attempt " + reconnectAttempts + " in " + RECONNECT_DELAY + "ms");
        new Handler(Looper.getMainLooper()).postDelayed(this::ConnectSSE, RECONNECT_DELAY);
    }

    public void disconnectSSE() {
        isConnecting = false;
        stopTimeout();
        timeoutHandler.removeCallbacksAndMessages(null);
        Log.i(TAG, "SSE connection manually disconnected");
    }

    public void StartStates() {
        if (statesStarted) return;
        String carToken = (String) globalKeys.get("TOKEN");
        if (carToken == null || carToken.isEmpty()) {
            Log.e(TAG, "Cannot start states: Token is null or empty");
            return;
        }
        statesStarted = true;

        Handler handler = new Handler(Looper.getMainLooper());
        Runnable stateSenderRunnable = new Runnable() {
            @Override
            public void run() {
                sendStates();
                handler.postDelayed(this, 5000);
            }
        };
        handler.post(stateSenderRunnable);
    }

    public void sendStates() {
        String state = VehicleStateReader.read();
        if (state == null || state.isEmpty()) {
            // Чтение состояний пока отключено (см. VehicleStateReader, пункт 4)
            return;
        }
        try {
            JSONObject body = new JSONObject();
            body.put("carToken", (String) globalKeys.get("TOKEN"));
            body.put("state", state);
            requestUtil.makeRequest("POST", GlobalKeys.CAR_APP, null, body.toString(), (e, response) -> {
                if (e != null) Log.e(TAG, "sendStates error: " + e.getMessage());
            });
        } catch (Exception e) {
            Log.e(TAG, "sendStates build error: " + e.getMessage());
        }
    }
}
