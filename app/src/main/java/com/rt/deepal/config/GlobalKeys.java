package com.rt.deepal.config;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.Map;
import java.util.Set;

/**
 * Хранилище настроек на SharedPreferences + эндпоинты бэкенда avcx.uz.
 * Урезанная версия из voice-deepal: только то, что нужно агенту управления.
 */
public class GlobalKeys {
    public static final Integer CAR_MODEL = 2;       // 2 = Deepal (mega.car SDK)
    public static final Integer REAL_CAR_MODEL = 6;

    // Эндпоинты моста управления
    public static String CAR_APP = "https://avcx.uz/car-app";
    public static String CAR_SSE = "https://avcx.uz/car-sse";
    public static String GET_TOKEN = "https://avcx.uz/car-token";
    public static String CH_URL = "https://avcx.uz/ch?v=";

    public static final String USER_ID = "";
    public static final String TOKEN = "";

    private SharedPreferences sharedPreferences = null;

    public GlobalKeys(Context context) {
        try {
            if (context != null) {
                sharedPreferences = context.getSharedPreferences("global_keys", MODE_PRIVATE);
                initialize();
            } else {
                Log.e("GlobalKeys", "Context is null");
            }
        } catch (Exception e) {
            Log.e("GlobalKeys", "Exception: " + e);
        }
    }

    private void initialize() {
        loadUrlsFromPreferences();

        save("CAR_MODEL", CAR_MODEL);
        save("REAL_CAR_MODEL", REAL_CAR_MODEL);
        if (get("USER_ID") == null)
            save("USER_ID", USER_ID);
        if (get("TOKEN") == null)
            save("TOKEN", TOKEN);
    }

    /**
     * Позволяет переопределить базовый URL моста (если бэкенд сменится).
     */
    private void loadUrlsFromPreferences() {
        if (sharedPreferences == null) return;
        String baseUrl = sharedPreferences.getString("BASE_URL", null);
        if (baseUrl == null || baseUrl.isEmpty()) return;

        CAR_APP = sharedPreferences.getString("CAR_APP", CAR_APP);
        CAR_SSE = sharedPreferences.getString("CAR_SSE", CAR_SSE);
        GET_TOKEN = sharedPreferences.getString("GET_TOKEN", GET_TOKEN);
        CH_URL = sharedPreferences.getString("CH_URL", CH_URL);
    }

    public static void updateStaticUrls(String baseUrl) {
        CAR_APP = baseUrl + "/car-app";
        CAR_SSE = baseUrl + "/car-sse";
        GET_TOKEN = baseUrl + "/car-token";
        CH_URL = baseUrl + "/ch?v=";
    }

    public Object get(String key, Object defaultValue) {
        if (sharedPreferences == null) {
            Log.e("GlobalKeys", "SharedPreferences is not initialized");
            return defaultValue;
        }
        String valueType = defaultValue.getClass().getSimpleName();
        try {
            switch (valueType) {
                case "String":
                    return sharedPreferences.getString(key, (String) defaultValue);
                case "Integer":
                    return sharedPreferences.getInt(key, (Integer) defaultValue);
                case "Boolean":
                    return sharedPreferences.getBoolean(key, (Boolean) defaultValue);
                case "Float":
                    return sharedPreferences.getFloat(key, (Float) defaultValue);
                case "Long":
                    return sharedPreferences.getLong(key, (Long) defaultValue);
                case "Double":
                    long bits = sharedPreferences.getLong(key, Double.doubleToRawLongBits((Double) defaultValue));
                    return Double.longBitsToDouble(bits);
                case "Set":
                    return sharedPreferences.getStringSet(key, (Set<String>) defaultValue);
                default:
                    throw new IllegalArgumentException("Unsupported type: " + valueType);
            }
        } catch (ClassCastException e) {
            Log.e("GlobalKeys", "ClassCastException: " + e.getMessage());
            return defaultValue;
        } catch (Exception e) {
            Log.e("GlobalKeys", "Exception: " + e);
            return defaultValue;
        }
    }

    public Object get(String key) {
        try {
            if (sharedPreferences != null && sharedPreferences.contains(key)) {
                Map<String, ?> allEntries = sharedPreferences.getAll();
                return allEntries.get(key);
            }
            return null;
        } catch (Exception e) {
            Log.e("GlobalKeys", "Exception: " + e);
            return null;
        }
    }

    public void save(String key, Object value) {
        if (sharedPreferences == null) {
            Log.e("GlobalKeys", "SharedPreferences is not initialized");
            return;
        }
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String valueType = value.getClass().getSimpleName();
        try {
            switch (valueType) {
                case "String":
                    editor.putString(key, (String) value);
                    break;
                case "Integer":
                    editor.putInt(key, (Integer) value);
                    break;
                case "Boolean":
                    editor.putBoolean(key, (Boolean) value);
                    break;
                case "Float":
                    editor.putFloat(key, (Float) value);
                    break;
                case "Long":
                    editor.putLong(key, (Long) value);
                    break;
                case "Double":
                    editor.putLong(key, Double.doubleToRawLongBits((Double) value));
                    break;
                case "Set":
                    if (value instanceof Set) {
                        editor.putStringSet(key, (Set<String>) value);
                    } else {
                        throw new IllegalArgumentException("Unsupported Set type");
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported type: " + valueType);
            }
            editor.apply();
        } catch (Exception e) {
            Log.e("GlobalKeys", "Exception: " + e);
        }
    }
}
