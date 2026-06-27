package com.rt.deepal;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.rt.deepal.net.MobileController;
import com.rt.deepal.service.ControlService;

/**
 * Мини-UI: статус соединения и код привязки (codeToken) телефона к автомобилю.
 */
public class MainActivity extends AppCompatActivity {

    private TextView tvStatus;
    private TextView tvPairing;
    private final Handler ui = new Handler(Looper.getMainLooper());

    // Код пропадает сам, если новых кодов нет дольше этого времени (привязка прошла / код истёк)
    private static final long PAIRING_TIMEOUT_MS = 90_000;
    private final Runnable hidePairing = () -> {
        tvPairing.setText("");
        tvStatus.setText("Статус: подключено");
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvStatus = findViewById(R.id.tvStatus);
        tvPairing = findViewById(R.id.tvPairing);

        MobileController.setPairingListener(new MobileController.PairingListener() {
            @Override
            public void onPairingCode(String codeToken) {
                ui.post(() -> {
                    tvStatus.setText("Код привязки телефона:");
                    tvPairing.setText(codeToken);
                    // перезапускаем таймер авто-скрытия
                    ui.removeCallbacks(hidePairing);
                    ui.postDelayed(hidePairing, PAIRING_TIMEOUT_MS);
                });
            }

            @Override
            public void onControlActive() {
                // пришла команда → телефон привязан, убираем код сразу
                ui.post(() -> {
                    ui.removeCallbacks(hidePairing);
                    tvPairing.setText("");
                    tvStatus.setText("Статус: телефон привязан, управление активно");
                });
            }
        });

        requestNotificationsPermissionIfNeeded();
        startControl(); // автозапуск при открытии приложения
    }

    private void startControl() {
        tvStatus.setText("Статус: запуск сервиса...");
        ControlService.start(getApplicationContext());
    }

    private void requestNotificationsPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }
    }
}
