package com.kosanpro.model;

import java.math.BigDecimal;

/**
 * Model entitas untuk tabel kamar.
 */
public class Kamar {
    private int idKamar;
    private String nomorKamar;
    private String tipeKamar;
    private BigDecimal hargaSewa;
    private String statusKamar; // "kosong", "terisi", "perbaikan"
    private String keterangan;

    public Kamar() {
    }

    public Kamar(int idKamar, String nomorKamar, String tipeKamar, BigDecimal hargaSewa, String statusKamar, String keterangan) {
        this.idKamar = idKamar;
        this.nomorKamar = nomorKamar;
        this.tipeKamar = tipeKamar;
        this.hargaSewa = hargaSewa;
        this.statusKamar = statusKamar;
        this.keterangan = keterangan;
    }

    public int getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(int idKamar) {
        this.idKamar = idKamar;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public String getTipeKamar() {
        return tipeKamar;
    }

    public void setTipeKamar(String tipeKamar) {
        this.tipeKamar = tipeKamar;
    }

    public BigDecimal getHargaSewa() {
        return hargaSewa;
    }

    public void setHargaSewa(BigDecimal hargaSewa) {
        this.hargaSewa = hargaSewa;
    }

    public String getStatusKamar() {
        return statusKamar;
    }

    public void setStatusKamar(String statusKamar) {
        this.statusKamar = statusKamar;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }

    @Override
    public String toString() {
        return nomorKamar + " - " + tipeKamar + " (" + statusKamar + ")";
    }
}
