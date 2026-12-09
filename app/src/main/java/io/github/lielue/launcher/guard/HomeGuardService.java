package io.github.lielue.launcher.guard;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.view.KeyEvent;
import android.content.pm.ResolveInfo;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import io.github.lielue.launcher.ui.MainActivity;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class HomeGuardService extends AccessibilityService {
    private final Set<String> homePackages = new HashSet<>();
    private long lastLaunchTime = 0L;
    private static final long LAUNCH_COOLDOWN_MS = 0L;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        refreshHomePackages();
        // Precargar lista ampliada de launchers conocidos para evitar delay en primer toque
        homePackages.add("com.tivo.hydra.app");
        homePackages.add("com.google.android.tvlauncher");
        homePackages.add("com.google.android.apps.tv.launcherx");
        homePackages.add("com.amazon.tv.launcher");
        homePackages.add("com.xiaomi.android.tvlauncher");
    }

    private void refreshHomePackages() {
        homePackages.clear();
        homePackages.add("com.tivo.hydra.app");
        homePackages.add("com.google.android.tvlauncher");
        homePackages.add("com.google.android.apps.tv.launcherx");
        homePackages.add("com.amazon.tv.launcher");
        homePackages.add("com.xiaomi.android.tvlauncher");
        try {
            PackageManager pm = getPackageManager();
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_HOME);
            List<ResolveInfo> resolves = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
            String selfPkg = getPackageName();
            for (ResolveInfo ri : resolves) {
                if (ri.activityInfo != null && ri.activityInfo.packageName != null) {
                    String pkg = ri.activityInfo.packageName;
                    if (!selfPkg.equals(pkg)) {
                        homePackages.add(pkg);
                    }
                }
            }
        } catch (Exception ignored) {}
    }
    private void bringAppToFront() {
        try {
            android.app.ActivityManager am = (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
            MainActivity currentInstance = MainActivity.getInstance();
            if (am != null && currentInstance != null) {
                am.moveTaskToFront(currentInstance.getTaskId(), android.app.ActivityManager.MOVE_TASK_NO_USER_ACTION);
                return;
            }
        } catch (Exception ignored) {}

        try {
            Intent launchIntent = new Intent(this, MainActivity.class);
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            startActivity(launchIntent);
        } catch (Exception ignored) {}
    }


    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) {
            return;
        }

        int type = event.getEventType();
        if (type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && type != AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            return;
        }

        if (homePackages.isEmpty()) {
            refreshHomePackages();
        }

        String pkg = null;
        if (event.getPackageName() != null) {
            pkg = event.getPackageName().toString();
        } else {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null && root.getPackageName() != null) {
                pkg = root.getPackageName().toString();
            }
        }

        if (pkg == null) {
            return;
        }

        String lowerPkg = pkg.toLowerCase(Locale.ROOT);

        // Nunca bloquear ajustes del sistema ni nuestro propio launcher
        if (pkg.equals(getPackageName()) || lowerPkg.contains("settings")) {
            return;
        }

        // Revisar si la ventana es un menú lateral de ajustes o diálogo del sistema
        CharSequence className = event.getClassName();
        if (className != null) {
            String lowerClass = className.toString().toLowerCase(Locale.ROOT);
            if (lowerClass.contains("settings")
                    || lowerClass.contains("dialog")
                    || lowerClass.contains("accessibility")
                    || lowerClass.contains("permission")) {
                return;
            }
        }

        if (homePackages.contains(pkg)) {
            // Rescate inmediato mediante moveTaskToFront (eludiendo ActivityStarter rate-limiter)
            bringAppToFront();
        }
    }

    private long lastHomePressTime = 0L;
    private static final long HOME_COOLDOWN_MS = 600L; // 600ms de enfriamiento estricto contra ráfagas

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        int keyCode = event.getKeyCode();
        if (keyCode == KeyEvent.KEYCODE_HOME) {
            int action = event.getAction();
            if (action == KeyEvent.ACTION_DOWN) {
                long now = System.currentTimeMillis();
                // Si estamos dentro del periodo de enfriamiento, ignoramos el relanzamiento pero consumimos el evento
                if (now - lastHomePressTime > HOME_COOLDOWN_MS) {
                    lastHomePressTime = now;

                    // Verificación de ventana activa: si ya estamos en nuestro launcher, no relanzamos MainActivity
                    boolean alreadyHome = false;
                    try {
                        AccessibilityNodeInfo root = getRootInActiveWindow();
                        if (root != null && root.getPackageName() != null) {
                            if (getPackageName().equals(root.getPackageName().toString())) {
                                alreadyHome = true;
                            }
                        }
                    } catch (Exception ignored) {}

                    if (!alreadyHome) {
                        bringAppToFront();
                    }
                }
            }
            // Absorción estricta tanto en ACTION_DOWN como en ACTION_UP
            return true;
        }
        return super.onKeyEvent(event);
    }

    public void onInterrupt() {}
}
