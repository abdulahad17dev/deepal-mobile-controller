package com.rt.deepal.helper;

import android.annotation.SuppressLint;
import android.content.Context;
import android.provider.Settings;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;

/**
 * Получение идентификатора устройства.
 *
 * VIN читается из vendor-свойства {@code persist.vendor.vehicle.vin}. ВНИМАНИЕ:
 * это свойство доступно только привилегированному домену (shell/system). Если
 * приложение запущено как обычное (untrusted_app), чтение вернёт пусто и будет
 * использован Android ID. Для реального VIN нужно: sharedUserId=android.uid.system
 * + подпись платформенным ключом.
 */
public class VehicleVinHelper {
    private static final String TAG = "VehicleVinHelper";

    private static final String[] VIN_PROPERTIES = {
            "persist.vendor.vehicle.vin",
            "sys.vin",
            "persist.sys.vehicle.vin",
            "ro.vehicle.vin"
    };

    @SuppressLint("HardwareIds")
    public static String getVehicleVin(Context context) {
        String androidId = getAndroidId(context);

        for (String prop : VIN_PROPERTIES) {
            // 1) через android.os.SystemProperties (рефлексия) — не плодит процесс
            String v = readViaSystemProperties(prop);
            if (isValidVin(v)) {
                Log.i(TAG, "VIN from SystemProperties[" + prop + "]: " + v);
                return v.trim();
            }
            // 2) через getprop
            v = readViaGetprop(prop);
            if (isValidVin(v)) {
                Log.i(TAG, "VIN from getprop[" + prop + "]: " + v);
                return v.trim();
            }
            Log.w(TAG, "VIN property empty: " + prop);
        }

        Log.e(TAG, "VIN недоступен (нет системных прав?). Fallback на Android ID: " + androidId);
        return androidId;
    }

    private static boolean isValidVin(String v) {
        return v != null && !v.trim().isEmpty();
    }

    private static String readViaSystemProperties(String key) {
        try {
            @SuppressLint("PrivateApi")
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Method get = sp.getMethod("get", String.class);
            return (String) get.invoke(null, key);
        } catch (Throwable t) {
            Log.w(TAG, "SystemProperties read failed for " + key + ": " + t.getMessage());
            return null;
        }
    }

    private static String readViaGetprop(String key) {
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"getprop", key});
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String result = reader.readLine();
            process.waitFor();
            reader.close();
            return result;
        } catch (Exception | NoSuchMethodError e) {
            Log.w(TAG, "getprop failed for " + key + ": " + e.getMessage());
            return null;
        }
    }

    @SuppressLint("HardwareIds")
    public static String getAndroidId(Context context) {
        return Settings.Secure.getString(
                context.getContentResolver(),
                Settings.Secure.ANDROID_ID
        );
    }
}
