
package com.aitool.grab;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.graphics.Rect;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GrabAccessibilityService extends AccessibilityService {

    private static final String GRAB = "com.grabtaxi.driver2";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null || event.getPackageName() == null) return;
        if (!GRAB.contentEquals(event.getPackageName())) return;

        SharedPreferences prefs =
            getSharedPreferences("AITool", MODE_PRIVATE);

        if (!prefs.getBoolean("enabled", false)) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        // Tìm các hàng chứa thông tin địa chỉ.
        // Chỉ xử lý hàng thứ hai nếu cấu trúc thực tế xác định được.
        AccessibilityNodeInfo container = findDestinationContainer(root);

        if (container == null) {
            Log.d("AI_TOOL", "Chưa xác định được hàng thứ hai");
            return;
        }

        String destinationText = collectText(container);

        Log.d("AI_TOOL", "HÀNG 2: " + destinationText);

        // Đọc km thuộc riêng hàng thứ hai.
        Matcher matcher = Pattern.compile(
            "(\\d+(?:[.,]\\d+)?)\\s*km",
            Pattern.CASE_INSENSITIVE
        ).matcher(destinationText);

        if (!matcher.find()) {
            Log.d("AI_TOOL", "Không có km trong hàng thứ hai");
            return;
        }

        float destinationKm;

        try {
            destinationKm = Float.parseFloat(
                matcher.group(1).replace(",", ".")
            );
        } catch (Exception e) {
            return;
        }

        float minKm = prefs.getFloat("minKm", 2.0f);

        if (destinationKm < minKm) return;

        // Kiểm tra tên điểm đến.
        if (prefs.getBoolean("destinationFilter", true)) {

            String name = destinationText.toLowerCase(Locale.ROOT);

            boolean matched =
                name.contains("bà nà") ||
                name.contains("ba na") ||
                name.contains("sân bay") ||
                name.contains("san bay") ||
                name.contains("mỹ sơn") ||
                name.contains("my son");

            if (!matched) return;
        }

        // Chưa tự động bấm.
        // Chờ xác minh chính xác cấu trúc hàng thứ hai
        // trên giao diện Grab thực tế.
        Log.d("AI_TOOL",
            "ĐỦ ĐIỀU KIỆN - CHỜ XÁC MINH NÚT TIẾP TỤC");
    }

    private AccessibilityNodeInfo findDestinationContainer(
        AccessibilityNodeInfo root) {

        // Chưa thể xác định hàng thứ hai chỉ từ mọi node
        // nếu chưa biết cấu trúc cây giao diện Grab.
        // Trả về null để tránh lấy nhầm hàng hoặc km bản đồ.
        return null;
    }

    private String collectText(AccessibilityNodeInfo node) {

        if (node == null) return "";

        StringBuilder result = new StringBuilder();

        if (node.getText() != null) {
            result.append(node.getText()).append(" ");
        }

        if (node.getContentDescription() != null) {
            result.append(node.getContentDescription()).append(" ");
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            result.append(collectText(node.getChild(i)));
        }

        return result.toString();
    }

    @Override
    public void onInterrupt() {
    }
}
