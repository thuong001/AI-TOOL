
package com.aitool.grab;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.graphics.Rect;
import android.content.SharedPreferences;
import java.util.*;
import java.util.regex.*;

public class GrabAccessibilityService extends AccessibilityService {

    private static final String GRAB = "com.grabtaxi.driver2";
    private long lastClick = 0;

    private static class KmItem {
        float km;
        int y;
        KmItem(float km, int y) {
            this.km = km;
            this.y = y;
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null || event.getPackageName() == null) return;
        if (!GRAB.contentEquals(event.getPackageName())) return;

        SharedPreferences prefs =
            getSharedPreferences("AITool", MODE_PRIVATE);

        if (!prefs.getBoolean("enabled", false)) return;

        if (System.currentTimeMillis() - lastClick < 3000) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        List<KmItem> distances = new ArrayList<>();
        List<String> destinationNames = new ArrayList<>();

        readScreen(root, distances, destinationNames);

        // Sắp xếp các số km theo vị trí từ trên xuống dưới.
        distances.sort(Comparator.comparingInt(a -> a.y));

        // Phải tìm được ít nhất hai số km để xác định hàng thứ hai.
        if (distances.size() < 2) return;

        KmItem destinationKm = distances.get(1);

        float minKm = prefs.getFloat("minKm", 2.0f);

        if (destinationKm.km < minKm) return;

        // Lọc tên điểm đến nếu công tắc đang bật.
        if (prefs.getBoolean("destinationFilter", true)) {
            boolean matched = false;

            for (String name : destinationNames) {
                if (Math.abs(name.hashCode()) >= 0) {
                    String s = name.toLowerCase(Locale.ROOT);

                    if (s.contains("bà nà") ||
                        s.contains("ba na") ||
                        s.contains("sân bay") ||
                        s.contains("san bay") ||
                        s.contains("mỹ sơn") ||
                        s.contains("my son")) {
                        matched = true;
                        break;
                    }
                }
            }

            if (!matched) return;
        }

        // Chỉ bấm nút Tiếp tục khi các điều kiện đã đạt.
        AccessibilityNodeInfo button = findContinue(root);

        if (button != null && button.isEnabled()) {
            if (button.isClickable()) {
                if (button.performAction(
                    AccessibilityNodeInfo.ACTION_CLICK)) {
                    lastClick = System.currentTimeMillis();
                }
            }
        }
    }

    private void readScreen(
        AccessibilityNodeInfo node,
        List<KmItem> distances,
        List<String> names) {

        if (node == null) return;

        String text = "";

        if (node.getText() != null)
            text += node.getText().toString() + " ";

        if (node.getContentDescription() != null)
            text += node.getContentDescription().toString();

        String lower = text.toLowerCase(Locale.ROOT);

        if (lower.contains("bà nà") ||
            lower.contains("ba na") ||
            lower.contains("sân bay") ||
            lower.contains("san bay") ||
            lower.contains("mỹ sơn") ||
            lower.contains("my son")) {
            names.add(text);
        }

        Pattern pattern = Pattern.compile(
            "(\\d+(?:[.,]\\d+)?)\\s*km",
            Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            try {
                float value = Float.parseFloat(
                    matcher.group(1).replace(",", ".")
                );

                Rect bounds = new Rect();
                node.getBoundsInScreen(bounds);

                distances.add(new KmItem(value, bounds.centerY()));
            } catch (Exception ignored) {
            }
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            readScreen(node.getChild(i), distances, names);
        }
    }

    private AccessibilityNodeInfo findContinue(
        AccessibilityNodeInfo node) {

        if (node == null) return null;

        CharSequence text = node.getText();

        if (text != null &&
            text.toString().trim().equalsIgnoreCase("Tiếp tục")) {

            AccessibilityNodeInfo current = node;

            while (current != null) {
                if (current.isClickable()) return current;
                current = current.getParent();
            }
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo result =
                findContinue(node.getChild(i));

            if (result != null) return result;
        }

        return null;
    }

    @Override
    public void onInterrupt() {
    }
}
