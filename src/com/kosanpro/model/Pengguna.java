package com.kosanpro.model;

/**
 * Model entitas untuk tabel pengguna.
 */
public class Pengguna {
    private int idPengguna;
    private String namaLengkap;
    private String username;
    private String passwordHash;
    private String peran; // "pemilik" atau "pengelola"
    private boolean aktif;

    public Pengguna() {
    }

    public Pengguna(int idPengguna, String namaLengkap, String username, String passwordHash, String peran, boolean aktif) {
        this.idPengguna = idPengguna;
        this.namaLengkap = namaLengkap;
        this.username = username;
        this.passwordHash = passwordHash;
        this.peran = peran;
        this.aktif = aktif;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPeran() {
        return peran;
    }

    public void setPeran(String peran) {
        this.peran = peran;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean isPemilik() {
        return "pemilik".equalsIgnoreCase(peran);
    }

    @Override
    public String toString() {
        return namaLengkap + " (" + peran + ")";
    }
}
