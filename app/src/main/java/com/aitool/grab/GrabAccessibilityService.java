
package com.aitool.grab;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.graphics.Rect;
import android.content.SharedPreferences;
import android.util.Log;

public class GrabAccessibilityService extends AccessibilityService {

    private static final String GRAB = "com.grabtaxi.driver2";
    private long lastSave = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null || event.getPackageName() == null) return;
        if (!GRAB.contentEquals(event.getPackageName())) return;

        SharedPreferences prefs =
            getSharedPreferences("AITool", MODE_PRIVATE);

        if (!prefs.getBoolean("enabled", false)) return;

        if (System.currentTimeMillis() - lastSave < 1000) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        StringBuilder dump = new StringBuilder();

        dump.append("AI TOOL - DU LIEU MAN HINH GRAB\n");
        dump.append("Thoi gian: ")
            .append(System.currentTimeMillis())
            .append("\n\n");

        int[] count = {0};
        readTree(root, dump, 0, count);

        prefs.edit()
            .putString("screen_dump", dump.toString())
            .putLong("screen_dump_time", System.currentTimeMillis())
            .apply();

        lastSave = System.currentTimeMillis();

        Log.d("AI_TOOL", "Da luu du lieu man hinh: " + count[0]);
    }

    private void readTree(
        AccessibilityNodeInfo node,
        StringBuilder output,
        int depth,
        int[] count) {

        if (node == null || count[0] >= 180) return;

        count[0]++;

        Rect rect = new Rect();
        node.getBoundsInScreen(rect);

        for (int i = 0; i < depth; i++) {
            output.append("  ");
        }

        output.append("NODE ")
            .append(count[0])
            .append(" | ")
            .append(node.getClassName())
            .append(" | ");

        if (node.getText() != null) {
            output.append("TEXT=")
                .append(node.getText());
        }

        if (node.getContentDescription() != null) {
            output.append(" | DESC=")
                .append(node.getContentDescription());
        }

        output.append(" | BOUNDS=")
            .append(rect.left).append(",")
            .append(rect.top).append(",")
            .append(rect.right).append(",")
            .append(rect.bottom);

        output.append("\n");

        for (int i = 0; i < node.getChildCount(); i++) {
            readTree(node.getChild(i), output, depth + 1, count);
        }
    }

    @Override
    public void onInterrupt() {
    }
}
