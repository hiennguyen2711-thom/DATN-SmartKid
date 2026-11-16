package com.datn.smartkid.util;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.MetricAffectingSpan;

/** Ghép chữ hoa + chữ thường theo mẫu chữ viết trong trường tiểu học (cả hai đều viết tay). Ví dụ: Aa, Ăă, Đđ. */
public final class ChuMau {
    private ChuMau() {}

    public static CharSequence capDoi(Context c, String hoa, String thuong) {
        SpannableStringBuilder sb = new SpannableStringBuilder();
        sb.append(hoa);
        sb.append(thuong);
        sb.setSpan(new FontSpan(Fonts.chuViet(c)), 0, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return sb;
    }

    /** Đổi font cho một đoạn chữ (TypefaceSpan(Typeface) chỉ có từ API 28, app hỗ trợ từ API 24). */
    private static final class FontSpan extends MetricAffectingSpan {
        private final Typeface tf;
        FontSpan(Typeface tf) { this.tf = tf; }
        @Override public void updateDrawState(TextPaint p) { p.setTypeface(tf); }
        @Override public void updateMeasureState(TextPaint p) { p.setTypeface(tf); }
    }
}
