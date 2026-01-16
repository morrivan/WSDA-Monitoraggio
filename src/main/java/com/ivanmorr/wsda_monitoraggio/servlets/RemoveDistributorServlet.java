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
 * Controller per la rimozione dei distributori.
 * Endpoint: DELETE /api/monitoring/distributors/remove/{distributorId}
 */
@WebServlet("/api/monitoring/distributors/remove/*")
public class RemoveDistributorServlet extends HttpServlet {

    private final DistributorMonitoringService service = new DistributorMonitoringService();

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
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

            // Verifica che il distributore esista
            if (!service.distributorExists(distributorId)) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print(ApiResponse.success("Distributore non trovato", "distributorId", distributorId));
                return;
            }

            // Delega al service la rimozione
            boolean deleted = service.removeDistributor(distributorId);

            if (deleted) {
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(ApiResponse.success("Distributore rimosso con successo", "distributorId", distributorId));
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(ApiResponse.error("Errore durante la rimozione del distributore"));
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(ApiResponse.error("Errore interno del server", e));
            e.printStackTrace();
        }

        out.flush();
    }
}
