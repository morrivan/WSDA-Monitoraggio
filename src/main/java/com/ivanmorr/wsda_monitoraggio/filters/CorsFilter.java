package com.ivanmorr.wsda_monitoraggio.filters;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter("/*")
public class CorsFilter implements Filter {
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Inizializzazione del filtro (se necessario)
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Consenti richieste da qualsiasi origine (per sviluppo)
        // In produzione, specifica l'origine esatta: http://localhost:8080
        httpResponse.setHeader("Access-Control-Allow-Origin", "*");
        
        // Metodi HTTP consentiti
        httpResponse.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        
        // Header consentiti
        httpResponse.setHeader("Access-Control-Allow-Headers", 
            "Content-Type, Authorization, X-Requested-With, Accept");
        
        // Credenziali (se necessario)
        httpResponse.setHeader("Access-Control-Allow-Credentials", "true");
        
        // Tempo di cache per la preflight request
        httpResponse.setHeader("Access-Control-Max-Age", "3600");
        
        // Gestione delle richieste OPTIONS (preflight)
        if ("OPTIONS".equalsIgnoreCase(httpRequest.getMethod())) {
            httpResponse.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        
        // Continua con la catena di filtri
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        // Pulizia delle risorse (se necessario)
    }
}
