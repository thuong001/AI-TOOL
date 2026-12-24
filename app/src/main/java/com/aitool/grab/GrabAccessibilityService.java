package com.aitool.grab;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Locale;

public class GrabAccessibilityService extends AccessibilityService {

    private static final String GRAB_PACKAGE = "com.grabtaxi.driver2";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null || event.getPackageName() == null) return;

        if (!GRAB_PACKAGE.contentEquals(event.getPackageName())) return;

        if (!getSharedPreferences("AITool", MODE_PRIVATE)
                .getBoolean("enabled", false)) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        StringBuilder screenText = new StringBuilder();
        readText(root, screenText);

        String content = screenText.toString().toLowerCase(Locale.ROOT);

        // Chưa tự bấm: cần xác định chính xác hàng điểm đến
        // và nút "Tiếp tục" trên giao diện Grab thực tế.
    }

    private void readText(AccessibilityNodeInfo node, StringBuilder output) {
        if (node == null) return;

        CharSequence text = node.getText();
        if (text != null) output.append(text).append(" ");

        CharSequence description = node.getContentDescription();
        if (description != null) output.append(description).append(" ");

        for (int i = 0; i < node.getChildCount(); i++) {
            readText(node.getChild(i), output);
        }
    }

    @Override
    public void onInterrupt() {
    }
}
