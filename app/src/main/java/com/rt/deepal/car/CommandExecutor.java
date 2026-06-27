package com.rt.deepal.car;

import android.content.Context;
import android.util.Log;

import com.rt.deepal.config.GlobalKeys;
import com.rt.deepal.model.StreamResponse;

import mega.car.MegaCarProperty;

/**
 * Singleton: единожды инициализирует MegaCarProperty и переиспользует
 * VehicleControlDevice для быстрого выполнения команд. Порт из voice-deepal.
 */
public class CommandExecutor {
    private static final String TAG = "CommandExecutor";
    private static CommandExecutor instance;

    private MegaCarProperty carProperty;
    private VehicleControlDevice vehicleDevice;

    private Context context;
    private boolean isInitialized = false;

    private CommandExecutor() {
    }

    public static synchronized CommandExecutor getInstance() {
        if (instance == null) {
            instance = new CommandExecutor();
        }
        return instance;
    }

    public synchronized void initialize(Context context) {
        if (isInitialized) {
            Log.d(TAG, "Already initialized, skipping...");
            return;
        }

        try {
            GlobalKeys globalKeys = new GlobalKeys(context);
            Integer carModel = (Integer) globalKeys.get("CAR_MODEL");

            if (carModel != null && carModel == 2) {
                this.context = context.getApplicationContext();
                carProperty = MegaCarProperty.getInstance();
                vehicleDevice = new VehicleControlDevice();
                vehicleDevice.setCarProperty(carProperty);
                isInitialized = true;
                Log.i(TAG, "✅ CommandExecutor initialized successfully");
            } else {
                Log.i(TAG, "✅ Debug mode (CAR_MODEL != 2)");
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Failed to initialize CommandExecutor", e);
            isInitialized = false;
        }
    }

    public void executeCommand(StreamResponse response) {
        if (!isInitialized) {
            Log.e(TAG, "❌ CommandExecutor not initialized! Call initialize() first");
            return;
        }
        try {
            vehicleDevice.executeCommand(context, response);
        } catch (Exception e) {
            Log.e(TAG, "❌ Error executing command", e);
        }
    }

    public boolean isInitialized() {
        return isInitialized;
    }

    /**
     * Доступ к shared MegaCarProperty (нужен VehicleStateReader для чтения состояний).
     */
    public MegaCarProperty getCarProperty() {
        return carProperty;
    }
}
