package com.ivanmorr.wsda_monitoraggio.servlets;

import com.ivanmorr.wsda_monitoraggio.dao.DistribotorMonitoringDAO;
import com.ivanmorr.wsda_monitoraggio.models.DistributorMonitoring;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

@WebServlet("/api/monitoring/distributors/register")
public class RegisterDistributorServlet extends HttpServlet {
    
    private final DistribotorMonitoringDAO dao = new DistribotorMonitoringDAO();
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        PrintWriter out = resp.getWriter();
        
        try {
            // Leggi i parametri dalla richiesta
            String distributorId = req.getParameter("distributorId");
            String location = req.getParameter("location");
            String latitudeStr = req.getParameter("latitude");
            String longitudeStr = req.getParameter("longitude");
            
            // Validazione parametri obbligatori
            if (distributorId == null || distributorId.trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\": false, \"message\": \"Il parametro 'distributorId' è obbligatorio\"}");
                return;
            }
            
            if (location == null || location.trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\": false, \"message\": \"Il parametro 'location' è obbligatorio\"}");
                return;
            }
            
            // Parsing latitude e longitude (opzionali)
            Double latitude = null;
            Double longitude = null;
            
            try {
                if (latitudeStr != null && !latitudeStr.trim().isEmpty()) {
                    latitude = Double.parseDouble(latitudeStr);
                }
                if (longitudeStr != null && !longitudeStr.trim().isEmpty()) {
                    longitude = Double.parseDouble(longitudeStr);
                }
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\": false, \"message\": \"Formato non valido per latitude o longitude\"}");
                return;
            }
            
            // Verifica se il distributore esiste già
            DistributorMonitoring existing = dao.findById(distributorId);
            
            if (existing != null) {
                // Aggiorna i dati esistenti
                existing.setLocation(location);
                existing.setLatitude(latitude);
                existing.setLongitude(longitude);
                existing.setStatus("ACTIVE");
                existing.setLastHeartbeat(LocalDateTime.now());
                
                boolean success = dao.save(existing);
                
                if (success) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    out.print("{\"success\": true, \"message\": \"Distributore aggiornato con successo\", \"distributorId\": \"" + distributorId + "\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    out.print("{\"success\": false, \"message\": \"Errore durante l'aggiornamento del distributore\"}");
                }
            } else {
                // Crea un nuovo distributore
                DistributorMonitoring distributor = new DistributorMonitoring();
                distributor.setId(distributorId);
                distributor.setLocation(location);
                distributor.setLatitude(latitude);
                distributor.setLongitude(longitude);
                distributor.setStatus("ACTIVE");
                distributor.setLastHeartbeat(LocalDateTime.now());
                
                boolean success = dao.save(distributor);
                
                if (success) {
                    resp.setStatus(HttpServletResponse.SC_CREATED);
                    out.print("{\"success\": true, \"message\": \"Distributore registrato con successo\", \"distributorId\": \"" + distributorId + "\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    out.print("{\"success\": false, \"message\": \"Errore durante la registrazione del distributore\"}");
                }
            }
            
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"success\": false, \"message\": \"Errore interno del server\", \"error\": \"" + 
                     e.getMessage().replace("\"", "\\\"") + "\"}");
            e.printStackTrace();
        }
        
        out.flush();
    }
}
