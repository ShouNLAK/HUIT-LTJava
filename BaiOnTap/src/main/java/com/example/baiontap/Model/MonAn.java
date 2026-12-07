package com.example.baiontap.Model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "MonAn")
public class MonAn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maMon")
    private Integer maMon;

    @NotBlank(message = "Tên món không được để trống")
    @Column(name = "tenMon", nullable = false)
    private String tenMon;

    @NotBlank(message = "Đơn vị tính không được để trống")
    @Column(name = "donViTinh", nullable = false)
    private String donViTinh;

    @NotBlank(message = "Danh mục không được để trống")
    @Column(name = "danhMuc", nullable = false)
    private String danhMuc;

    @NotNull(message = "Thời gian chế biến không được để trống")
    @Min(value = 1, message = "Thời gian chế biến từ 1 đến 120 phút")
    @Max(value = 120, message = "Thời gian chế biến từ 1 đến 120 phút")
    @Column(name = "thoiGianCheBien", nullable = false)
    private Integer thoiGianCheBien;

    @NotNull(message = "Số phần còn lại không được để trống")
    @Min(value = 0, message = "Số phần còn lại phải lớn hơn hoặc bằng 0")
    @Column(name = "soPhanConLai", nullable = false)
    private Integer soPhanConLai;

    @NotNull(message = "Đơn giá không được để trống")
    @DecimalMin(value = "0", inclusive = false, message = "Đơn giá phải lớn hơn 0")
    @Column(name = "donGia", nullable = false)
    private Double donGia;

    public MonAn() {
    }

    public MonAn(Integer maMon, String tenMon, String donViTinh, String danhMuc, Integer thoiGianCheBien, Integer soPhanConLai, Double donGia) {
        this.maMon = maMon;
        this.tenMon = tenMon;
        this.donViTinh = donViTinh;
        this.danhMuc = danhMuc;
        this.thoiGianCheBien = thoiGianCheBien;
        this.soPhanConLai = soPhanConLai;
        this.donGia = donGia;
    }

    public Integer getMaMon() {
        return maMon;
    }

    public void setMaMon(Integer maMon) {
        this.maMon = maMon;
    }

    public String getTenMon() {
        return tenMon;
    }

    public void setTenMon(String tenMon) {
        this.tenMon = tenMon;
    }

    public String getDonViTinh() {
        return donViTinh;
    }

    public void setDonViTinh(String donViTinh) {
        this.donViTinh = donViTinh;
    }

    public String getDanhMuc() {
        return danhMuc;
    }

    public void setDanhMuc(String danhMuc) {
        this.danhMuc = danhMuc;
    }

    public Integer getThoiGianCheBien() {
        return thoiGianCheBien;
    }

    public void setThoiGianCheBien(Integer thoiGianCheBien) {
        this.thoiGianCheBien = thoiGianCheBien;
    }

    public Integer getSoPhanConLai() {
        return soPhanConLai;
    }

    public void setSoPhanConLai(Integer soPhanConLai) {
        this.soPhanConLai = soPhanConLai;
    }

    public Double getDonGia() {
        return donGia;
    }

    public void setDonGia(Double donGia) {
        this.donGia = donGia;
    }
}
