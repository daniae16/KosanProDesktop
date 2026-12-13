package com.kosanpro.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model entitas untuk tabel sewa beserta atribut tampilan relasi.
 */
public class Sewa {
    private int idSewa;
    private int idKamar;
    private int idPenyewa;
    private LocalDate tanggalMasuk;
    private LocalDate tanggalKeluar;
    private int tglJatuhTempo;
    private BigDecimal hargaDisepakati;
    private BigDecimal deposit;
    private String statusSewa; // "aktif" atau "selesai"

    // Atribut relasi untuk tampilan
    private String nomorKamar;
    private String namaPenyewa;
    private String noHpPenyewa;

    public Sewa() {
    }

    public int getIdSewa() {
        return idSewa;
    }

    public void setIdSewa(int idSewa) {
        this.idSewa = idSewa;
    }

    public int getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(int idKamar) {
        this.idKamar = idKamar;
    }

    public int getIdPenyewa() {
        return idPenyewa;
    }

    public void setIdPenyewa(int idPenyewa) {
        this.idPenyewa = idPenyewa;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public LocalDate getTanggalKeluar() {
        return tanggalKeluar;
    }

    public void setTanggalKeluar(LocalDate tanggalKeluar) {
        this.tanggalKeluar = tanggalKeluar;
    }

    public int getTglJatuhTempo() {
        return tglJatuhTempo;
    }

    public void setTglJatuhTempo(int tglJatuhTempo) {
        this.tglJatuhTempo = tglJatuhTempo;
    }

    public BigDecimal getHargaDisepakati() {
        return hargaDisepakati;
    }

    public void setHargaDisepakati(BigDecimal hargaDisepakati) {
        this.hargaDisepakati = hargaDisepakati;
    }

    public BigDecimal getDeposit() {
        return deposit;
    }

    public void setDeposit(BigDecimal deposit) {
        this.deposit = deposit;
    }

    public String getStatusSewa() {
        return statusSewa;
    }

    public void setStatusSewa(String statusSewa) {
        this.statusSewa = statusSewa;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public String getNamaPenyewa() {
        return namaPenyewa;
    }

    public void setNamaPenyewa(String namaPenyewa) {
        this.namaPenyewa = namaPenyewa;
    }

    public String getNoHpPenyewa() {
        return noHpPenyewa;
    }

    public void setNoHpPenyewa(String noHpPenyewa) {
        this.noHpPenyewa = noHpPenyewa;
    }

    @Override
    public String toString() {
        return (nomorKamar != null ? nomorKamar : "Kamar#" + idKamar)
                + " - "
                + (namaPenyewa != null ? namaPenyewa : "Penyewa#" + idPenyewa);
    }
}
