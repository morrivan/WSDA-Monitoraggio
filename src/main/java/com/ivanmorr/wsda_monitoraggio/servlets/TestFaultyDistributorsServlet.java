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
import java.time.temporal.ChronoUnit;
import java.util.List;

@WebServlet("/api/test/faulty-distributors")
public class TestFaultyDistributorsServlet extends HttpServlet {
    
    private final DistribotorMonitoringDAO dao = new DistribotorMonitoringDAO();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        PrintWriter out = resp.getWriter();
        
        try {
            // Parametro opzionale per specificare i minuti (default 3)
            String minutesParam = req.getParameter("minutes");
            int minutes = 3;
            
            if (minutesParam != null && !minutesParam.isEmpty()) {
                try {
                    minutes = Integer.parseInt(minutesParam);
                } catch (NumberFormatException e) {
                    minutes = 3;
                }
            }
            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime thresholdTime = now.minusMinutes(minutes);
            
            // Trova tutti i distributori
            List<DistributorMonitoring> allDistributors = dao.findAll();
            
            // Trova distributori senza heartbeat
            List<DistributorMonitoring> faultyDistributors = dao.findDistributorsWithoutHeartbeat(minutes);
            
            // Costruisci risposta JSON dettagliata
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"currentTime\": \"").append(now).append("\",\n");
            json.append("  \"thresholdMinutes\": ").append(minutes).append(",\n");
            json.append("  \"thresholdTime\": \"").append(thresholdTime).append("\",\n");
            json.append("  \"totalDistributors\": ").append(allDistributors.size()).append(",\n");
            json.append("  \"faultyCount\": ").append(faultyDistributors.size()).append(",\n");
            json.append("  \"allDistributors\": [\n");
            
            // Mostra TUTTI i distributori con dettagli
            for (int i = 0; i < allDistributors.size(); i++) {
                DistributorMonitoring d = allDistributors.get(i);
                json.append("    {\n");
                json.append("      \"id\": \"").append(d.getId()).append("\",\n");
                json.append("      \"location\": \"").append(d.getLocation()).append("\",\n");
                json.append("      \"status\": \"").append(d.getStatus()).append("\",\n");
                json.append("      \"lastHeartbeat\": ");
                
                if (d.getLastHeartbeat() != null) {
                    json.append("\"").append(d.getLastHeartbeat()).append("\",\n");
                    
                    long minutesSinceHeartbeat = ChronoUnit.MINUTES.between(d.getLastHeartbeat(), now);
                    json.append("      \"minutesSinceHeartbeat\": ").append(minutesSinceHeartbeat).append(",\n");
                    json.append("      \"shouldBeFaulty\": ").append(minutesSinceHeartbeat >= minutes && !"SUSPENDED".equals(d.getStatus())).append("\n");
                } else {
                    json.append("null,\n");
                    json.append("      \"minutesSinceHeartbeat\": null,\n");
                    json.append("      \"shouldBeFaulty\": ").append(!"SUSPENDED".equals(d.getStatus())).append("\n");
                }
                
                json.append("    }");
                if (i < allDistributors.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }
            
            json.append("  ],\n");
            json.append("  \"faultyDistributors\": [\n");
            
            // Mostra solo quelli considerati guasti dalla query
            for (int i = 0; i < faultyDistributors.size(); i++) {
                DistributorMonitoring d = faultyDistributors.get(i);
                json.append("    {\n");
                json.append("      \"id\": \"").append(d.getId()).append("\",\n");
                json.append("      \"location\": \"").append(d.getLocation()).append("\",\n");
                json.append("      \"status\": \"").append(d.getStatus()).append("\",\n");
                json.append("      \"lastHeartbeat\": ");
                
                if (d.getLastHeartbeat() != null) {
                    json.append("\"").append(d.getLastHeartbeat()).append("\"");
                } else {
                    json.append("null");
                }
                
                json.append("\n");
                json.append("    }");
                if (i < faultyDistributors.size() - 1) {
                    json.append(",");
                }
                json.append("\n");
            }
            
            json.append("  ]\n");
            json.append("}");
            
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(json.toString());
            
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"success\": false, \"message\": \"Errore interno del server\", \"error\": \"" + 
                     e.getMessage().replace("\"", "\\\"") + "\"}");
            e.printStackTrace();
        }
        
        out.flush();
    }
}
