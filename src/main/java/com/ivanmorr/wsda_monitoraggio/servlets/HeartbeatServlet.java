package com.ivanmorr.wsda_monitoraggio.servlets;

import com.ivanmorr.wsda_monitoraggio.dto.ApiResponse;
import com.ivanmorr.wsda_monitoraggio.services.DistributorMonitoringService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Controller per la gestione degli heartbeat dei distributori.
 * Endpoint: POST /api/monitoring/heartbeat/{distributorId}
 */
@WebServlet("/api/monitoring/heartbeat/*")
public class HeartbeatServlet extends HttpServlet {

    private final DistributorMonitoringService service = new DistributorMonitoringService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        try {
            // Estrae l'ID dall'URL (es: /api/monitoring/heartbeat/DIST001)
            String pathInfo = req.getPathInfo();

            if (pathInfo == null || pathInfo.length() <= 1) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(ApiResponse.error("ID distributore mancante nell'URL"));
                return;
            }

            String distributorId = pathInfo.substring(1);

            if (distributorId.trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(ApiResponse.error("ID distributore non valido"));
                return;
            }

            // Verifica che il distributore esista
            if (!service.distributorExists(distributorId)) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(ApiResponse.success("Distributore non trovato", "distributorId", distributorId));
                return;
            }

            // Delega al service il processing dell'heartbeat
            boolean success = service.processHeartbeat(distributorId);

            if (success) {
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(ApiResponse.success("Heartbeat ricevuto", "distributorId", distributorId));
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(ApiResponse.error("Errore durante l'aggiornamento dell'heartbeat"));
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(ApiResponse.error("Errore interno del server", e));
            e.printStackTrace();
        }

        out.flush();
    }
}
