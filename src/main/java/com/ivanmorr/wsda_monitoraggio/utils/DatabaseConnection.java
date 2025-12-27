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
    
    static {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("File db.properties non trovato nel classpath");
            }
            
            properties.load(input);
            
            URL = properties.getProperty("db.url");
            USER = properties.getProperty("db.user");
            PASSWORD = properties.getProperty("db.password");
            
            if (URL == null || USER == null || PASSWORD == null) {
                throw new RuntimeException("Configurazione database incompleta in db.properties");
            }
            
            // Carica il driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            
        } catch (IOException e) {
            throw new RuntimeException("Errore durante il caricamento di db.properties", e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC Driver non trovato", e);
        }
    }
    
    /**
     * Ottiene una connessione al database di monitoraggio
     * @return Connection al database wsda_monitoring
     * @throws SQLException se la connessione fallisce
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    /**
     * Chiude una connessione in modo sicuro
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
