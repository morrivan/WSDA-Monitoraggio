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
import java.time.temporal.ChronoUnit; // serve per calcolare la differenza tra due LocalDateTime
import java.util.List;

// Controller che non ha utilizzo reale. Serve per eventuali altri servizi di monitoraggio
@WebServlet("/api/monitoring/distributors")
public class DistributorListServlet extends HttpServlet {

    private final DistribotorMonitoringDAO dao = new DistribotorMonitoringDAO();

    // Timestamp dell'ultimo controllo dei guasti (per evitare di sovraccaricare il
    // sistema). Controlla che l'ultimo controllo sia avvenuto più di
    // FAULT_CHECK_INTERVAL_SECONDS fa
    private static LocalDateTime lastFaultCheckTime = null;
    private static final int FAULT_CHECK_INTERVAL_SECONDS = 30; // Ricontrolla ogni 30 secondi
    private static final int HEARTBEAT_TIMEOUT_MINUTES = 3; // considera guasto dopo 3 minuti senza heartbeat

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        try {
            // verifica se è necessario controllare i distributori guasti
            LocalDateTime now = LocalDateTime.now();
            boolean shouldCheckFaults = false;

            if (lastFaultCheckTime == null) {
                shouldCheckFaults = true;
            } else {
                long secondsSinceLastCheck = ChronoUnit.SECONDS.between(lastFaultCheckTime, now);
                if (secondsSinceLastCheck >= FAULT_CHECK_INTERVAL_SECONDS) {
                    shouldCheckFaults = true;
                }
            }

            // Se necessario, controlla e aggiorna i distributori guasti
            if (shouldCheckFaults) {
                List<DistributorMonitoring> distributorsWithoutHeartbeat = dao
                        .findDistributorsWithoutHeartbeat(HEARTBEAT_TIMEOUT_MINUTES);

                for (DistributorMonitoring distributor : distributorsWithoutHeartbeat) {
                    // Marca come FAULT solo se non è già in stato FAULT
                    if (!"FAULT".equals(distributor.getStatus())) {
                        dao.updateStatus(distributor.getId(), "FAULT");
                    }
                }

                lastFaultCheckTime = now;
            }

            // Recupera tutti i distributori
            List<DistributorMonitoring> distributors = dao.findAll();

            // Costruisci la risposta JSON
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"success\": true,\n");
            json.append("  \"timestamp\": \"").append(now).append("\",\n");
            json.append("  \"lastFaultCheck\": \"").append(lastFaultCheckTime).append("\",\n");
            json.append("  \"count\": ").append(distributors.size()).append(",\n");
            json.append("  \"distributors\": [\n");

            for (int i = 0; i < distributors.size(); i++) {
                DistributorMonitoring d = distributors.get(i);
                json.append("    {\n");
                json.append("      \"id\": \"").append(d.getId()).append("\",\n");
                json.append("      \"location\": \"").append(d.getLocation()).append("\",\n");
                json.append("      \"latitude\": ").append(d.getLatitude() != null ? d.getLatitude() : "null")
                        .append(",\n");
                json.append("      \"longitude\": ").append(d.getLongitude() != null ? d.getLongitude() : "null")
                        .append(",\n");
                json.append("      \"status\": \"").append(d.getStatus()).append("\",\n");
                json.append("      \"lastHeartbeat\": ")
                        .append(d.getLastHeartbeat() != null ? "\"" + d.getLastHeartbeat() + "\"" : "null")
                        .append("\n");
                json.append("    }");

                if (i < distributors.size() - 1) {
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
