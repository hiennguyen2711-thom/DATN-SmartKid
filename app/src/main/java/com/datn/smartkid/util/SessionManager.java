package com.datn.smartkid.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private final SharedPreferences sp; // file nhỏ dạng khóa–giá trị, còn sau khi tắt app


    public SessionManager(Context c) {
        sp = c.getSharedPreferences(Constants.PREFS, Context.MODE_PRIVATE);
    }
    public void setCurrentBeId(int id) { sp.edit().putInt("current_be_id", id).apply(); }
    public int getCurrentBeId() { return sp.getInt("current_be_id", -1); }   // -1 = chưa chọn
}
