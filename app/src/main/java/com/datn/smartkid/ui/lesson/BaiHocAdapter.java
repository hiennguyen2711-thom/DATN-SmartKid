package com.datn.smartkid.ui.lesson;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.datn.smartkid.data.local.entity.BaiHoc;
import com.datn.smartkid.databinding.ItemBaiHocBinding;

public class BaiHocAdapter extends ListAdapter<BaiHoc, BaiHocAdapter.VH> {

    public interface OnClick { void onClick(BaiHoc bai); }
    private final OnClick listener;

    private static final DiffUtil.ItemCallback<BaiHoc> DIFF = new DiffUtil.ItemCallback<BaiHoc>() {
        @Override public boolean areItemsTheSame(@NonNull BaiHoc a, @NonNull BaiHoc b) { return a.id == b.id; }
        @Override public boolean areContentsTheSame(@NonNull BaiHoc a, @NonNull BaiHoc b) {
            return a.tieuDe.equals(b.tieuDe) && a.capDo == b.capDo;
        }
    };

    public BaiHocAdapter(OnClick l) { super(DIFF); listener = l; }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(ItemBaiHocBinding.inflate(LayoutInflater.from(p.getContext()), p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        BaiHoc b = getItem(pos);
        h.b.tvIcon.setText(icon(b.loaiBai));
        h.b.tvTieuDe.setText(b.tieuDe);
        h.b.tvCap.setText("Cấp " + b.capDo);
        h.itemView.setOnClickListener(v -> listener.onClick(b));
    }

    private static String icon(String loai) {
        switch (loai) {
            case "TO_CHU": case "TO_MAU": return "✏️";
            case "KEO_THA": case "PHAN_LOAI": case "TANGRAM": return "🧩";
            default: return "👆";
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemBaiHocBinding b;
        VH(ItemBaiHocBinding b) { super(b.getRoot()); this.b = b; }
    }
}
