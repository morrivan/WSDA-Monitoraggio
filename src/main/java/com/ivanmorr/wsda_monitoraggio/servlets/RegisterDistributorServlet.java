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

/**
 * Controller per la registrazione di nuovi distributori.
 */
@WebServlet("/api/monitoring/distributors/register")
public class RegisterDistributorServlet extends HttpServlet {

    private final DistributorMonitoringService service = new DistributorMonitoringService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        try {
            // Parametri dalla richiesta
            String distributorId = req.getParameter("distributorId");
            String location = req.getParameter("location");
            String latitudeStr = req.getParameter("latitude");
            String longitudeStr = req.getParameter("longitude");

            // Validazione parametri obbligatori
            if (distributorId == null || distributorId.trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(ApiResponse.error("Il parametro 'distributorId' è obbligatorio"));
                return;
            }

            if (location == null || location.trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(ApiResponse.error("Il parametro 'location' è obbligatorio"));
                return;
            }

            // Parsing parametri opzionali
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
                out.print(ApiResponse.error("Formato non valido per latitude o longitude"));
                return;
            }

            // Verifica se il distributore esiste già (per determinare se è update o create)
            boolean isUpdate = service.distributorExists(distributorId);

            // Delega al service la registrazione
            DistributorMonitoring result = service.registerDistributor(distributorId, location, latitude, longitude);

            if (result != null) {
                if (isUpdate) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    out.print(ApiResponse.success("Distributore aggiornato con successo", "distributorId", distributorId));
                } else {
                    resp.setStatus(HttpServletResponse.SC_CREATED);
                    out.print(ApiResponse.success("Distributore registrato con successo", "distributorId", distributorId));
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print(ApiResponse.error("Errore durante la registrazione del distributore"));
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(ApiResponse.error("Errore interno del server", e));
            e.printStackTrace();
        }

        out.flush();
    }
}
