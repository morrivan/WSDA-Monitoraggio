package com.ivanmorr.wsda_monitoraggio.models;

/**
 * Interfaccia per oggetti che possono essere serializzati in formato JSON.
 * I modelli che implementano questa interfaccia devono fornire un metodo toJson().
 */
public interface JsonSerializable {
    
    /**
     * Serializza l'oggetto in una stringa JSON.
     * @return rappresentazione JSON dell'oggetto
     */
    String toJson();
}
