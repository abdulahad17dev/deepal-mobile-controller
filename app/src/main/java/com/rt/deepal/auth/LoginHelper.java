package com.rt.deepal.auth;

import android.content.Context;
import android.util.Log;

import com.rt.deepal.config.GlobalKeys;
import com.rt.deepal.helper.VehicleVinHelper;
import com.rt.deepal.net.RequestUtil;

import org.json.JSONObject;

/**
 * Получение userId по идентификатору устройства:
 * VIN/Android ID -> GET avcx.uz/ch?v=<VIN> -> {"u": userId} -> сохраняем USER_ID.
 */
public class LoginHelper {
    private static final String TAG = "LoginHelper";

    public interface Callback {
        void onResult(String userId);
    }

    public static void resolveUserId(Context context, Callback callback) {
        GlobalKeys globalKeys = new GlobalKeys(context);
        String existing = (String) globalKeys.get("USER_ID");
        if (existing != null && !existing.isEmpty()) {
            Log.i(TAG, "USER_ID already present: " + existing);
            callback.onResult(existing);
            return;
        }

        String vin = VehicleVinHelper.getVehicleVin(context);
        Log.i(TAG, "Resolving userId for VIN: " + vin);

        RequestUtil requestUtil = new RequestUtil(context);
        requestUtil.makeRequest("GET", GlobalKeys.CH_URL + vin, null, null, (e, response) -> {
            String userId = null;
            if (response != null) {
                try {
                    JSONObject json = new JSONObject(response);
                    userId = json.optString("u", null);
                    if (userId != null && !userId.isEmpty()) {
                        globalKeys.save("USER_ID", userId);
                        Log.i(TAG, "USER_ID received: " + userId);
                    }
                } catch (Exception ex) {
                    Log.e(TAG, "Error parsing ch response: " + ex.getMessage());
                }
            }
            if (e != null) {
                Log.e(TAG, "ch request failed: " + e.getMessage());
            }
            callback.onResult(userId);
        });
    }

    private LoginHelper() {
    }
}
