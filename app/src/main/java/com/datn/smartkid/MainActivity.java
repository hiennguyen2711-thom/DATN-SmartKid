package com.datn.smartkid;

import com.datn.smartkid.data.sync.SyncManager;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;

import com.datn.smartkid.data.content.ContentImporter;
import com.datn.smartkid.util.AppSettings;
import com.datn.smartkid.util.SessionManager;
import com.datn.smartkid.util.Sfx;

public class MainActivity extends AppCompatActivity {
    /** Cỡ chữ hệ thống tối đa app chấp nhận: giao diện của bé dựng với kích thước cố định. */
    private static final float FONT_SCALE_MAX = 1.15f;

    @Override
    protected void attachBaseContext(Context base) {
        Configuration cfg = base.getResources().getConfiguration();
        if (cfg.fontScale > FONT_SCALE_MAX) {      // chữ quá to làm nút và bảng bị tràn, lệch chữ
            Configuration moi = new Configuration(cfg);
            moi.fontScale = FONT_SCALE_MAX;
            base = base.createConfigurationContext(moi);
        }
        super.attachBaseContext(base);
    }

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

        Sfx.setBat(new AppSettings(this).amThanh());   // áp dụng công tắc âm thanh ngay khi mở app
        // Nạp / cập nhật toàn bộ bài học từ assets/noi_dung.json (chạy nền, chỉ làm khi cần)
        ContentImporter.napNeuCan(this);

        // Kiểm tra giới hạn ngay khi chuyển màn (đổi bé, mở lại app), không đợi tới nhịp 30 giây
        NavHostFragment nhf = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host);
        if (nhf != null) {
            nhf.getNavController().addOnDestinationChangedListener(
                    (nc, dich, args) -> host.post(() -> kiemTraGioiHan(false)));
        }
    }
    private static final int NHIP_GIAY = 30;
    private final Handler hd = new Handler(Looper.getMainLooper());
    private final Runnable nhip = new Runnable() {
        @Override public void run() {
            kiemTraGioiHan(true);
            hd.postDelayed(this, NHIP_GIAY * 1000L);
        }
    };

    @Override
    protected void onStart() {
        super.onStart();
        findViewById(R.id.nav_host).post(() -> kiemTraGioiHan(false));   // mở lại app lúc đã hết giờ: chặn ngay
        hd.postDelayed(nhip, NHIP_GIAY * 1000L);
        SyncManager.lenLich(this);         // mở app: kéo dữ liệu mới từ tài khoản (nếu đã đăng nhập)
    }

    @Override
    protected void onStop() {
        super.onStop();
        SyncManager.lenLich(this);         // ra nền: đẩy phần chưa kịp đồng bộ
        hd.removeCallbacks(nhip);          // app ra nền thì không đếm giờ
    }

    /** cong = true: cộng NHIP_GIAY giây vào thời gian đã dùng hôm nay trước khi kiểm tra. */
    private void kiemTraGioiHan(boolean cong) {
        int beId = new SessionManager(this).getCurrentBeId();
        if (beId <= 0) return;
        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host);
        if (host == null) return;
        NavController nav = host.getNavController();
        NavDestination d = nav.getCurrentDestination();
        if (d == null) return;
        int id = d.getId();
        // Không đếm và không chặn ở các màn này
        if (id == R.id.splashFragment || id == R.id.profileFragment || id == R.id.pinFragment
                || id == R.id.phuHuynhFragment || id == R.id.hetGioFragment) return;
        AppSettings st = new AppSettings(this);
        if (cong) st.congGiay(beId, NHIP_GIAY);
        if (st.daHetGio(beId)) nav.navigate(R.id.hetGioFragment);
    }
}
