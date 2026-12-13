package com.kosanpro.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utilitas validasi masukan pengguna untuk seluruh form aplikasi.
 */
public final class ValidationUtil {
    private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private ValidationUtil() {
    }

    public static void requireNotBlank(String value, String fieldLabel) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " wajib diisi dan tidak boleh kosong.");
        }
    }

    public static BigDecimal parsePositiveDecimal(String text, String fieldLabel) {
        requireNotBlank(text, fieldLabel);
        String normalized = text.trim().replace(".", "").replace(",", ".");
        try {
            BigDecimal val = new BigDecimal(normalized);
            if (val.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(fieldLabel + " harus bernilai lebih dari 0.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldLabel + " harus berupa angka yang valid.");
        }
    }

    public static BigDecimal parseNonNegativeDecimal(String text, String fieldLabel) {
        if (text == null || text.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        String normalized = text.trim().replace(".", "").replace(",", ".");
        try {
            BigDecimal val = new BigDecimal(normalized);
            if (val.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(fieldLabel + " tidak boleh bernilai negatif.");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldLabel + " harus berupa angka yang valid.");
        }
    }

    public static int parseIntInRange(String text, String fieldLabel, int min, int max) {
        requireNotBlank(text, fieldLabel);
        try {
            int val = Integer.parseInt(text.trim());
            if (val < min || val > max) {
                throw new IllegalArgumentException(fieldLabel + " harus berada di antara " + min + " sampai " + max + ".");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldLabel + " harus berupa bilangan bulat.");
        }
    }

    public static LocalDate parseIsoDate(String text, String fieldLabel) {
        requireNotBlank(text, fieldLabel);
        try {
            return LocalDate.parse(text.trim(), ISO_DATE);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(fieldLabel + " harus berformat YYYY-MM-DD (contoh: 2026-11-15).");
        }
    }

    public static void requireDigitsLength(String value, String fieldLabel, int minLen, int maxLen) {
        requireNotBlank(value, fieldLabel);
        String trimmed = value.trim();
        if (!trimmed.matches("\\d{" + minLen + "," + maxLen + "}")) {
            throw new IllegalArgumentException(fieldLabel + " harus berisi " + minLen + "-" + maxLen + " digit angka.");
        }
    }
}
