package com.datn.smartkid.data.remote;

import java.util.ArrayList;
import java.util.List;

public class BaoCaoYeuCau {
    public TuanNay tuanNay = new TuanNay();
    public List<KyNang> theoKyNang = new ArrayList<>();
    public List<String> baiHaySai = new ArrayList<>();

    public static class TuanNay { public int soBai, tongSao, phutHoc; }

    public static class KyNang {
        public String kyNang;
        public int soBai;
        public double diemTB, saiTB, giayTB;
    }
}