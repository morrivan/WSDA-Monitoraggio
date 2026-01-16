package com.ivanmorr.wsda_monitoraggio.servlets;

import com.ivanmorr.wsda_monitoraggio.dto.ApiResponse;
import com.ivanmorr.wsda_monitoraggio.utils.DatabaseConnection;
import com.ivanmorr.wsda_monitoraggio.utils.JsonBuilder;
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
import java.time.LocalDateTime;

/**
 * Controller per testare la connessione al database.
 */
@WebServlet("/api/test-connection")
public class TestConnectionServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        PrintWriter out = resp.getWriter();
        Connection connection = null;
        
        try {
            connection = DatabaseConnection.getConnection();
            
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
            
            // Costruisci risposta JSON con JsonBuilder
            String databaseInfo = new JsonBuilder()
                    .startObject()
                    .add("product", dbName)
                    .add("version", dbVersion)
                    .add("url", url)
                    .add("currentDatabase", "wsda_monitoring")
                    .add("exists", databaseExists)
                    .endObject()
                    .toString();
            
            String response = new JsonBuilder()
                    .startObject()
                    .add("success", true)
                    .add("message", "Connessione al database riuscita!")
                    .add("timestamp", LocalDateTime.now())
                    .key("database").rawValue(databaseInfo)
                    .endObject()
                    .toString();
            
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(response);
            
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(ApiResponse.error("Errore durante la connessione al database", e));
            e.printStackTrace();
            
        } finally {
            DatabaseConnection.closeConnection(connection);
        }
        
        out.flush();
    }
}
