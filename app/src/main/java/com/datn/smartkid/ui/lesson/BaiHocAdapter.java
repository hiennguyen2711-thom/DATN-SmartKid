package com.datn.smartkid.ui.lesson;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.data.local.model.BaiHocItem;
import com.datn.smartkid.R;
import com.datn.smartkid.databinding.ItemBaiHocBinding;
import com.datn.smartkid.util.CapDo;
import com.datn.smartkid.util.Constants;

public class BaiHocAdapter extends ListAdapter<BaiHocItem, BaiHocAdapter.VH> {

    /** Truyền cả BaiHocItem để màn danh sách biết bài đó có đang bị khóa không. */
    public interface OnClick { void onClick(BaiHocItem item); }
    private final OnClick listener;

    private static final DiffUtil.ItemCallback<BaiHocItem> DIFF = new DiffUtil.ItemCallback<BaiHocItem>() {
        @Override public boolean areItemsTheSame(@NonNull BaiHocItem a, @NonNull BaiHocItem b) {
            return a.bai.id == b.bai.id;
        }
        @Override public boolean areContentsTheSame(@NonNull BaiHocItem a, @NonNull BaiHocItem b) {
            return a.bai.tieuDe.equals(b.bai.tieuDe) && a.bai.capDo == b.bai.capDo
                    && a.bai.loaiBai.equals(b.bai.loaiBai)
                    && a.saoTotNhat == b.saoTotNhat && a.canOn == b.canOn
                    && a.khoa == b.khoa && a.soLanLam == b.soLanLam;
        }
    };

    public BaiHocAdapter(OnClick l) { super(DIFF); listener = l; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(ItemBaiHocBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        BaiHocItem it = getItem(pos);
        h.b.imgIcon.setImageResource(it.khoa ? R.drawable.ic_lock : icon(it.bai.loaiBai));
        h.b.imgIcon.setBackgroundResource(Constants.huyHieuRes(it.bai.kyNang));
        h.b.tvTieuDe.setText(it.bai.tieuDe);
        h.b.tvCap.setText(CapDo.dangBai(it.bai));     // Học mới / Luyện tập / Thử thách
        h.b.tvOn.setVisibility(it.canOn == 1 && !it.khoa ? View.VISIBLE : View.GONE);
        ImageView[] sao = {h.b.imgStar1, h.b.imgStar2, h.b.imgStar3};
        for (int i = 0; i < 3; i++) {
            sao[i].setImageResource(i < it.saoTotNhat ? R.drawable.ic_star : R.drawable.ic_star_off);
            sao[i].setVisibility(it.khoa ? View.INVISIBLE : View.VISIBLE);   // bài khóa: ẩn sao
        }
        h.itemView.setAlpha(it.khoa ? 0.55f : 1f);                          // bài khóa: làm mờ
        h.itemView.setOnClickListener(v -> listener.onClick(it));
    }

    private static int icon(String loai) {
        switch (loai) {
            case "TO_CHU": case "TO_NET": case "TO_MAU": return R.drawable.ic_pencil;
            case "KEO_THA": case "PHAN_LOAI": case "TANGRAM": return R.drawable.ic_puzzle;
            default: return R.drawable.ic_tap;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemBaiHocBinding b;
        VH(ItemBaiHocBinding b) { super(b.getRoot()); this.b = b; }
    }
}
