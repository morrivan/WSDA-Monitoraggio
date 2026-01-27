package com.ivanmorr.wsda_monitoraggio.dto;

import com.ivanmorr.wsda_monitoraggio.models.JsonSerializable;
import com.ivanmorr.wsda_monitoraggio.utils.JsonBuilder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO per standardizzare le risposte API JSON.
 * Fornisce metodi statici per generare risposte di successo ed errore.
 */
public class ApiResponse {

    /**
     * Genera una risposta di successo con un messaggio.
     */
    public static String success(String message) {
        return new JsonBuilder()
                .startObject() // apre {}
                .add("success", true)
                .add("message", message)
                .add("timestamp", LocalDateTime.now())
                .endObject() // chiude {}
                .toString();
    }

    /**
     * Genera una risposta di successo con messaggio e un campo aggiuntivo.
     */
    public static String success(String message, String key, String value) {
        return new JsonBuilder()
                .startObject()
                .add("success", true)
                .add("message", message)
                .add(key, value)
                .add("timestamp", LocalDateTime.now())
                .endObject()
                .toString();
    }

    /**
     * Genera una risposta di successo con messaggio e più campi aggiuntivi.
     */
    public static String success(String message, Map<String, String> additionalFields) {
        JsonBuilder builder = new JsonBuilder()
                .startObject()
                .add("success", true)
                .add("message", message);

        for (Map.Entry<String, String> entry : additionalFields.entrySet()) {
            builder.add(entry.getKey(), entry.getValue());
        }

        return builder
                .add("timestamp", LocalDateTime.now())
                .endObject()
                .toString();
    }

    /**
     * Genera una risposta di errore con un messaggio.
     */
    public static String error(String message) {
        return new JsonBuilder()
                .startObject()
                .add("success", false)
                .add("message", message)
                .add("timestamp", LocalDateTime.now())
                .endObject()
                .toString();
    }

    /**
     * Genera una risposta di errore con messaggio e dettagli dell'eccezione.
     */
    public static String error(String message, Exception e) {
        String errorMessage = e.getMessage() != null ? e.getMessage() : "Errore sconosciuto";
        return new JsonBuilder()
                .startObject()
                .add("success", false)
                .add("message", message)
                .add("error", errorMessage)
                .add("errorType", e.getClass().getSimpleName())
                .add("timestamp", LocalDateTime.now())
                .endObject()
                .toString();
    }

    /**
     * Genera una risposta di successo con una lista di oggetti serializzabili (array).
     */
    // stiamo dicendo che il generic T, deve essere un qualunque tipo che estende JsonSerializable
    public static <T extends JsonSerializable> String successWithList(List<T> items, String listName) {
        JsonBuilder builder = new JsonBuilder()
                .startObject()
                .add("success", true)
                .add("timestamp", LocalDateTime.now())
                .add("count", items.size())
                .key(listName).startArray();

        for (T item : items) {
            builder.rawValue(item.toJson());
        }

        return builder
                .endArray()
                .endObject()
                .toString();
    }

    /**
     * Genera una risposta di successo con una lista di oggetti e campi aggiuntivi.
     */
    public static <T extends JsonSerializable> String successWithList(
            List<T> items, 
            String listName,
            Map<String, Object> additionalFields) {
        
        JsonBuilder builder = new JsonBuilder()
                .startObject()
                .add("success", true)
                .add("timestamp", LocalDateTime.now());

        // Aggiungi campi aggiuntivi
        for (Map.Entry<String, Object> entry : additionalFields.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof String) {
                builder.add(entry.getKey(), (String) value);
            } else if (value instanceof Number) {
                builder.add(entry.getKey(), (Number) value);
            } else if (value instanceof Boolean) {
                builder.add(entry.getKey(), (Boolean) value);
            } else if (value instanceof LocalDateTime) {
                builder.add(entry.getKey(), (LocalDateTime) value);
            }
        }

        builder.add("count", items.size())
               .key(listName).startArray();

        for (T item : items) {
            builder.rawValue(item.toJson());
        }

        return builder
                .endArray()
                .endObject()
                .toString();
    }

    /**
     * Genera una risposta di successo con un singolo oggetto serializzabile.
     */
    public static <T extends JsonSerializable> String successWithData(T data, String dataName) {
        return new JsonBuilder()
                .startObject()
                .add("success", true)
                .add("timestamp", LocalDateTime.now())
                .key(dataName).rawValue(data.toJson())
                .endObject()
                .toString();
    }
}
