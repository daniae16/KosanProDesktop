package com.kosanpro.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pengelola koneksi JDBC MySQL yang membaca konfigurasi dari berkas db.properties.
 */
public final class KoneksiDB {
    private static final String CONFIG_FILE = "db.properties";
    private static Properties cachedProps;

    private KoneksiDB() {
    }

    public static synchronized Properties loadProperties() throws SQLException {
        if (cachedProps != null) {
            return cachedProps;
        }
        Properties props = new Properties();
        File localFile = new File(CONFIG_FILE);
        if (!localFile.exists()) {
            localFile = new File("dist", CONFIG_FILE);
        }
        try {
            if (localFile.exists() && localFile.isFile()) {
                try (FileInputStream fis = new FileInputStream(localFile)) {
                    props.load(fis);
                }
            } else {
                try (InputStream is = KoneksiDB.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                    if (is == null) {
                        throw new SQLException("Berkas konfigurasi db.properties tidak ditemukan di direktori aplikasi.");
                    }
                    props.load(is);
                }
            }
        } catch (IOException ex) {
            throw new SQLException("Gagal membaca berkas konfigurasi db.properties: " + ex.getMessage(), ex);
        }

        String host = props.getProperty("db.host", "").trim();
        String port = props.getProperty("db.port", "").trim();
        String dbName = props.getProperty("db.name", "").trim();
        if (host.isEmpty() || port.isEmpty() || dbName.isEmpty()) {
            throw new SQLException("Konfigurasi db.host, db.port, atau db.name pada db.properties belum lengkap.");
        }
        cachedProps = props;
        return cachedProps;
    }

    public static synchronized void reloadProperties() {
        cachedProps = null;
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadProperties();
        String host = props.getProperty("db.host").trim();
        String port = props.getProperty("db.port").trim();
        String dbName = props.getProperty("db.name").trim();
        String user = props.getProperty("db.user", "").trim();
        String password = props.getProperty("db.password", "");
        String params = props.getProperty("db.params", "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta").trim();

        String url = String.format("jdbc:mysql://%s:%s/%s?%s", host, port, dbName, params);
        return DriverManager.getConnection(url, user, password);
    }
}
