package com.rt.deepal.car;

import android.app.ActivityOptions;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.util.Log;

import com.rt.deepal.model.StreamResponse;
import com.rt.deepal.variables.CommandKeys;
import com.rt.deepal.variables.Keys;

import mega.car.MegaCarProperty;
import mega.car.config.Climate;
import mega.car.config.EntryLocks;
import mega.car.config.Lighting;
import mega.car.config.Windows;
import mega.car.hardware.CarPropertyValue;

/**
 * Исполнение команд на железе Deepal через mega.car SDK.
 * Порт из voice-deepal (зависимости голосового ассистента удалены).
 */
public class VehicleControlDevice {
    private final String TAG = "VehicleControlDevice";

    private MegaCarProperty carProperty;
    int[] vents = {33554573, 33554574, 33554575, 33554577};
    int[] heats = {33554568, 33554569, 33554570, 33554572};
    int[] massages = {1677721982, 1677721986};

    public void setCarProperty(MegaCarProperty carProperty) {
        this.carProperty = carProperty;
    }

    public void executeCommand(Context context, StreamResponse response) {
        if (carProperty == null) {
            Log.e(TAG, "❌ carProperty is null! Initialize CommandExecutor first");
            return;
        }

        String mCode = response.getCode();

        Intent intent;
        ActivityOptions options;

        try {
            switch (mCode) {
                case Keys.O5:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{100, 100, 100, 100}));
                    break;
                case CommandKeys.O6:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{50, 50, 50, 50}));
                    break;
                case CommandKeys.O7:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{10, 10, 10, 10}));
                    break;
                case CommandKeys.O8:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{0, 0, 0, 0}));
                    break;
                case Keys.M7:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{100, -1, -1, -1}));
                    break;
                case Keys.M8:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{50, -1, -1, -1}));
                    break;
                case Keys.M9:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{10, -1, -1, -1}));
                    break;
                case Keys.N1:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{0, -1, -1, -1}));
                    break;
                case Keys.N2:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, 100, -1, -1}));
                    break;
                case Keys.N3:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, 50, -1, -1}));
                    break;
                case Keys.N4:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, 10, -1, -1}));
                    break;
                case Keys.N5:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, 0, -1, -1}));
                    break;
                case Keys.N6:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, -1, 100, -1}));
                    break;
                case Keys.N7:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, -1, 50, -1}));
                    break;
                case Keys.N8:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, -1, 10, -1}));
                    break;
                case Keys.N9:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, -1, 0, -1}));
                    break;
                case Keys.O1:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, -1, -1, 100}));
                    break;
                case Keys.O2:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, -1, -1, 50}));
                    break;
                case Keys.O3:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, -1, -1, 10}));
                    break;
                case Keys.O4:
                    carProperty.setRawProp(new CarPropertyValue<>(Windows.ID_WINDOW_ALL, new int[]{-1, -1, -1, 0}));
                    break;

                case Keys.H2:
                    carProperty.setIntProp(EntryLocks.ID_DOOR_BACK, 1);
                    break;
                case Keys.H4:
                    carProperty.setIntProp(EntryLocks.ID_DOOR_BACK, 0);
                    Thread.sleep(1000);
                    carProperty.setIntProp(EntryLocks.ID_DOOR_BACK, 0);
                    break;
                case Keys.G3:
                    carProperty.setIntProp(0x65000009, 100);
                    carProperty.setIntProp(0x65000008, 100);
                    break;
                case Keys.G4:
                    carProperty.setIntProp(0x65000009, 50);
                    carProperty.setIntProp(0x65000008, 50);
                    break;
                case Keys.G6:
                    carProperty.setIntProp(0x65000009, 0);
                    carProperty.setIntProp(0x65000008, 1);
                    break;

                case Keys.Q6:
                    carProperty.setIntProp(Lighting.ID_EXT_LIGHT_MODE, 0);
                    break;
                case Keys.Q7:
                    carProperty.setIntProp(Lighting.ID_EXT_LIGHT_MODE, 3);
                    break;
                case Keys.Q8:
                    carProperty.setIntProp(Lighting.ID_EXT_LIGHT_MODE, 1);
                    break;
                case Keys.Q9:
                    carProperty.setIntProp(Lighting.ID_EXT_LIGHT_MODE, 2);
                    break;
                case Keys.R2:
                case Keys.R3:
                    carProperty.setIntProp(Lighting.ID_TELLTALE_FOG_LAMP_REAR, 1);
                    break;
                case Keys.R5:
                case Keys.R4:
                    carProperty.setIntProp(Lighting.ID_TELLTALE_FOG_LAMP_REAR, 0);
                    break;
                case Keys.H6:
                    carProperty.setIntProp(Lighting.ID_AMB_LIGHT_ON_OFF, 1);
                    break;
                case Keys.H7:
                    carProperty.setIntProp(Lighting.ID_AMB_LIGHT_ON_OFF, 0);
                    break;
                case Keys.H8:
                    volume(context, 0);
                    break;
                case Keys.H9:
                    volume(context, 10);
                    break;
                case Keys.I1:
                    volume(context, 20);
                    break;
                case Keys.I2:
                    volume(context, 30);
                    break;
                case Keys.I3:
                    volume(context, 40);
                    break;
                case Keys.I4:
                    volume(context, 50);
                    break;
                case Keys.I5:
                    volume(context, 60);
                    break;
                case Keys.I6:
                    volume(context, 70);
                    break;
                case Keys.I7:
                    volume(context, 80);
                    break;
                case Keys.I8:
                    volume(context, 90);
                    break;
                case Keys.I9:
                    volume(context, 100);
                    break;

                case Keys.A1:
                    carProperty.setIntProp(0x2000042, 1);
                    break;
                case Keys.A2:
                    carProperty.setIntProp(Climate.ID_WHOLE_CABIN_AIR_CD_FRONT, 0);
                    break;
                case Keys.A3:
                    carProperty.setIntProp(0x200007f, 1);
                    break;
                case Keys.A4:
                    carProperty.setIntProp(Climate.ID_WHOLE_CABIN_AIR_CD_FRONT, 0);
                    break;
                case Keys.E3:
                    carProperty.setIntProp(0x200007e, 1);
                    break;
                case Keys.E4:
                    carProperty.setIntProp(0x200007e, 2);
                    break;
                case Keys.E5:
                    carProperty.setIntProp(0x200007e, 3);
                    break;
                case Keys.E6:
                    carProperty.setIntProp(0x200007e, 4);
                    break;
                case Keys.E7:
                    carProperty.setIntProp(0x200007e, 5);
                    break;
                case Keys.E8:
                    carProperty.setIntProp(0x200007e, 6);
                    break;
                case Keys.E9:
                    carProperty.setIntProp(0x200007e, 7);
                    break;
                case Keys.F1:
                    carProperty.setIntProp(0x200007e, 8);
                    break;
                case Keys.A7:
                    carProperty.setFloatProp(0x2000077, 17.5F);
                    break;
                case Keys.A8:
                    carProperty.setFloatProp(0x2000077, 18);
                    break;
                case Keys.A9:
                    carProperty.setFloatProp(0x2000077, 19);
                    break;
                case Keys.B1:
                    carProperty.setFloatProp(0x2000077, 20);
                    break;
                case Keys.B2:
                    carProperty.setFloatProp(0x2000077, 21);
                    break;
                case Keys.B3:
                    carProperty.setFloatProp(0x2000077, 22);
                    break;
                case Keys.B4:
                    carProperty.setFloatProp(0x2000077, 23);
                    break;
                case Keys.B5:
                    carProperty.setFloatProp(0x2000077, 24);
                    break;
                case Keys.B6:
                    carProperty.setFloatProp(0x2000077, 25);
                    break;
                case Keys.B7:
                    carProperty.setFloatProp(0x2000077, 26);
                    break;
                case Keys.B8:
                    carProperty.setFloatProp(0x2000077, 27);
                    break;
                case Keys.B9:
                    carProperty.setFloatProp(0x2000077, 28);
                    break;
                case Keys.C1:
                    carProperty.setFloatProp(0x2000077, 29);
                    break;
                case Keys.A5:
                    carProperty.setFloatProp(0x2000077, 30);
                    break;
                case Keys.C2:
                    carProperty.setFloatProp(0x2000077, 31);
                    break;
                case Keys.C3:
                    carProperty.setFloatProp(0x2000077, 32);
                    break;
                case Keys.A6:
                    carProperty.setFloatProp(0x2000077, 32.5F);
                    break;

                case Keys.C6:
                    carProperty.setFloatProp(0x2000078, 17.5F);
                    break;
                case Keys.C7:
                    carProperty.setFloatProp(0x2000078, 18);
                    break;
                case Keys.C8:
                    carProperty.setFloatProp(0x2000078, 19);
                    break;
                case Keys.C9:
                    carProperty.setFloatProp(0x2000078, 20);
                    break;
                case Keys.D1:
                    carProperty.setFloatProp(0x2000078, 21);
                    break;
                case Keys.D2:
                    carProperty.setFloatProp(0x2000078, 22);
                    break;
                case Keys.D3:
                    carProperty.setFloatProp(0x2000078, 23);
                    break;
                case Keys.D4:
                    carProperty.setFloatProp(0x2000078, 24);
                    break;
                case Keys.D5:
                    carProperty.setFloatProp(0x2000078, 25);
                    break;
                case Keys.D6:
                    carProperty.setFloatProp(0x2000078, 26);
                    break;
                case Keys.D7:
                    carProperty.setFloatProp(0x2000078, 27);
                    break;
                case Keys.D8:
                    carProperty.setFloatProp(0x2000078, 28);
                    break;
                case Keys.D9:
                    carProperty.setFloatProp(0x2000078, 29);
                    break;
                case Keys.C4:
                    carProperty.setFloatProp(0x2000078, 30);
                    break;
                case Keys.C5:
                    carProperty.setFloatProp(0x2000078, 31);
                    break;
                case Keys.E1:
                    carProperty.setFloatProp(0x2000078, 32);
                    break;
                case Keys.E2:
                    carProperty.setFloatProp(0x2000078, 32.5F);
                    break;
                case Keys.T6:
                    carProperty.setIntProp(0x2000004, 1);
                    break;
                case Keys.T7:
                    carProperty.setIntProp(0x2000004, 0);
                    break;
                case Keys.T2:
                    carProperty.setIntProp(0x200003e, 1);
                    break;
                case Keys.T3:
                    carProperty.setIntProp(Climate.ID_WHOLE_CABIN_AIR_CD_FRONT, 0);
                    break;
                case Keys.T4:
                    carProperty.setIntProp(0x200003e, 2);
                    break;
                case Keys.T5:
                    carProperty.setIntProp(Climate.ID_WHOLE_CABIN_AIR_CD_FRONT, 0);
                    break;
                case Keys.K9:
                    carProperty.setIntProp(0x2000088, 3);
                    break;
                case Keys.L1:
                    carProperty.setIntProp(0x2000088, 0);
                    break;
                case Keys.L2:
                    carProperty.setIntProp(0x2000089, 3);
                    break;
                case Keys.L3:
                    carProperty.setIntProp(0x2000089, 0);
                    break;
                case Keys.L4:
                    carProperty.setIntProp(0x200008d, 3);
                    break;
                case Keys.L5:
                    carProperty.setIntProp(0x200008d, 0);
                    break;
                case Keys.L6:
                    carProperty.setIntProp(0x200008e, 3);
                    break;
                case Keys.L7:
                    carProperty.setIntProp(0x200008e, 0);
                    break;

                case Keys.L8:
                    carProperty.setIntProp(33554570, 3);
                    break;
                case Keys.L9:
                    carProperty.setIntProp(33554570, 0);
                    break;
                case Keys.M1:
                    carProperty.setIntProp(33554572, 3);
                    break;
                case Keys.M2:
                    carProperty.setIntProp(33554572, 0);
                    break;
                case Keys.M3:
                    carProperty.setIntProp(33554575, 3);
                    break;
                case Keys.M4:
                    carProperty.setIntProp(33554575, 0);
                    break;
                case Keys.M5:
                    carProperty.setIntProp(33554577, 3);
                    break;
                case Keys.M6:
                    carProperty.setIntProp(33554577, 0);
                    break;
                case Keys.O9:
                    carProperty.setIntProp(1677721982, 4);
                    break;
                case Keys.P1:
                    carProperty.setIntProp(1677721982, 1);
                    break;
                case Keys.P2:
                    carProperty.setIntProp(1677721986, 4);
                    break;
                case Keys.P3:
                    carProperty.setIntProp(1677721986, 1);
                    break;
                case Keys.Q1:
                    carProperty.setIntProp(0x4000006, 3);
                    break;
                case Keys.Q2:
                    carProperty.setIntProp(0x4000006, 1);
                    break;
                case Keys.Q3:
                    carProperty.setIntProp(0x4000006, 2);
                    break;
                case Keys.T8:
                    carProperty.setIntProp(0x200001b, 1);
                    break;
                case Keys.T9:
                    carProperty.setIntProp(0x200001b, 0);
                    break;
                case Keys.W2:
                    carProperty.setIntProp(0x1000007, 1);
                    break;
                case Keys.W3:
                    carProperty.setIntProp(0x1000007, 0);
                    break;
                case Keys.U7:
                    for (int vent : vents) {
                        carProperty.setIntProp(vent, 3);
                    }
                    break;
                case Keys.U8:
                    for (int vent : vents) {
                        carProperty.setIntProp(vent, 0);
                    }
                    break;
                case Keys.U9:
                    for (int heat : heats) {
                        carProperty.setIntProp(heat, 3);
                    }
                    break;
                case Keys.W1:
                    for (int heat : heats) {
                        carProperty.setIntProp(heat, 0);
                    }
                    break;
                case Keys.U5:
                    for (int massage : massages) {
                        carProperty.setIntProp(massage, 4);
                    }
                    break;
                case Keys.U6:
                    for (int massage : massages) {
                        carProperty.setIntProp(massage, 1);
                    }
                    break;

                case Keys.W4:
                    carProperty.setIntProp(0x64000142, 2);
                    break;
                case Keys.W5:
                    carProperty.setIntProp(0x64000142, 1);
                    break;

                case Keys.W8:
                    carProperty.setIntProp(0x64000144, 2);
                    break;
                case Keys.W9:
                    carProperty.setIntProp(0x64000144, 1);
                    break;

                case Keys.U1:
                    carProperty.setIntProp(0x900001d, -15);
                    break;
                case Keys.U2:
                    carProperty.setIntProp(0x900001d, 0);
                    break;
                case Keys.U3:
                    carProperty.setIntProp(0x900001d, 15);
                    break;

                case Keys.W6:
                    intent = new Intent();
                    intent.setClassName("ru.yandex.yandexnavi", "ru.yandex.yandexnavi.core.NavigatorActivity");
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    options = ActivityOptions.makeBasic();
                    options.setLaunchDisplayId(2);
                    context.startActivity(intent, options.toBundle());
                    break;
                case Keys.W7:
                    intent = new Intent();
                    intent.setClassName("ru.yandex.yandexnavi", "ru.yandex.yandexnavi.core.NavigatorActivity");
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    options = ActivityOptions.makeBasic();
                    options.setLaunchDisplayId(0);
                    context.startActivity(intent, options.toBundle());
                    break;

                case Keys.J3:
                    intent = new Intent();
                    intent.setComponent(new ComponentName("ru.yandex.music", "ru.yandex.music.main.MainScreenActivity"));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    break;
                case Keys.J4:
                    intent = new Intent();
                    intent.setClassName("redteam.tube", "redteam.tube.MainActivity");
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    break;
                case Keys.J5:
                    intent = new Intent();
                    intent.setComponent(new ComponentName("org.telegram.messenger.web", "org.telegram.ui.LaunchActivity"));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    break;

                case Keys.J6:
                    String musicQuery = response.getParams();
                    if (musicQuery != null && !musicQuery.isEmpty()) {
                        launchYandexMusicSearch(context, musicQuery);
                    }
                    break;

                case Keys.J1:
                    String query = response.getParams();
                    if (query != null && !query.isEmpty()) {
                        launchRedTeamTubeSearch(context, query);
                    }
                    break;

                case Keys.J2:
                    String navQuery = response.getParams();
                    if (navQuery != null && !navQuery.isEmpty()) {
                        launchYandexNaviSearch(context, navQuery);
                    }
                    break;

                case Keys.J8:
                    String browserQuery = response.getParams();
                    if (browserQuery != null && !browserQuery.isEmpty()) {
                        launchBrowserSearch(context, browserQuery);
                    }
                    break;

                case Keys.J7:
                    intent = new Intent();
                    intent.setClassName("ru.yandex.yandexnavi", "ru.yandex.yandexnavi.core.NavigatorActivity");
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                    break;

                default:
                    Log.e(TAG, "Неизвестный код команды: " + mCode);
            }

        } catch (Exception e) {
            Log.e(TAG, "Ошибка выполнения команды: " + e.getMessage());
        }
    }

    private void launchRedTeamTubeSearch(Context context, String query) {
        try {
            Intent broadcastIntent = new Intent("redteam.tube.CONTROL");
            broadcastIntent.putExtra("action", "SEARCH");
            broadcastIntent.putExtra("value", query);
            context.sendBroadcast(broadcastIntent);

            Intent launchIntent = new Intent();
            launchIntent.setComponent(new ComponentName("redteam.tube", "redteam.tube.MainActivity"));
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            launchIntent.putExtra("control_action", "SEARCH");
            launchIntent.putExtra("control_value", query);
            context.startActivity(launchIntent);

            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                try {
                    Intent clickIntent = new Intent("redteam.tube.CONTROL");
                    clickIntent.putExtra("action", "CLICK_FIRST_VIDEO");
                    context.sendBroadcast(clickIntent);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to click first video: " + e.getMessage());
                }
            }, 5000);
        } catch (Exception e) {
            Log.e(TAG, "Failed to search in redteam.tube: " + e.getMessage());
        }
    }

    private void launchBrowserSearch(Context context, String query) {
        try {
            Intent intent = new Intent(Intent.ACTION_WEB_SEARCH);
            intent.setPackage("com.yandex.browser");
            intent.putExtra(android.app.SearchManager.QUERY, query);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Failed to search in browser: " + e.getMessage());
        }
    }

    private void launchYandexMusicSearch(Context context, String query) {
        try {
            Intent intent = new Intent("com.google.android.gms.actions.SEARCH_ACTION");
            intent.setPackage("ru.yandex.music");
            intent.putExtra(android.app.SearchManager.QUERY, query);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Failed to search in Yandex Music: " + e.getMessage());
        }
    }

    private void launchYandexNaviSearch(Context context, String location) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(android.net.Uri.parse("yandexnavi://search?text=" + android.net.Uri.encode(location)));
            intent.setPackage("ru.yandex.yandexnavi");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Failed to search in Yandex Navigator: " + e.getMessage());
        }
    }

    private void volume(Context context, int percent) {
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int volume = maxVolume * percent / 100;
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0);
    }

    public void release() {
        carProperty = null;
    }
}
