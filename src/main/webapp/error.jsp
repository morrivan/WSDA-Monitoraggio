<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Errore - WSDA Monitoring</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }

        .error-container {
            background: white;
            border-radius: 20px;
            padding: 40px;
            max-width: 600px;
            width: 100%;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            text-align: center;
        }

        .error-icon {
            font-size: 80px;
            margin-bottom: 20px;
        }

        .error-code {
            font-size: 72px;
            font-weight: bold;
            color: #667eea;
            margin-bottom: 10px;
        }

        .error-title {
            font-size: 28px;
            color: #333;
            margin-bottom: 15px;
        }

        .error-message {
            font-size: 16px;
            color: #666;
            line-height: 1.6;
            margin-bottom: 30px;
        }

        .error-details {
            background: #f5f5f5;
            border-radius: 10px;
            padding: 20px;
            margin-bottom: 30px;
            text-align: left;
        }

        .error-details h3 {
            color: #333;
            margin-bottom: 10px;
            font-size: 18px;
        }

        .error-details p {
            color: #666;
            font-size: 14px;
            margin: 5px 0;
            word-break: break-all;
        }

        .error-details code {
            background: #e0e0e0;
            padding: 2px 6px;
            border-radius: 4px;
            font-family: 'Courier New', monospace;
            font-size: 13px;
        }

        .back-button {
            display: inline-block;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 15px 40px;
            border-radius: 25px;
            text-decoration: none;
            font-size: 16px;
            font-weight: bold;
            transition: transform 0.2s, box-shadow 0.2s;
            cursor: pointer;
        }

        .back-button:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 20px rgba(0, 0, 0, 0.2);
        }

        .timestamp {
            margin-top: 20px;
            color: #999;
            font-size: 12px;
        }

        @media (max-width: 600px) {
            .error-container {
                padding: 30px 20px;
            }

            .error-code {
                font-size: 56px;
            }

            .error-title {
                font-size: 24px;
            }
        }
    </style>
</head>
<body>
    <div class="error-container">
        <%
            // Determina il tipo di errore
            Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
            String errorMessage = (String) request.getAttribute("jakarta.servlet.error.message");
            String requestUri = (String) request.getAttribute("jakarta.servlet.error.request_uri");
            Throwable throwable = (Throwable) request.getAttribute("jakarta.servlet.error.exception");
            
            if (statusCode == null) {
                statusCode = response.getStatus();
            }
            
            String icon = "⚠️";
            String title = "Si è verificato un errore";
            String description = "Ops! Qualcosa è andato storto.";
            
            if (statusCode == 404) {
                icon = "🔍";
                title = "Risorsa non trovata";
                description = "L'endpoint richiesto non esiste o non è disponibile.";
            } else if (statusCode == 500) {
                icon = "💥";
                title = "Errore del server";
                description = "Si è verificato un errore interno del server.";
            } else if (statusCode == 403) {
                icon = "🚫";
                title = "Accesso negato";
                description = "Non hai i permessi per accedere a questa risorsa.";
            } else if (statusCode == 400) {
                icon = "❌";
                title = "Richiesta non valida";
                description = "La richiesta inviata non è corretta o mancano dei parametri.";
            }
        %>
        
        <div class="error-icon"><%= icon %></div>
        <div class="error-code"><%= statusCode %></div>
        <h1 class="error-title"><%= title %></h1>
        <p class="error-message"><%= description %></p>
        
        <div class="error-details">
            <h3>Dettagli dell'errore:</h3>
            <p><strong>Codice:</strong> <code><%= statusCode %></code></p>
            <% if (requestUri != null) { %>
                <p><strong>URL richiesto:</strong> <code><%= requestUri %></code></p>
            <% } %>
            <% if (errorMessage != null && !errorMessage.isEmpty()) { %>
                <p><strong>Messaggio:</strong> <%= errorMessage %></p>
            <% } %>
            <% if (throwable != null) { %>
                <p><strong>Eccezione:</strong> <code><%= throwable.getClass().getSimpleName() %></code></p>
            <% } %>
        </div>
        
        <a href="javascript:history.back()" class="back-button">← Torna Indietro</a>
        
        <div class="timestamp">
            <%= new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date()) %>
        </div>
    </div>
</body>
</html>
