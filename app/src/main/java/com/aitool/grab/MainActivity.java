package com.aitool.grab;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    EditText minKm;
    Switch destinationFilter;
    Switch masterSwitch;
    TextView accessibilityStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 35, 25, 25);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("🤖 AI TOOL");
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("TRỢ LÝ TỰ ĐỘNG NHẬN CUỐC GRAB");
        subtitle.setTextSize(15);
        layout.addView(subtitle);

        masterSwitch = new Switch(this);
        masterSwitch.setText("AI TOOL ĐANG TẮT");
        layout.addView(masterSwitch);

        masterSwitch.setOnCheckedChangeListener((button, checked) -> {
            masterSwitch.setText(checked ? "AI TOOL ĐANG BẬT" : "AI TOOL ĐANG TẮT");
        });

        TextView kmLabel = new TextView(this);
        kmLabel.setText("SỐ KM ĐIỂM ĐẾN TỐI THIỂU");
        kmLabel.setTextSize(17);
        layout.addView(kmLabel);

        minKm = new EditText(this);
        minKm.setHint("Ví dụ: 2");
        minKm.setInputType(8194);
        layout.addView(minKm);

        destinationFilter = new Switch(this);
        destinationFilter.setText("LỌC TÊN ĐIỂM ĐẾN");
        layout.addView(destinationFilter);

        TextView names = new TextView(this);
        names.setText("Bà Nà Hills • Sân bay • Mỹ Sơn");
        names.setTextSize(16);
        layout.addView(names);

        Button accessibilityButton = new Button(this);
        accessibilityButton.setText("CẤP QUYỀN TRỢ NĂNG");
        layout.addView(accessibilityButton);

        accessibilityButton.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        );

        accessibilityStatus = new TextView(this);
        accessibilityStatus.setText("Hãy bật AI TOOL trong phần Trợ năng Android.");
        layout.addView(accessibilityStatus);

        setContentView(layout);
    }
}
