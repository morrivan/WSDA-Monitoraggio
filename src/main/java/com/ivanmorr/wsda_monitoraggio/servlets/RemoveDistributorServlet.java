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

@WebServlet("/api/monitoring/distributors/remove/*")
public class RemoveDistributorServlet extends HttpServlet {

    private final DistribotorMonitoringDAO dao = new DistribotorMonitoringDAO();

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter out = resp.getWriter();

        try {
            // id del distributore nel url (/api/monitoring/distributors/remove/D001)
            String pathInfo = req.getPathInfo();

            if (pathInfo == null || pathInfo.length() <= 1) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\": false, \"message\": \"ID distributore mancante nell'URL\"}");
                return;
            }

            // rimuovi lo slash iniziale
            String distributorId = pathInfo.substring(1);

            if (distributorId.trim().isEmpty()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\": false, \"message\": \"ID distributore non valido\"}");
                return;
            }

            // verifica che il distributore è presente nel database
            DistributorMonitoring distributor = dao.findById(distributorId);

            if (distributor == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"success\": false, \"message\": \"Distributore non trovato\", \"distributorId\": \""
                        + distributorId + "\"}");
                return;
            }

            // elimina il distributore
            boolean deleted = dao.delete(distributorId);

            if (deleted) {
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(
                        "{\"success\": true, \"message\": \"Distributore rimosso con successo\", \"distributorId\": \""
                                + distributorId + "\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.print("{\"success\": false, \"message\": \"Errore durante la rimozione del distributore\"}");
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
