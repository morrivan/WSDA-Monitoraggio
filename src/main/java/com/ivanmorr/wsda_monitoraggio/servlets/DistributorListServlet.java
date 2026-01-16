package com.ivanmorr.wsda_monitoraggio.servlets;

import com.ivanmorr.wsda_monitoraggio.dto.ApiResponse;
import com.ivanmorr.wsda_monitoraggio.models.DistributorMonitoring;
import com.ivanmorr.wsda_monitoraggio.services.DistributorMonitoringService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller per ottenere la lista dei distributori.
 * Serve per eventuali altri servizi di monitoraggio.
 */
@WebServlet("/api/monitoring/distributors")
public class DistributorListServlet extends HttpServlet {

    private final DistributorMonitoringService service = new DistributorMonitoringService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        try {
            // Delega al service il controllo dei distributori guasti
            service.checkAndMarkFaultyDistributors();

            // Recupera tutti i distributori
            List<DistributorMonitoring> distributors = service.findAll();

            // Campi aggiuntivi per la risposta
            Map<String, Object> additionalFields = new HashMap<>();
            additionalFields.put("lastFaultCheck", service.getLastFaultCheckTime() != null 
                    ? service.getLastFaultCheckTime().toString() : null);

            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(ApiResponse.successWithList(distributors, "distributors", additionalFields));

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(ApiResponse.error("Errore interno del server", e));
            e.printStackTrace();
        }

        out.flush();
    }
}
