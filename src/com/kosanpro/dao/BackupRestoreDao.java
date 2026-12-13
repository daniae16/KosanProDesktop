package com.kosanpro.dao;

import com.kosanpro.util.KoneksiDB;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DAO untuk mencadangkan (backup) dan memulihkan (restore) isi tabel basis data
 * ke/dari berkas .sql melalui koneksi JDBC.
 */
public class BackupRestoreDao {

    private static final String[] TABLE_ORDER = {
        "pengguna", "kamar", "penyewa", "sewa", "pembayaran", "fasilitas_kerusakan"
    };

    public Map<String, Integer> getTableRowCounts() throws SQLException {
        Map<String, Integer> counts = new LinkedHashMap<>();
        try (Connection conn = KoneksiDB.getConnection()) {
            for (String table : TABLE_ORDER) {
                String sql = "SELECT COUNT(*) FROM " + table;
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    counts.put(table, rs.next() ? rs.getInt(1) : 0);
                }
            }
        }
        return counts;
    }

    public int exportToSql(File outputFile) throws SQLException, IOException {
        int totalRows = 0;
        try (Connection conn = KoneksiDB.getConnection();
             BufferedWriter bw = new BufferedWriter(
                     new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8))) {
            bw.write("-- KosanPro Desktop Backup SQL\n");
            bw.write("-- Waktu Backup: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n\n");
            bw.write("SET FOREIGN_KEY_CHECKS = 0;\n\n");

            for (int i = TABLE_ORDER.length - 1; i >= 0; i--) {
                bw.write("DELETE FROM `" + TABLE_ORDER[i] + "`;\n");
            }
            bw.write("\n");

            for (String table : TABLE_ORDER) {
                String sql = "SELECT * FROM `" + table + "`";
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int cols = meta.getColumnCount();
                    while (rs.next()) {
                        StringBuilder colList = new StringBuilder();
                        StringBuilder valList = new StringBuilder();
                        for (int c = 1; c <= cols; c++) {
                            if (c > 1) {
                                colList.append(", ");
                                valList.append(", ");
                            }
                            colList.append("`").append(meta.getColumnName(c)).append("`");
                            Object val = rs.getObject(c);
                            valList.append(formatSqlLiteral(val));
                        }
                        bw.write("INSERT INTO `" + table + "` (" + colList + ") VALUES (" + valList + ");\n");
                        totalRows++;
                    }
                    bw.write("\n");
                }
            }
            bw.write("SET FOREIGN_KEY_CHECKS = 1;\n");
        }
        return totalRows;
    }

    public int restoreFromSql(File sqlFile) throws SQLException, IOException {
        int executed = 0;
        try (Connection conn = KoneksiDB.getConnection();
             BufferedReader br = new BufferedReader(
                     new InputStreamReader(new FileInputStream(sqlFile), StandardCharsets.UTF_8))) {
            conn.setAutoCommit(false);
            try {
                StringBuilder stmtBuilder = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                        continue;
                    }
                    stmtBuilder.append(line).append('\n');
                    if (trimmed.endsWith(";")) {
                        String rawSql = stmtBuilder.toString().trim();
                        rawSql = rawSql.substring(0, rawSql.length() - 1);
                        if (!rawSql.isEmpty()) {
                            try (PreparedStatement ps = conn.prepareStatement(rawSql)) {
                                ps.execute();
                            }
                            executed++;
                        }
                        stmtBuilder.setLength(0);
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
        return executed;
    }

    private String formatSqlLiteral(Object val) {
        if (val == null) {
            return "NULL";
        }
        if (val instanceof Number) {
            return val.toString();
        }
        if (val instanceof Boolean) {
            return ((Boolean) val) ? "1" : "0";
        }
        String str = val.toString()
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
        return "'" + str + "'";
    }
}
