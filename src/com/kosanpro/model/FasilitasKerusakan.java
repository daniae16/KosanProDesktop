package com.kosanpro.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model entitas untuk tabel fasilitas_kerusakan.
 */
public class FasilitasKerusakan {
    private int idLaporan;
    private int idKamar;
    private String namaFasilitas;
    private String jenisCatatan; // "fasilitas", "kerusakan"
    private String kondisi;      // "baik", "rusak ringan", "rusak berat"
    private LocalDate tanggalLapor;
    private String deskripsi;
    private String statusPerbaikan; // "menunggu", "diproses", "selesai"
    private BigDecimal biayaPerbaikan;

    // Atribut relasi untuk tampilan
    private String nomorKamar;

    public FasilitasKerusakan() {
    }

    public int getIdLaporan() {
        return idLaporan;
    }

    public void setIdLaporan(int idLaporan) {
        this.idLaporan = idLaporan;
    }

    public int getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(int idKamar) {
        this.idKamar = idKamar;
    }

    public String getNamaFasilitas() {
        return namaFasilitas;
    }

    public void setNamaFasilitas(String namaFasilitas) {
        this.namaFasilitas = namaFasilitas;
    }

    public String getJenisCatatan() {
        return jenisCatatan;
    }

    public void setJenisCatatan(String jenisCatatan) {
        this.jenisCatatan = jenisCatatan;
    }

    public String getKondisi() {
        return kondisi;
    }

    public void setKondisi(String kondisi) {
        this.kondisi = kondisi;
    }

    public LocalDate getTanggalLapor() {
        return tanggalLapor;
    }

    public void setTanggalLapor(LocalDate tanggalLapor) {
        this.tanggalLapor = tanggalLapor;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getStatusPerbaikan() {
        return statusPerbaikan;
    }

    public void setStatusPerbaikan(String statusPerbaikan) {
        this.statusPerbaikan = statusPerbaikan;
    }

    public BigDecimal getBiayaPerbaikan() {
        return biayaPerbaikan;
    }

    public void setBiayaPerbaikan(BigDecimal biayaPerbaikan) {
        this.biayaPerbaikan = biayaPerbaikan;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }
}
