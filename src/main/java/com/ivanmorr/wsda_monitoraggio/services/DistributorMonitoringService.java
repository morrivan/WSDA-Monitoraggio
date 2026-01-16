package com.ivanmorr.wsda_monitoraggio.services;

import com.ivanmorr.wsda_monitoraggio.dao.DistribotorMonitoringDAO;
import com.ivanmorr.wsda_monitoraggio.models.DistributorMonitoring;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

/**
 * Service Layer per la gestione della logica di business dei distributori.
 * Separa la logica di business dalle Servlet (Controller).
 */
public class DistributorMonitoringService {

    private final DistribotorMonitoringDAO dao;

    // Configurazione per il controllo dei guasti
    private static final int FAULT_CHECK_INTERVAL_SECONDS = 30;
    private static final int HEARTBEAT_TIMEOUT_MINUTES = 3;
    private static LocalDateTime lastFaultCheckTime = null;

    // Stati validi per un distributore
    private static final List<String> VALID_STATUSES = Arrays.asList("ACTIVE", "INACTIVE", "SUSPENDED", "FAULT");

    public DistributorMonitoringService() {
        this.dao = new DistribotorMonitoringDAO();
    }

    public DistributorMonitoringService(DistribotorMonitoringDAO dao) {
        this.dao = dao;
    }

    /**
     * Recupera tutti i distributori.
     */
    public List<DistributorMonitoring> findAll() {
        return dao.findAll();
    }

    /**
     * Cerca un distributore per ID.
     */
    public DistributorMonitoring findById(String id) {
        return dao.findById(id);
    }

    /**
     * Controlla e marca come FAULT i distributori senza heartbeat recente.
     * Esegue il controllo solo se è passato abbastanza tempo dall'ultimo check.
     * @return true se il controllo è stato eseguito, false se è stato saltato
     */
    public boolean checkAndMarkFaultyDistributors() {
        LocalDateTime now = LocalDateTime.now();

        if (!shouldCheckFaults(now)) {
            return false;
        }

        List<DistributorMonitoring> faultyDistributors = 
                dao.findDistributorsWithoutHeartbeat(HEARTBEAT_TIMEOUT_MINUTES);

        for (DistributorMonitoring distributor : faultyDistributors) {
            if (!"FAULT".equals(distributor.getStatus())) {
                dao.updateStatus(distributor.getId(), "FAULT");
            }
        }

        lastFaultCheckTime = now;
        return true;
    }

    /**
     * Verifica se è necessario controllare i distributori guasti.
     */
    private boolean shouldCheckFaults(LocalDateTime now) {
        if (lastFaultCheckTime == null) {
            return true;
        }
        long secondsSinceLastCheck = ChronoUnit.SECONDS.between(lastFaultCheckTime, now);
        return secondsSinceLastCheck >= FAULT_CHECK_INTERVAL_SECONDS;
    }

    /**
     * Restituisce il timestamp dell'ultimo controllo guasti.
     */
    public LocalDateTime getLastFaultCheckTime() {
        return lastFaultCheckTime;
    }

    /**
     * Registra un nuovo distributore o aggiorna uno esistente.
     * @return il distributore registrato/aggiornato, o null in caso di errore
     */
    public DistributorMonitoring registerDistributor(String id, String location, Double latitude, Double longitude) {
        DistributorMonitoring existing = dao.findById(id);

        if (existing != null) {
            // Aggiorna il distributore esistente
            existing.setLocation(location);
            existing.setLatitude(latitude);
            existing.setLongitude(longitude);
            existing.setStatus("ACTIVE");
            existing.setLastHeartbeat(LocalDateTime.now());

            boolean success = dao.save(existing);
            return success ? existing : null;
        } else {
            // Crea un nuovo distributore
            DistributorMonitoring distributor = new DistributorMonitoring();
            distributor.setId(id);
            distributor.setLocation(location);
            distributor.setLatitude(latitude);
            distributor.setLongitude(longitude);
            distributor.setStatus("ACTIVE");
            distributor.setLastHeartbeat(LocalDateTime.now());

            boolean success = dao.save(distributor);
            return success ? distributor : null;
        }
    }

    /**
     * Verifica se un distributore esiste già.
     */
    public boolean distributorExists(String id) {
        return dao.findById(id) != null;
    }

    /**
     * Processa un heartbeat per un distributore.
     * @return true se l'heartbeat è stato processato correttamente
     */
    public boolean processHeartbeat(String distributorId) {
        DistributorMonitoring distributor = dao.findById(distributorId);
        if (distributor == null) {
            return false;
        }

        boolean heartbeatUpdated = dao.updateHeartbeat(distributorId);
        if (!heartbeatUpdated) {
            return false;
        }

        // Se era in stato FAULT, riportalo ad ACTIVE
        if ("FAULT".equals(distributor.getStatus())) {
            dao.updateStatus(distributorId, "ACTIVE");
        }

        return true;
    }

    /**
     * Aggiorna lo stato di un distributore.
     * @return array con [oldStatus, newStatus] o null se errore
     */
    public String[] updateDistributorStatus(String distributorId, String newStatus) {
        DistributorMonitoring distributor = dao.findById(distributorId);
        if (distributor == null) {
            return null;
        }

        String oldStatus = distributor.getStatus();
        boolean updated = dao.updateStatus(distributorId, newStatus);

        return updated ? new String[]{oldStatus, newStatus} : null;
    }

    /**
     * Valida se uno stato è valido.
     */
    public boolean isValidStatus(String status) {
        return VALID_STATUSES.contains(status.toUpperCase());
    }

    /**
     * Rimuove un distributore.
     * @return true se rimosso con successo
     */
    public boolean removeDistributor(String distributorId) {
        DistributorMonitoring distributor = dao.findById(distributorId);
        if (distributor == null) {
            return false;
        }
        return dao.delete(distributorId);
    }

    /**
     * Trova distributori senza heartbeat entro un certo numero di minuti.
     */
    public List<DistributorMonitoring> findDistributorsWithoutHeartbeat(int minutes) {
        return dao.findDistributorsWithoutHeartbeat(minutes);
    }

    /**
     * Restituisce i minuti di timeout per l'heartbeat.
     */
    public int getHeartbeatTimeoutMinutes() {
        return HEARTBEAT_TIMEOUT_MINUTES;
    }
}
