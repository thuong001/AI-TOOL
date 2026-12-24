
package com.aitool.grab;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {

    EditText minKm;
    Switch destinationFilter;
    Switch masterSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        android.content.SharedPreferences prefs =
            getSharedPreferences("AITool", MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 35, 25, 25);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("🤖 AI TOOL");
        title.setTextSize(30);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("TRỢ LÝ TỰ ĐỘNG NHẬN CUỐC GRAB");
        layout.addView(subtitle);

        masterSwitch = new Switch(this);
        masterSwitch.setText("AI TOOL ĐANG TẮT");
        masterSwitch.setChecked(false);
        layout.addView(masterSwitch);

        TextView kmLabel = new TextView(this);
        kmLabel.setText("KM ĐIỂM ĐẾN TỐI THIỂU");
        layout.addView(kmLabel);

        minKm = new EditText(this);
        minKm.setInputType(InputType.TYPE_CLASS_NUMBER |
                           InputType.TYPE_NUMBER_FLAG_DECIMAL);
        minKm.setHint("Ví dụ: 2");
        minKm.setText(String.valueOf(
            prefs.getFloat("minKm", 2.0f)));
        layout.addView(minKm);

        destinationFilter = new Switch(this);
        destinationFilter.setText("LỌC TÊN ĐIỂM ĐẾN");
        destinationFilter.setChecked(
            prefs.getBoolean("destinationFilter", true));
        layout.addView(destinationFilter);

        TextView names = new TextView(this);
        names.setText("Bà Nà Hills • Sân bay • Mỹ Sơn");
        layout.addView(names);

        Button accessibilityButton = new Button(this);
        accessibilityButton.setText("MỞ CÀI ĐẶT TRỢ NĂNG");
        layout.addView(accessibilityButton);

        accessibilityButton.setOnClickListener(v ->
            startActivity(new Intent(
                Settings.ACTION_ACCESSIBILITY_SETTINGS))
        );

        masterSwitch.setOnCheckedChangeListener((button, checked) -> {
            boolean permission = isAccessibilityEnabled();

            if (checked && !permission) {
                masterSwitch.setChecked(false);
                Toast.makeText(this,
                    "Bạn cần cấp quyền Trợ năng trước",
                    Toast.LENGTH_LONG).show();
                return;
            }

            prefs.edit().putBoolean("enabled", checked).apply();

            masterSwitch.setText(checked
                ? "AI TOOL ĐANG BẬT"
                : "AI TOOL ĐANG TẮT");
        });

        destinationFilter.setOnCheckedChangeListener(
            (button, checked) ->
                prefs.edit().putBoolean(
                    "destinationFilter", checked).apply()
        );

        Button save = new Button(this);
        save.setText("LƯU CÀI ĐẶT");
        layout.addView(save);

        save.setOnClickListener(v -> {
            try {
                float km = Float.parseFloat(
                    minKm.getText().toString().trim());

                if (km < 0) throw new Exception();

                prefs.edit().putFloat("minKm", km).apply();

                Toast.makeText(this,
                    "Đã lưu mức km: " + km,
                    Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                Toast.makeText(this,
                    "Vui lòng nhập số km hợp lệ",
                    Toast.LENGTH_SHORT).show();
            }
        });

        setContentView(layout);
    }

    private boolean isAccessibilityEnabled() {
        String enabled = android.provider.Settings.Secure.getString(
            getContentResolver(),
            android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );

        return enabled != null &&
            enabled.toLowerCase().contains(getPackageName());
    }
}
