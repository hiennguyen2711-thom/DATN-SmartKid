package com.datn.smartkid.ui.profile;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.datn.smartkid.data.local.entity.HoSoBe;
import com.datn.smartkid.databinding.ItemProfileBinding;
import com.datn.smartkid.util.Constants;
public class ProfileAdapter extends ListAdapter<HoSoBe, ProfileAdapter.VH> {

    public interface OnClick { void onClick(HoSoBe be); }
    private final OnClick listener;

    private static final DiffUtil.ItemCallback<HoSoBe> DIFF = new DiffUtil.ItemCallback<HoSoBe>() {
        @Override public boolean areItemsTheSame(@NonNull HoSoBe a, @NonNull HoSoBe b) {
            return a.id == b.id;                       // cùng một bé?
        }
        @Override public boolean areContentsTheSame(@NonNull HoSoBe a, @NonNull HoSoBe b) {
            return a.ten.equals(b.ten) && a.avatar == b.avatar;   // nội dung có đổi?
        }
    };

    public ProfileAdapter(OnClick listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemProfileBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        HoSoBe be = getItem(position);
        h.b.imgAvatar.setImageResource(Constants.avatar(be.avatar));
        h.b.tvTen.setText(be.ten);
        h.itemView.setOnClickListener(v -> listener.onClick(be));
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemProfileBinding b;
        VH(ItemProfileBinding b) { super(b.getRoot()); this.b = b; }
    }
}