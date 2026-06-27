package com.rt.deepal;

import android.app.Application;
import android.content.Context;

/**
 * Точка входа приложения. Держит глобальный контекст.
 */
public class DeepalApplication extends Application {
    private static Context appContext;

    @Override
    public void onCreate() {
        super.onCreate();
        appContext = getApplicationContext();
    }

    public static Context getAppContext() {
        return appContext;
    }
}
