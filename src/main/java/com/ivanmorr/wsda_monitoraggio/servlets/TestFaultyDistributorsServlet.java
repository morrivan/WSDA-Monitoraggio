package com.ivanmorr.wsda_monitoraggio.servlets;

import com.ivanmorr.wsda_monitoraggio.dto.ApiResponse;
import com.ivanmorr.wsda_monitoraggio.models.DistributorMonitoring;
import com.ivanmorr.wsda_monitoraggio.services.DistributorMonitoringService;
import com.ivanmorr.wsda_monitoraggio.utils.JsonBuilder;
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

/**
 * Controller di test per verificare i distributori guasti.
 */
@WebServlet("/api/test/faulty-distributors")
public class TestFaultyDistributorsServlet extends HttpServlet {
    
    private final DistributorMonitoringService service = new DistributorMonitoringService();
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        PrintWriter out = resp.getWriter();
        
        try {
            // Parametro opzionale per specificare i minuti (default dal service)
            String minutesParam = req.getParameter("minutes");
            int minutes = service.getHeartbeatTimeoutMinutes();
            
            if (minutesParam != null && !minutesParam.isEmpty()) {
                try {
                    minutes = Integer.parseInt(minutesParam);
                } catch (NumberFormatException e) {
                    // Usa il default
                }
            }
            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime thresholdTime = now.minusMinutes(minutes);
            
            // Usa il service per ottenere i dati
            List<DistributorMonitoring> allDistributors = service.findAll();
            List<DistributorMonitoring> faultyDistributors = service.findDistributorsWithoutHeartbeat(minutes);
            
            // Costruisci JSON per tutti i distributori con dettagli diagnostici
            StringBuilder allDistributorsJson = new StringBuilder();
            allDistributorsJson.append("[");
            for (int i = 0; i < allDistributors.size(); i++) {
                DistributorMonitoring d = allDistributors.get(i);
                Long minutesSinceHeartbeat = null;
                boolean shouldBeFaulty = false;
                
                if (d.getLastHeartbeat() != null) {
                    minutesSinceHeartbeat = ChronoUnit.MINUTES.between(d.getLastHeartbeat(), now);
                    shouldBeFaulty = minutesSinceHeartbeat >= minutes && !"SUSPENDED".equals(d.getStatus());
                } else {
                    shouldBeFaulty = !"SUSPENDED".equals(d.getStatus());
                }
                
                JsonBuilder distributorJson = new JsonBuilder()
                        .startObject()
                        .add("id", d.getId())
                        .add("location", d.getLocation())
                        .add("status", d.getStatus())
                        .add("lastHeartbeat", d.getLastHeartbeat())
                        .add("minutesSinceHeartbeat", minutesSinceHeartbeat)
                        .add("shouldBeFaulty", shouldBeFaulty)
                        .endObject();
                
                allDistributorsJson.append(distributorJson.toString());
                if (i < allDistributors.size() - 1) {
                    allDistributorsJson.append(",");
                }
            }
            allDistributorsJson.append("]");
            
            // Costruisci JSON per distributori guasti
            StringBuilder faultyJson = new StringBuilder();
            faultyJson.append("[");
            for (int i = 0; i < faultyDistributors.size(); i++) {
                faultyJson.append(faultyDistributors.get(i).toJson());
                if (i < faultyDistributors.size() - 1) {
                    faultyJson.append(",");
                }
            }
            faultyJson.append("]");
            
            // Risposta completa
            String response = new JsonBuilder()
                    .startObject()
                    .add("success", true)
                    .add("currentTime", now)
                    .add("thresholdMinutes", minutes)
                    .add("thresholdTime", thresholdTime)
                    .add("totalDistributors", allDistributors.size())
                    .add("faultyCount", faultyDistributors.size())
                    .key("allDistributors").rawValue(allDistributorsJson.toString())
                    .key("faultyDistributors").rawValue(faultyJson.toString())
                    .endObject()
                    .toString();
            
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(response);
            
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(ApiResponse.error("Errore interno del server", e));
            e.printStackTrace();
        }
        
        out.flush();
    }
}
