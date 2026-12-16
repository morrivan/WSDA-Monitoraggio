package com.ivanmorr.wsda_monitoraggio.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    // Configurazione: le variabili d'ambiente DB_URL, DB_USER e DB_PASSWORD hanno la precedenza
    // sul file db.properties (non tracciato da git, vedi db.properties.example).
    static {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            throw new RuntimeException("Errore durante il caricamento di db.properties", e);
        }

        URL = resolve("DB_URL", properties.getProperty("db.url"));
        USER = resolve("DB_USER", properties.getProperty("db.user"));
        PASSWORD = resolve("DB_PASSWORD", properties.getProperty("db.password"));

        if (URL == null || USER == null || PASSWORD == null) {
            throw new RuntimeException(
                    "Configurazione database mancante: imposta DB_URL, DB_USER e DB_PASSWORD "
                            + "oppure crea src/main/resources/db.properties (vedi db.properties.example)");
        }

        try {
            // Carica il driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver non trovato", e);
        }
    }

    private static String resolve(String envName, String fallback) {
        String value = System.getenv(envName);
        return (value != null && !value.isEmpty()) ? value : fallback;
    }

    /**
     * Ottiene una connessione al database di monitoraggio
     * 
     * @return Connection al database wsda_monitoring
     * @throws SQLException se la connessione fallisce
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Chiude una connessione in modo sicuro
     * 
     * @param connection la connessione da chiudere
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
