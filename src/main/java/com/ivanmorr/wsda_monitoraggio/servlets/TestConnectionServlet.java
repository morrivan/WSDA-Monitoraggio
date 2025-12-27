package com.ivanmorr.wsda_monitoraggio.servlets;

import com.ivanmorr.wsda_monitoraggio.utils.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;

@WebServlet("/api/test-connection")
public class TestConnectionServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        PrintWriter out = resp.getWriter();
        Connection connection = null;
        
        try {
            // Tenta di ottenere la connessione
            connection = DatabaseConnection.getConnection();
            
            // Ottieni metadata del database
            DatabaseMetaData metaData = connection.getMetaData();
            String dbName = metaData.getDatabaseProductName();
            String dbVersion = metaData.getDatabaseProductVersion();
            String url = metaData.getURL();
            
            // Verifica che il database wsda_monitoring esista
            boolean databaseExists = false;
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT DATABASE() as db_name");
            if (rs.next()) {
                String currentDb = rs.getString("db_name");
                databaseExists = "wsda_monitoring".equals(currentDb);
            }
            rs.close();
            stmt.close();
            
            // Costruisci risposta JSON
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"success\": true,\n");
            json.append("  \"message\": \"Connessione al database riuscita!\",\n");
            json.append("  \"database\": {\n");
            json.append("    \"product\": \"").append(dbName).append("\",\n");
            json.append("    \"version\": \"").append(dbVersion).append("\",\n");
            json.append("    \"url\": \"").append(url).append("\",\n");
            json.append("    \"currentDatabase\": \"wsda_monitoring\",\n");
            json.append("    \"exists\": ").append(databaseExists).append("\n");
            json.append("  }\n");
            json.append("}");
            
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(json.toString());
            
        } catch (Exception e) {
            // Errore nella connessione
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"success\": false,\n");
            json.append("  \"message\": \"Errore durante la connessione al database\",\n");
            json.append("  \"error\": \"").append(e.getMessage().replace("\"", "\\\"")).append("\",\n");
            json.append("  \"errorType\": \"").append(e.getClass().getSimpleName()).append("\"\n");
            json.append("}");
            
            out.print(json.toString());
            e.printStackTrace();
            
        } finally {
            // Chiudi la connessione
            DatabaseConnection.closeConnection(connection);
        }
        
        out.flush();
    }
}
