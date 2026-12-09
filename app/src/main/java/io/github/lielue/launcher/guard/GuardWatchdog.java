package io.github.lielue.launcher.guard;

import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;

public class GuardWatchdog {
    private static final String TAG = "GuardWatchdog";

    public static void ensureAlive(Context context) {
        try {
            String serviceName = context.getPackageName() + "/" + HomeGuardService.class.getName();
            String enabledServices = Settings.Secure.getString(
                    context.getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            );

            boolean isEnabled = false;
            if (!TextUtils.isEmpty(enabledServices)) {
                TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
                splitter.setString(enabledServices);
                while (splitter.hasNext()) {
                    String componentName = splitter.next();
                    if (componentName.equalsIgnoreCase(serviceName)) {
                        isEnabled = true;
                        break;
                    }
                }
            }

            if (!isEnabled) {
                String newServices = TextUtils.isEmpty(enabledServices)
                        ? serviceName
                        : enabledServices + ":" + serviceName;
                Settings.Secure.putString(
                        context.getContentResolver(),
                        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                        newServices
                );
                Settings.Secure.putInt(
                        context.getContentResolver(),
                        Settings.Secure.ACCESSIBILITY_ENABLED,
                        1
                );
                Log.i(TAG, "HomeGuardService auto-activated successfully.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to ensure HomeGuardService is alive: " + e.getMessage(), e);
        }
    }
}
