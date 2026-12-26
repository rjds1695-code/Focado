package com.foco.app;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;
import java.util.HashSet;
import java.util.Set;

public class FocoService extends AccessibilityService {
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;

        SharedPreferences prefs = getSharedPreferences("foco", MODE_PRIVATE);
        long fim = prefs.getLong("fim", 0L);
        if (System.currentTimeMillis() >= fim) return;

        String pkg = event.getPackageName().toString();
        if (pkg.equals(getPackageName())) return;

        Set<String> bloqueados = prefs.getStringSet("bloqueados", new HashSet<>());
        boolean protegerSistema = pkg.equals("com.android.settings")
                || pkg.equals("com.google.android.packageinstaller")
                || pkg.equals("com.android.packageinstaller")
                || pkg.equals("com.samsung.android.packageinstaller");

        if (bloqueados.contains(pkg) || protegerSistema) {
            performGlobalAction(GLOBAL_ACTION_HOME);
        }
    }

    @Override
    public void onInterrupt() {}
}
