package com.datn.smartkid.ui.parent;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.datn.smartkid.R;
import com.datn.smartkid.data.remote.BaoCaoPhanHoi;
import com.datn.smartkid.data.repository.AiRepository;
import com.datn.smartkid.util.AppSettings;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BaoCaoTab extends ScrollView {
    private final int beId;
    private final AiRepository repo;
    private final LinearLayout noiDungBC;
    private final TextView tvThongBao;
    private final TextView nutTao;

    public BaoCaoTab(Context c, int beId) {
        super(c);
        this.beId = beId;
        repo = new AiRepository(c);

        LinearLayout cot = new LinearLayout(c);
        cot.setOrientation(LinearLayout.VERTICAL);
        cot.setPadding(dp(10), dp(10), dp(10), dp(14));
        // giới hạn bề rộng và căn giữa: máy tính bảng không bị kéo giãn
        FrameLayout.LayoutParams lpCot = new FrameLayout.LayoutParams(
                Math.min(c.getResources().getDisplayMetrics().widthPixels, dp(560)),
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL);
        addView(cot, lpCot);
        setClipToPadding(false);

        nutTao = new TextView(c, null, 0, R.style.SK_Btn_Green);
        nutTao.setText("Tạo báo cáo mới");
        cot.addView(nutTao, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        tvThongBao = new TextView(c, null, 0, R.style.SK_Text_Body);
        tvThongBao.setGravity(Gravity.CENTER);
        tvThongBao.setPadding(dp(8), dp(10), dp(8), dp(10));
        cot.addView(tvThongBao);

        noiDungBC = new LinearLayout(c);
        noiDungBC.setOrientation(LinearLayout.VERTICAL);
        cot.addView(noiDungBC);

        if (!new AppSettings(c).aiBaoCao()) {
            nutTao.setVisibility(View.GONE);
            tvThongBao.setText("Báo cáo AI đang tắt. Bật lại ở tab Cài đặt.");
            return;
        }
        nutTao.setOnClickListener(v -> taoMoi());
        taiCu();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private void taiCu() {
        repo.baoCaoMoiNhat(beId, new AiRepository.KetQuaBaoCao() {
            @Override public void xong(BaoCaoPhanHoi bc, long ngay) {
                if (bc == null) {
                    tvThongBao.setText("Chưa có báo cáo nào. Khi bé học ít nhất 5 lượt trong tuần, bấm Tạo báo cáo mới.");
                } else {
                    veBaoCao(bc, ngay);
                }
            }
            @Override public void loi(String thongBao) { tvThongBao.setText(thongBao); }
        });
    }

    private void taoMoi() {
        nutTao.setEnabled(false);
        tvThongBao.setText("Đang nhờ AI viết báo cáo, chờ một chút nhé...");
        repo.taoBaoCao(beId, new AiRepository.KetQuaBaoCao() {
            @Override public void xong(BaoCaoPhanHoi bc, long ngay) {
                nutTao.setEnabled(true);
                veBaoCao(bc, ngay);
            }
            @Override public void loi(String thongBao) {
                nutTao.setEnabled(true);
                tvThongBao.setText(thongBao);     // báo cáo cũ (nếu có) vẫn hiện bên dưới
            }
        });
    }

    private void veBaoCao(BaoCaoPhanHoi bc, long ngay) {
        tvThongBao.setText("Báo cáo lúc "
                + new SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.US).format(new Date(ngay)));
        noiDungBC.removeAllViews();
        noiDungBC.addView(muc("📝 Nhận xét", bc.nhanXet));
        noiDungBC.addView(muc("✅ Điểm mạnh", gach(bc.diemManh)));
        noiDungBC.addView(muc("🌱 Cần cải thiện", gach(bc.canCaiThien)));
        noiDungBC.addView(muc("💡 Gợi ý tuần tới", bc.goiY));
    }

    private String gach(List<String> ds) {
        List<String> ra = new ArrayList<>();
        if (ds != null) for (String s : ds) ra.add("• " + s);
        return TextUtils.join(System.lineSeparator(), ra);
    }

    private View muc(String tieuDe, String noiDung) {
        LinearLayout o = new LinearLayout(getContext());
        o.setOrientation(LinearLayout.VERTICAL);
        o.setBackgroundResource(R.drawable.bg_card);          // bo 24dp: chữ nhiều dòng không bị góc tròn cắt
        o.setPadding(dp(18), dp(14), dp(18), dp(14 + 5));     // +5dp bóng đáy của bg_card
        TextView a = new TextView(getContext(), null, 0, R.style.SK_Text_Label);
        a.setText(tieuDe);
        TextView b = new TextView(getContext(), null, 0, R.style.SK_Text_Body);
        b.setTextSize(16);
        b.setLineSpacing(dp(2), 1f);
        b.setGravity(Gravity.START);
        a.setPadding(0, 0, 0, dp(4));
        b.setText(TextUtils.isEmpty(noiDung) ? "—" : noiDung);
        o.addView(a);
        o.addView(b);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(4), 0, dp(8));
        o.setLayoutParams(lp);
        return o;
    }
}