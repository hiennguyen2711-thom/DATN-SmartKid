package com.datn.smartkid.data.local.entity;

import com.datn.smartkid.util.CapDo;
import com.datn.smartkid.util.Constants;

import java.util.UUID;
import androidx.room.ColumnInfo;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ho_so_be")
public class HoSoBe {
    @PrimaryKey(autoGenerate = true)   // id tự tăng
    public int id;
    @NonNull public String ten = "";
    public long ngaySinh;              // mili-giây, có thể để 0 nếu chưa nhập
    public int avatar;                 // chỉ số trong Constants.AVATARS
    public int capDo = 1;              // cấp độ chung 1..3 (trung bình các kỹ năng; khởi điểm theo tuổi)
    // Cấp độ riêng từng kỹ năng (1..3). 0 = chưa xác định -> dùng capDo. AdaptiveEngine cập nhật các cột này.
    @ColumnInfo(defaultValue = "0") public int capChu;
    @ColumnInfo(defaultValue = "0") public int capSo;
    @ColumnInfo(defaultValue = "0") public int capMau;
    @ColumnInfo(defaultValue = "0") public int capHinh;
    @ColumnInfo(defaultValue = "0") public int capNet;     // tập viết nét
    @ColumnInfo(defaultValue = "0") public int capSong;    // kỹ năng sống & tâm lý
    // Mã định danh dùng chung giữa các máy khi đồng bộ (id tự tăng thì mỗi máy một khác)
    @NonNull @ColumnInfo(defaultValue = "") public String uid = UUID.randomUUID().toString();
    @ColumnInfo(defaultValue = "0") public long capNhat = System.currentTimeMillis();   // lần sửa gần nhất

    /** Cấp độ hiện tại của một kỹ năng (CHU/NET/SO/MAU/HINH/SONG). */
    public int capHienTai(String ky) {
        int c;
        if (Constants.CHU.equals(ky)) c = capChu;
        else if (Constants.NET.equals(ky)) c = capNet;
        else if (Constants.SO.equals(ky)) c = capSo;
        else if (Constants.MAU.equals(ky)) c = capMau;
        else if (Constants.SONG.equals(ky)) c = capSong;
        else c = capHinh;
        return CapDo.kep(c <= 0 ? capDo : c);
    }

    public void datCap(String ky, int cap) {
        cap = CapDo.kep(cap);
        if (Constants.CHU.equals(ky)) capChu = cap;
        else if (Constants.NET.equals(ky)) capNet = cap;
        else if (Constants.SO.equals(ky)) capSo = cap;
        else if (Constants.MAU.equals(ky)) capMau = cap;
        else if (Constants.SONG.equals(ky)) capSong = cap;
        else capHinh = cap;
        capDo = capTrungBinh();
    }

    /** Cấp chung = trung bình làm tròn của các kỹ năng. */
    public int capTrungBinh() {
        float t = 0;
        for (String k : CapDo.KY_NANG) t += capHienTai(k);
        return CapDo.kep(Math.round(t / CapDo.KY_NANG.length));
    }

    /** Đặt cấp khởi điểm theo tuổi cho mọi kỹ năng. */
    public void datCapTheoTuoi() {
        int c = CapDo.capKhoiDiem(CapDo.tuoi(ngaySinh));
        capDo = c; capChu = c; capSo = c; capMau = c; capHinh = c; capNet = c; capSong = c;
    }
}