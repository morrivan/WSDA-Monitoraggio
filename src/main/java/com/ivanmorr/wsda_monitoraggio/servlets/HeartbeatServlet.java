package com.ivanmorr.wsda_monitoraggio.servlets;

import com.ivanmorr.wsda_monitoraggio.dao.DistribotorMonitoringDAO;
import com.ivanmorr.wsda_monitoraggio.models.DistributorMonitoring;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

// il * serve per avere un url che risponde a: /api/monitoring/heartbeat/D001
// piuttosto che passarlo come parametro: /api/monitoring/heartbeat?id=D001
@WebServlet("/api/monitoring/heartbeat/*")
public class HeartbeatServlet extends HttpServlet {
    
    private final DistribotorMonitoringDAO dao = new DistribotorMonitoringDAO();
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        PrintWriter out = resp.getWriter();
        
        try {
            // Estrai distributorId dall'URL (es: /api/monitoring/heartbeat/DIST001)
            String pathInfo = req.getPathInfo();
            
            if (pathInfo == null || pathInfo.length() <= 1) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\": false, \"message\": \"ID distributore mancante nell'URL\"}");
                return;
            }
            
            // Rimuovi lo slash iniziale
            String distributorId = pathInfo.substring(1);
            
            if (distributorId.trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\": false, \"message\": \"ID distributore non valido\"}");
                return;
            }
            
            // Verifica se il distributore esiste
            DistributorMonitoring distributor = dao.findById(distributorId);
            
            if (distributor == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"success\": false, \"message\": \"Distributore non trovato\", \"distributorId\": \"" + distributorId + "\"}");
                return;
            }
            
            // Aggiorna il timestamp dell'heartbeat
            boolean heartbeatUpdated = dao.updateHeartbeat(distributorId);
            
            if (!heartbeatUpdated) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print("{\"success\": false, \"message\": \"Errore durante l'aggiornamento dell'heartbeat\"}");
                return;
            }
            
            // Se il distributore era in stato FAULT, riportalo ad ACTIVE
            if ("FAULT".equals(distributor.getStatus())) {
                dao.updateStatus(distributorId, "ACTIVE");
            }
            
            // Risposta di successo
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print("{\"success\": true, \"message\": \"Heartbeat ricevuto\", \"distributorId\": \"" + 
                     distributorId + "\", \"timestamp\": \"" + LocalDateTime.now() + "\"}");
            
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"success\": false, \"message\": \"Errore interno del server\", \"error\": \"" + 
                     e.getMessage().replace("\"", "\\\"") + "\"}");
            e.printStackTrace();
        }
        
        out.flush();
    }
}
