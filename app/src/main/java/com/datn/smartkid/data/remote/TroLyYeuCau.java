package com.datn.smartkid.data.remote;

import java.util.ArrayList;
import java.util.List;

public class TroLyYeuCau {
    public String tin;
    public List<Luot> lichSu = new ArrayList<>();

    public static class Luot { public String vaiTro, noiDung; }   // vaiTro: BE hoặc AI
}