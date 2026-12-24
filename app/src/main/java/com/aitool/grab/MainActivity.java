
package com.aitool.grab;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.text.InputType;

public class MainActivity extends Activity {

    private static final String PASSWORD = "2525";
    private SharedPreferences prefs;
    private LinearLayout layout;

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("AITool", MODE_PRIVATE);

        if (prefs.getBoolean("activated", false)) {
            showMainScreen();
        } else {
            showPasswordScreen();
        }
    }

    private void setupLayout() {
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dp(24), dp(24), dp(24), dp(24));
        layout.setBackgroundColor(Color.rgb(245, 248, 255));
        setContentView(layout);
    }

    private TextView addText(String value, int size) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(Color.BLACK);
        text.setGravity(Gravity.CENTER);
        text.setPadding(0, dp(12), 0, dp(12));
        layout.addView(text);
        return text;
    }

    private Button addButton(String value) {
        Button button = new Button(this);
        button.setText(value);
        layout.addView(button);
        return button;
    }

    private void showPasswordScreen() {
        setupLayout();

        addText("AI TOOL", 30);
        addText("NHẬP MẬT KHẨU ĐỂ KÍCH HOẠT", 17);

        EditText password = new EditText(this);
        password.setHint("Nhập mật khẩu");
        password.setGravity(Gravity.CENTER);
        password.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_VARIATION_PASSWORD
        );
        layout.addView(password);

        Button activate = addButton("KÍCH HOẠT");

        activate.setOnClickListener(v -> {
            String entered = password.getText().toString();

            if (PASSWORD.equals(entered)) {
                prefs.edit()
                        .putBoolean("activated", true)
                        .apply();

                Toast.makeText(this,
                        "Kích hoạt thành công",
                        Toast.LENGTH_SHORT).show();

                showMainScreen();

            } else {
                Toast.makeText(this,
                        "Sai mật khẩu!",
                        Toast.LENGTH_SHORT).show();

                password.setText("");
            }
        });
    }

    private void showMainScreen() {
        setupLayout();

        addText("AI TOOL", 30);
        addText("TRỢ LÝ NHẬN DIỆN CUỐC GRAB", 17);

        EditText minKm = new EditText(this);
        minKm.setHint("Số km tối thiểu");
        minKm.setInputType(InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL);
        minKm.setGravity(Gravity.CENTER);
        minKm.setText(prefs.getString("min_km", "2"));
        layout.addView(minKm);

        Switch destinationFilter = new Switch(this);
        destinationFilter.setText("LỌC TÊN ĐIỂM ĐẾN");
        destinationFilter.setTextSize(17);
        destinationFilter.setChecked(
                prefs.getBoolean("destinationFilter", false));
        layout.addView(destinationFilter);

        addText("Điểm đến được nhận:", 16);
        addText("Bà Nà Hills • Sân bay • Mỹ Sơn", 15);

        Switch master = new Switch(this);
        master.setText("BẬT / TẮT AI TOOL");
        master.setTextSize(18);
        master.setChecked(prefs.getBoolean("enabled", false));
        layout.addView(master);

        Button save = addButton("LƯU CÀI ĐẶT");

        save.setOnClickListener(v -> {
            prefs.edit()
                    .putString("min_km",
                            minKm.getText().toString())
                    .putBoolean("destinationFilter",
                            destinationFilter.isChecked())
                    .apply();

            Toast.makeText(this,
                    "Đã lưu cài đặt",
                    Toast.LENGTH_SHORT).show();
        });

        master.setOnCheckedChangeListener((button, checked) -> {
            prefs.edit()
                    .putBoolean("enabled", checked)
                    .apply();
        });

        Button accessibility = addButton(
                "BẬT QUYỀN TRỢ NĂNG");

        accessibility.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Settings.ACTION_ACCESSIBILITY_SETTINGS);
            startActivity(intent);
        });
    }
}
