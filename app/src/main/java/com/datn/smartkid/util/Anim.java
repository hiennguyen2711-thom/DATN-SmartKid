package com.datn.smartkid.util;

import android.animation.ObjectAnimator;
import android.view.View;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;

/** Các hiệu ứng nhỏ dùng chung: nảy, bật ra, lắc. */
public final class Anim {
    private Anim() {}

    /** Hiện dần và bật to từ nhỏ (dùng cho lúc vào màn hình). */
    public static void popIn(View v, long delayMs) {
        v.setAlpha(0f);
        v.setScaleX(0.5f);
        v.setScaleY(0.5f);
        v.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(delayMs).setDuration(450)
                .setInterpolator(new OvershootInterpolator(2f)).start();
    }

    /** Rơi từ trên xuống rồi nảy (nhân vật ở màn chào). */
    public static void dropIn(View v, float fromY, long delayMs) {
        v.setAlpha(0f);
        v.setTranslationY(-fromY);
        v.animate().alpha(1f).translationY(0f)
                .setStartDelay(delayMs).setDuration(900)
                .setInterpolator(new BounceInterpolator()).start();
    }

    /** Phình to rồi thu lại: phản hồi khi bé làm đúng. */
    public static void pop(View v) {
        v.animate().cancel();
        v.animate().scaleX(1.18f).scaleY(1.18f).setDuration(120)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(180)
                        .setInterpolator(new OvershootInterpolator(3f)).start()).start();
    }

    /** Nhún lên xuống vài lần (nhân vật ăn mừng). */
    public static void hop(View v) {
        v.animate().translationY(-18f).setDuration(220).withEndAction(() ->
                v.animate().translationY(0f).setDuration(420)
                        .setInterpolator(new BounceInterpolator()).start()).start();
    }

    /** Lắc ngang vài lần: phản hồi khi nhập sai mã PIN. */
    public static void shake(View v) {
        float d = 10f * v.getResources().getDisplayMetrics().density;
        ObjectAnimator a = ObjectAnimator.ofFloat(v, View.TRANSLATION_X,
                0f, d, -d, d * 0.6f, -d * 0.6f, d * 0.3f, 0f);
        a.setDuration(380);
        a.start();
    }
}
