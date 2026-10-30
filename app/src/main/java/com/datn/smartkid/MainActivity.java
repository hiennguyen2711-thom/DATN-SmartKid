package com.datn.smartkid;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.datn.smartkid.data.content.ContentImporter;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);              // nền trời phủ tới sát mép màn hình
        setContentView(R.layout.activity_main);

        // Chừa chỗ cho thanh trạng thái / thanh điều hướng; phần nền vẫn vẽ tràn phía sau
        View host = findViewById(R.id.nav_host);
        ViewCompat.setOnApplyWindowInsetsListener(host, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        // Nền trời sáng nên icon thanh trạng thái dùng màu tối
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), host);
        c.setAppearanceLightStatusBars(true);
        c.setAppearanceLightNavigationBars(true);

        // Nạp / cập nhật toàn bộ bài học từ assets/noi_dung.json (chạy nền, chỉ làm khi cần)
        ContentImporter.napNeuCan(this);
    }
}
