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
import java.util.Arrays;
import java.util.List;

// l'endpoint sarà del tipo: POST /api/monitoring/distributors/activate/D001?status=SUSPENDED
// in status ci andrà uno stato presente nella enum degli stati possibili
@WebServlet("/api/monitoring/distributors/activate/*")
public class ActivateDistributorServlet extends HttpServlet {
    
    private final DistribotorMonitoringDAO dao = new DistribotorMonitoringDAO();
    private static final List<String> VALID_STATUSES = Arrays.asList("ACTIVE", "INACTIVE", "SUSPENDED", "FAULT");
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        PrintWriter out = resp.getWriter();
        
        try {
            // Estrai distributorId dall'URL (es: /api/monitoring/distributors/activate/DIST001)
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
            
            // Leggi il nuovo stato dal parametro (default: ACTIVE)
            String newStatus = req.getParameter("status");
            
            if (newStatus == null || newStatus.trim().isEmpty()) {
                newStatus = "ACTIVE";
            } else {
                newStatus = newStatus.trim().toUpperCase();
            }
            
            // Valida lo stato
            if (!VALID_STATUSES.contains(newStatus)) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\": false, \"message\": \"Stato non valido. Stati consentiti: ACTIVE, INACTIVE, SUSPENDED, FAULT\"}");
                return;
            }
            
            // Verifica se il distributore esiste
            DistributorMonitoring distributor = dao.findById(distributorId);
            
            if (distributor == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"success\": false, \"message\": \"Distributore non trovato\", \"distributorId\": \"" + distributorId + "\"}");
                return;
            }
            
            String oldStatus = distributor.getStatus();
            
            // Aggiorna lo stato
            boolean updated = dao.updateStatus(distributorId, newStatus);
            
            if (updated) {
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print("{\"success\": true, \"message\": \"Stato distributore aggiornato con successo\", " +
                         "\"distributorId\": \"" + distributorId + "\", " +
                         "\"oldStatus\": \"" + oldStatus + "\", " +
                         "\"newStatus\": \"" + newStatus + "\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print("{\"success\": false, \"message\": \"Errore durante l'aggiornamento dello stato\"}");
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
