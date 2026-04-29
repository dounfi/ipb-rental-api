package com.example.ipb_rental_api;

import com.google.gson.annotations.SerializedName;

public class BarangModel {
    @SerializedName("_id")
    private String id;
    
    @SerializedName("nama_barang")
    private String namaBarang;
    
    private String kategori;
    
    @SerializedName("harga_sewa_per_hari")
    private int hargaSewaPerHari;
    
    private int stok;
    private String deskripsi;
    private String status;
    private String kondisi;

    // Constructor untuk tambah data
    public BarangModel(String namaBarang, String kategori, int hargaSewaPerHari, int stok, String deskripsi, String status, String kondisi) {
        this.namaBarang = namaBarang;
        this.kategori = kategori;
        this.hargaSewaPerHari = hargaSewaPerHari;
        this.stok = stok;
        this.deskripsi = deskripsi;
        this.status = status;
        this.kondisi = kondisi;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public int getHargaSewaPerHari() { return hargaSewaPerHari; }
    public void setHargaSewaPerHari(int hargaSewaPerHari) { this.hargaSewaPerHari = hargaSewaPerHari; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getKondisi() { return kondisi; }
    public void setKondisi(String kondisi) { this.kondisi = kondisi; }
}
