package com.datn.smartkid.util;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ColorData {
    private ColorData() {}

    public static final Map<String, String[]> EMOJI = new LinkedHashMap<>();
    static {
        EMOJI.put("DO",         new String[]{"🍎", "🍓", "🍒", "🌹"});
        EMOJI.put("VANG",       new String[]{"🍌", "🍋", "🌻", "⭐"});
        EMOJI.put("XANH_LA",    new String[]{"🐸", "🥒", "🍀", "🥦"});
        EMOJI.put("XANH_DUONG", new String[]{"🐳", "🔵", "💧", "🧊"});
    }
}