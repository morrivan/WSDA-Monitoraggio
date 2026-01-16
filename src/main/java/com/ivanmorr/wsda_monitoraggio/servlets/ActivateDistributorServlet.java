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
import java.util.HashMap;
import java.util.Map;

/**
 * Controller per l'attivazione/cambio stato dei distributori.
 * Endpoint: POST /api/monitoring/distributors/activate/{distributorId}?status=ACTIVE|INACTIVE|SUSPENDED|FAULT
 */
@WebServlet("/api/monitoring/distributors/activate/*")
public class ActivateDistributorServlet extends HttpServlet {

    private final DistributorMonitoringService service = new DistributorMonitoringService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        try {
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

            // Leggi il nuovo stato dal parametro (default: ACTIVE)
            String newStatus = req.getParameter("status");

            if (newStatus == null || newStatus.trim().isEmpty()) {
                newStatus = "ACTIVE";
            } else {
                newStatus = newStatus.trim().toUpperCase();
            }

            // Valida lo stato tramite il service
            if (!service.isValidStatus(newStatus)) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(ApiResponse.error("Stato non valido. Stati consentiti: ACTIVE, INACTIVE, SUSPENDED, FAULT"));
                return;
            }

            // Verifica che il distributore esista
            if (!service.distributorExists(distributorId)) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(ApiResponse.success("Distributore non trovato", "distributorId", distributorId));
                return;
            }

            // Delega al service l'aggiornamento dello stato
            String[] result = service.updateDistributorStatus(distributorId, newStatus);

            if (result != null) {
                Map<String, String> fields = new HashMap<>();
                fields.put("distributorId", distributorId);
                fields.put("oldStatus", result[0]);
                fields.put("newStatus", result[1]);

                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(ApiResponse.success("Stato distributore aggiornato con successo", fields));
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(ApiResponse.error("Errore durante l'aggiornamento dello stato"));
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(ApiResponse.error("Errore interno del server", e));
            e.printStackTrace();
        }

        out.flush();
    }
}
