package com.kosanpro.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model entitas untuk tabel pembayaran beserta atribut tampilan relasi.
 */
public class Pembayaran {
    private int idPembayaran;
    private int idSewa;
    private int idPengguna;
    private LocalDate periode; // Tanggal 1 pada bulan tagihan
    private BigDecimal jumlahTagihan;
    private BigDecimal jumlahBayar;
    private LocalDate tanggalBayar;
    private String metodeBayar; // "tunai", "transfer"
    private String statusBayar; // "belum", "sebagian", "lunas"

    // Atribut relasi untuk tampilan
    private String nomorKamar;
    private String namaPenyewa;
    private String namaPengguna;
    private int tglJatuhTempo;

    public Pembayaran() {
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public int getIdSewa() {
        return idSewa;
    }

    public void setIdSewa(int idSewa) {
        this.idSewa = idSewa;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public LocalDate getPeriode() {
        return periode;
    }

    public void setPeriode(LocalDate periode) {
        this.periode = periode;
    }

    public BigDecimal getJumlahTagihan() {
        return jumlahTagihan;
    }

    public void setJumlahTagihan(BigDecimal jumlahTagihan) {
        this.jumlahTagihan = jumlahTagihan;
    }

    public BigDecimal getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(BigDecimal jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public LocalDate getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(LocalDate tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public void setMetodeBayar(String metodeBayar) {
        this.metodeBayar = metodeBayar;
    }

    public String getStatusBayar() {
        return statusBayar;
    }

    public void setStatusBayar(String statusBayar) {
        this.statusBayar = statusBayar;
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

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    public int getTglJatuhTempo() {
        return tglJatuhTempo;
    }

    public void setTglJatuhTempo(int tglJatuhTempo) {
        this.tglJatuhTempo = tglJatuhTempo;
    }

    public BigDecimal getSisaTagihan() {
        if (jumlahTagihan == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal bayar = jumlahBayar == null ? BigDecimal.ZERO : jumlahBayar;
        BigDecimal sisa = jumlahTagihan.subtract(bayar);
        return sisa.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : sisa;
    }
}
