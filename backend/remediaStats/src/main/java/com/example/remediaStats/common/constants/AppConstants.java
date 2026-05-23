package com.example.remediaStats.common.constants;

/**
 * Constante globale ale aplicației
 */
public class AppConstants {
    
    // API Paths
    public static final String API_BASE_PATH = "/api";
    public static final String API_COMENZI_NORMALE = "/api/comenzi-normale";
    public static final String API_COMENZI_SPECIALE = "/api/comenzi-speciale";
    public static final String API_TASKURI = "/api/taskuri";
    public static final String API_GESTIUNI = "/api/gestiuni";
    public static final String API_NOMENCLATOR = "/api/nomenclator";
    public static final String API_AUTH = "/api/auth";
    
    // Validation Messages
    public static final String VALIDATION_FIELD_REQUIRED = "Campo este obligatoriu";
    public static final String VALIDATION_ID_REQUIRED = "ID-ul este obligatoriu";
    public static final String VALIDATION_CIM_REQUIRED = "CIM-ul este obligatoriu";
    public static final String VALIDATION_USER_ID_REQUIRED = "ID-ul utilizatorului este obligatoriu";
    public static final String VALIDATION_STATUS_INVALID = "Statusul este invalid";
    public static final String VALIDATION_URGENCY_INVALID = "Urgența este invalidă";
    
    // Error Messages
    public static final String ERROR_RESOURCE_NOT_FOUND = "{0} nu a fost găsit";
    public static final String ERROR_INVALID_STATUS_TRANSITION = "Tranzitie de status invalida de la {0} la {1}";
    public static final String ERROR_INVALID_PRIORITY_LEVEL = "Nivelul de prioritate nu este valid";
    
    // Success Messages
    public static final String SUCCESS_CREATED = "Resursă creată cu succes";
    public static final String SUCCESS_UPDATED = "Resursă actualizată cu succes";
    public static final String SUCCESS_DELETED = "Resursă ștearsă cu succes";
    public static final String SUCCESS_STATUS_CHANGED = "Status schimbat cu succes";
    
    private AppConstants() {
        // Prevent instantiation
    }
}
