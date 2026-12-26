package com.foco.app;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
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
        boolean telaSistema = pkg.equals("com.android.settings")
                || pkg.contains("packageinstaller")
                || pkg.equals("com.android.vending");

        if (bloqueados.contains(pkg) || telaSistema) {
            performGlobalAction(GLOBAL_ACTION_HOME);
            return;
        }

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root != null) {
            try {
                if (contemTextoDesinstalar(root)) {
                    performGlobalAction(GLOBAL_ACTION_HOME);
                }
            } finally {
                root.recycle();
            }
        }
    }

    private boolean contemTextoDesinstalar(AccessibilityNodeInfo node) {
        if (node == null) return false;
        CharSequence text = node.getText();
        if (text != null) {
            String s = text.toString().toLowerCase();
            if (s.equals("desinstalar") || s.equals("uninstall")
                    || s.contains("desinstalar este app")
                    || s.contains("deseja desinstalar")
                    || s.contains("uninstall this app")) {
                return true;
            }
        }
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                try {
                    if (contemTextoDesinstalar(child)) return true;
                } finally {
                    child.recycle();
                }
            }
        }
        return false;
    }

    @Override
    public void onInterrupt() {}
}
