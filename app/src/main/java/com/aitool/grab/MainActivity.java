
package com.aitool.grab;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.text.InputType;
import android.content.ClipboardManager;
import android.content.ClipData;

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

    private void addText(String value, int size) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(Color.BLACK);
        text.setGravity(Gravity.CENTER);
        text.setPadding(0, dp(10), 0, dp(10));

        layout.addView(text);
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
        addText("NHẬP MẬT KHẨU", 18);

        EditText password = new EditText(this);

        password.setHint("Mật khẩu");
        password.setGravity(Gravity.CENTER);

        password.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_VARIATION_PASSWORD
        );

        layout.addView(password);

        Button activate = addButton("KÍCH HOẠT");

        activate.setOnClickListener(v -> {

            if (PASSWORD.equals(
                    password.getText().toString())) {

                prefs.edit()
                        .putBoolean("activated", true)
                        .apply();

                showMainScreen();

            } else {

                Toast.makeText(
                        this,
                        "Sai mật khẩu",
                        Toast.LENGTH_SHORT
                ).show();

                password.setText("");
            }
        });
    }

    private void showMainScreen() {

        setupLayout();

        addText("AI TOOL", 30);

        addText("TRỢ LÝ NHẬN DIỆN CUỐC GRAB", 16);

        EditText minKm = new EditText(this);

        minKm.setHint("Số km tối thiểu");
        minKm.setGravity(Gravity.CENTER);

        minKm.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        minKm.setText(
                prefs.getString("min_km", "2")
        );

        layout.addView(minKm);

        Switch destinationFilter = new Switch(this);

        destinationFilter.setText("LỌC TÊN ĐIỂM ĐẾN");

        destinationFilter.setChecked(
                prefs.getBoolean("destinationFilter", false)
        );

        layout.addView(destinationFilter);

        addText(
                "Bà Nà Hills • Sân bay • Mỹ Sơn",
                14
        );

        Switch master = new Switch(this);

        master.setText("BẬT / TẮT AI TOOL");

        master.setChecked(
                prefs.getBoolean("enabled", false)
        );

        layout.addView(master);

        master.setOnCheckedChangeListener(
                (button, checked) -> {

                    prefs.edit()
                            .putBoolean("enabled", checked)
                            .apply();

                    Toast.makeText(
                            this,
                            checked
                                    ? "AI TOOL ĐÃ BẬT"
                                    : "AI TOOL ĐÃ TẮT",
                            Toast.LENGTH_SHORT
                    ).show();
                }
        );

        Button save = addButton("LƯU CÀI ĐẶT");

        save.setOnClickListener(v -> {

            prefs.edit()
                    .putString(
                            "min_km",
                            minKm.getText().toString()
                    )
                    .putBoolean(
                            "destinationFilter",
                            destinationFilter.isChecked()
                    )
                    .apply();

            Toast.makeText(
                    this,
                    "Đã lưu",
                    Toast.LENGTH_SHORT
            ).show();
        });

        Button accessibility =
                addButton("BẬT QUYỀN TRỢ NĂNG");

        accessibility.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            Settings.ACTION_ACCESSIBILITY_SETTINGS
                    )
            );
        });

        Button viewDump =
                addButton("XEM DỮ LIỆU MÀN HÌNH GRAB");

        viewDump.setOnClickListener(v -> showScreenDump());
    }

    private void showScreenDump() {

        String dump = prefs.getString("screen_dump", "");

        if (dump == null || dump.trim().isEmpty()) {

            dump = "Chưa có dữ liệu màn hình.\n\n" +
                    "Hãy bật AI TOOL, bật quyền Trợ năng, " +
                    "sau đó mở màn hình cuốc Grab để ghi dữ liệu.";
        }

        // SỬA LỖI JAVA LAMBDA TẠI ĐÂY
        final String dumpFinal = dump;

        ScrollView scroll = new ScrollView(this);

        TextView content = new TextView(this);

        content.setText(dumpFinal);
        content.setTextSize(13);
        content.setTextIsSelectable(true);

        content.setPadding(
                dp(12),
                dp(12),
                dp(12),
                dp(12)
        );

        scroll.addView(content);

        new AlertDialog.Builder(this)

                .setTitle("DỮ LIỆU MÀN HÌNH GRAB")

                .setView(scroll)

                .setPositiveButton("ĐÓNG", null)

                .setNeutralButton(
                        "CHÉP DỮ LIỆU",
                        (dialog, which) -> {

                            ClipboardManager clipboard =
                                    (ClipboardManager)
                                    getSystemService(
                                            CLIPBOARD_SERVICE
                                    );

                            clipboard.setPrimaryClip(
                                    ClipData.newPlainText(
                                            "Grab screen data",
                                            dumpFinal
                                    )
                            );

                            Toast.makeText(
                                    this,
                                    "Đã chép dữ liệu",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                )

                .show();
    }
}
