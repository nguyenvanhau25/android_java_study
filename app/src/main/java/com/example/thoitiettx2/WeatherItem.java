package com.example.thoitiettx2;

import java.io.Serializable;

public class WeatherItem implements Serializable {
    private String maKhuVuc;
    private int nhietDo;
    private int doAm;
    private String kieuThoiTiet;

    public WeatherItem(String maKhuVuc, int nhietDo, int doAm, String kieuThoiTiet) {
        this.maKhuVuc = maKhuVuc;
        this.nhietDo = nhietDo;
        this.doAm = doAm;
        this.kieuThoiTiet = kieuThoiTiet;
    }
    public String toFileLine() {
        return maKhuVuc + "," + nhietDo + "," + doAm + "," + kieuThoiTiet;
    }
    public String getMaKhuVuc()       { return maKhuVuc; }
    public int getNhietDo()           { return nhietDo; }
    public int getDoAm()              { return doAm; }
    public String getKieuThoiTiet()   { return kieuThoiTiet; }

    public void setMaKhuVuc(String maKhuVuc)         { this.maKhuVuc = maKhuVuc; }
    public void setNhietDo(int nhietDo)              { this.nhietDo = nhietDo; }
    public void setDoAm(int doAm)                    { this.doAm = doAm; }
    public void setKieuThoiTiet(String kieuThoiTiet) { this.kieuThoiTiet = kieuThoiTiet; }
}
