package com.ivanmorr.wsda_monitoraggio.utils;

import java.time.LocalDateTime;

/**
 * Utility class per costruire JSON senza dipendenze esterne.
 * Supporta la costruzione fluida di oggetti e array JSON.
 */
public class JsonBuilder {

    private final StringBuilder sb = new StringBuilder();

    public JsonBuilder startObject() {
        sb.append("{");
        return this;
    }

    public JsonBuilder endObject() {
        removeTrailingComma();
        sb.append("}");
        return this;
    }

    public JsonBuilder startArray() {
        sb.append("[");
        return this;
    }

    public JsonBuilder endArray() {
        removeTrailingComma();
        sb.append("]");
        return this;
    }

    public JsonBuilder key(String key) {
        sb.append("\"").append(escape(key)).append("\":");
        return this;
    }

    public JsonBuilder value(String value) {
        if (value == null) {
            sb.append("null,");
        } else {
            sb.append("\"").append(escape(value)).append("\",");
        }
        return this;
    }

    public JsonBuilder value(Number value) {
        sb.append(value != null ? value : "null").append(",");
        return this;
    }

    public JsonBuilder value(Boolean value) {
        sb.append(value != null ? value : "null").append(",");
        return this;
    }

    public JsonBuilder value(LocalDateTime value) {
        if (value == null) {
            sb.append("null,");
        } else {
            sb.append("\"").append(value.toString()).append("\",");
        }
        return this;
    }

    /**
     * Inserisce un valore JSON raw (già formattato) nella struttura.
     * Utile per inserire oggetti JSON già serializzati.
     */
    public JsonBuilder rawValue(String json) {
        sb.append(json).append(",");
        return this;
    }

    /**
     * Aggiunge una coppia chiave-valore stringa in un'unica chiamata.
     */
    public JsonBuilder add(String key, String value) {
        return key(key).value(value);
    }

    /**
     * Aggiunge una coppia chiave-valore numerica in un'unica chiamata.
     */
    public JsonBuilder add(String key, Number value) {
        return key(key).value(value);
    }

    /**
     * Aggiunge una coppia chiave-valore booleana in un'unica chiamata.
     */
    public JsonBuilder add(String key, Boolean value) {
        return key(key).value(value);
    }

    /**
     * Aggiunge una coppia chiave-valore LocalDateTime in un'unica chiamata.
     */
    public JsonBuilder add(String key, LocalDateTime value) {
        return key(key).value(value);
    }

    private void removeTrailingComma() {
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ',') {
            sb.deleteCharAt(sb.length() - 1);
        }
    }

    /**
     * Esegue l'escape dei caratteri speciali per JSON.
     */
    private String escape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Override
    public String toString() {
        return sb.toString();
    }
}
