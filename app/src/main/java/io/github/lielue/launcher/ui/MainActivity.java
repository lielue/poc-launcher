package io.github.lielue.launcher.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import io.github.lielue.launcher.guard.GuardWatchdog;
import io.github.lielue.launcher.guard.HomeGuardService;

public class MainActivity extends Activity {
    private TextView statusTextView;
    private static MainActivity instance;

    public static MainActivity getInstance() {
        return instance;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        instance = this;
        getWindow().setBackgroundDrawableResource(android.R.color.black);
        GuardWatchdog.ensureAlive(this);
        buildUi();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (instance == this) {
            instance = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        GuardWatchdog.ensureAlive(this);
        updateServiceStatus();
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            Intent bringToFront = new Intent(this, MainActivity.class);
            bringToFront.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            startActivity(bringToFront);
        } catch (Exception ignored) {}
    }
    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        if (event.getKeyCode() == android.view.KeyEvent.KEYCODE_HOME) {
            return true; // Consumir DOWN y UP a nivel de Activity
        }
        return super.dispatchKeyEvent(event);
    }


    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.BLACK);
        root.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));

        TextView emojiView = new TextView(this);
        emojiView.setText("🏆😎");
        emojiView.setTextSize(48);
        emojiView.setGravity(Gravity.CENTER);
        root.addView(emojiView);

        TextView titleView = new TextView(this);
        titleView.setText("CHASIS 4 CAPAS ACTIVO");
        titleView.setTextSize(24);
        titleView.setTextColor(Color.WHITE);
        titleView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        titleParams.setMargins(0, 20, 0, 20);
        titleView.setLayoutParams(titleParams);
        root.addView(titleView);

        statusTextView = new TextView(this);
        statusTextView.setTextSize(16);
        statusTextView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        statusParams.setMargins(0, 0, 0, 40);
        statusTextView.setLayoutParams(statusParams);
        root.addView(statusTextView);

        Button settingsButton = new Button(this);
        settingsButton.setText("Abrir Ajustes de Accesibilidad");
        settingsButton.setFocusable(true);
        settingsButton.setFocusableInTouchMode(true);
        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean opened = false;
                try {
                    Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    opened = true;
                } catch (Exception ignored) {}

                if (!opened) {
                    try {
                        Intent intent = new Intent(Settings.ACTION_SETTINGS);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    } catch (Exception ignored) {}
                }
            }
        });
        root.addView(settingsButton);

        setContentView(root);
        settingsButton.requestFocus();
        updateServiceStatus();
    }

    private void updateServiceStatus() {
        if (statusTextView == null) return;
        boolean active = isAccessibilityServiceActive();
        if (active) {
            statusTextView.setText("● HomeGuardService: ACTIVO");
            statusTextView.setTextColor(Color.GREEN);
        } else {
            statusViewInactive();
        }
    }

    private void statusViewInactive() {
        statusTextView.setText("● HomeGuardService: INACTIVO");
        statusTextView.setTextColor(Color.RED);
    }

    private boolean isAccessibilityServiceActive() {
        try {
            String serviceName = getPackageName() + "/" + HomeGuardService.class.getName();
            String enabledServices = Settings.Secure.getString(
                    getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            );
            if (!TextUtils.isEmpty(enabledServices)) {
                TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
                splitter.setString(enabledServices);
                while (splitter.hasNext()) {
                    if (splitter.next().equalsIgnoreCase(serviceName)) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    @Override
    public void onBackPressed() {
        // Bloquear botón Atrás en la pantalla principal del launcher
    }
}
