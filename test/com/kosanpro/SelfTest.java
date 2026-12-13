package com.kosanpro;

import com.kosanpro.util.PasswordUtil;
import com.kosanpro.util.ValidationUtil;
import java.math.BigDecimal;
import java.time.LocalDate;

public class SelfTest {
    public static void main(String[] args) {
        String hPemilik = PasswordUtil.hashPassword("pemilik123");
        String hPengelola = PasswordUtil.hashPassword("pengelola123");
        if (!PasswordUtil.verifyPassword("pemilik123", hPemilik)) {
            throw new AssertionError("Verifikasi pemilik gagal");
        }
        if (PasswordUtil.verifyPassword("salah", hPemilik)) {
            throw new AssertionError("Password salah seharusnya ditolak");
        }
        if (!PasswordUtil.verifyPassword("pengelola123", hPengelola)) {
            throw new AssertionError("Verifikasi pengelola gagal");
        }
        BigDecimal d = ValidationUtil.parsePositiveDecimal("650.000", "Harga");
        if (d.compareTo(new BigDecimal("650000")) != 0) {
            throw new AssertionError("Parse decimal gagal");
        }
        LocalDate dt = ValidationUtil.parseIsoDate("2026-11-15", "Tanggal");
        if (!dt.equals(LocalDate.of(2026, 11, 15))) {
            throw new AssertionError("Parse tanggal gagal");
        }
        System.out.println("SELF_TEST_OK");
        System.out.println("HASH_PEMILIK=" + hPemilik);
        System.out.println("HASH_PENGELOLA=" + hPengelola);
    }
}
