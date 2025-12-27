package com.ivanmorr.wsda_monitoraggio.dao;

import com.ivanmorr.wsda_monitoraggio.models.DistributorMonitoring;
import com.ivanmorr.wsda_monitoraggio.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DistribotorMonitoringDAO {
    
    private static final String TABLE_NAME = "monitoraggio_distributori";
    
    /**
     * Salva o aggiorna un distributore nel database
     * Se l'ID esiste già, aggiorna i dati, altrimenti inserisce un nuovo record
     */
    public boolean save(DistributorMonitoring distributor) {
        String checkSql = "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE id = ?";
        String insertSql = "INSERT INTO " + TABLE_NAME + " (id, location, latitude, longitude, status, last_heartbeat) VALUES (?, ?, ?, ?, ?, ?)";
        String updateSql = "UPDATE " + TABLE_NAME + " SET location = ?, latitude = ?, longitude = ?, status = ?, last_heartbeat = ? WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            
            // Verifica se il distributore esiste già
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, distributor.getId());
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            boolean exists = rs.getInt(1) > 0;
            rs.close();
            checkStmt.close();
            
            if (exists) {
                // Aggiorna
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setString(1, distributor.getLocation());
                updateStmt.setObject(2, distributor.getLatitude());
                updateStmt.setObject(3, distributor.getLongitude());
                updateStmt.setString(4, distributor.getStatus());
                updateStmt.setObject(5, distributor.getLastHeartbeat());
                updateStmt.setString(6, distributor.getId());
                updateStmt.executeUpdate();
                updateStmt.close();
            } else {
                // Inserisci
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setString(1, distributor.getId());
                insertStmt.setString(2, distributor.getLocation());
                insertStmt.setObject(3, distributor.getLatitude());
                insertStmt.setObject(4, distributor.getLongitude());
                insertStmt.setString(5, distributor.getStatus());
                insertStmt.setObject(6, distributor.getLastHeartbeat());
                insertStmt.executeUpdate();
                insertStmt.close();
            }
            
            return true;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    /**
     * Trova un distributore per ID
     */
    public DistributorMonitoring findById(String id) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToDistributor(rs);
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        
        return null;
    }
    
    /**
     * Restituisce la lista di tutti i distributori
     */
    public List<DistributorMonitoring> findAll() {
        String sql = "SELECT * FROM " + TABLE_NAME;
        List<DistributorMonitoring> distributors = new ArrayList<>();
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                distributors.add(mapResultSetToDistributor(rs));
            }
            
            rs.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        
        return distributors;
    }
    
    /**
     * Elimina un distributore dal database
     */
    public boolean delete(String id) {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE id = ?";
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, id);
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    /**
     * Aggiorna il timestamp dell'ultimo heartbeat ricevuto
     */
    public boolean updateHeartbeat(String id) {
        String sql = "UPDATE " + TABLE_NAME + " SET last_heartbeat = ? WHERE id = ?";
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setObject(1, LocalDateTime.now());
            stmt.setString(2, id);
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    /**
     * Aggiorna lo stato di un distributore
     */
    public boolean updateStatus(String id, String status) {
        String sql = "UPDATE " + TABLE_NAME + " SET status = ? WHERE id = ?";
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setString(2, id);
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
    }
    
    /**
     * Trova distributori che non hanno inviato heartbeat da un certo numero di minuti
     * e che non sono in stato SUSPENDED
     */
    public List<DistributorMonitoring> findDistributorsWithoutHeartbeat(int minutes) {
        String sql = "SELECT * FROM " + TABLE_NAME + 
                     " WHERE status != 'SUSPENDED' " +
                     " AND (last_heartbeat IS NULL OR last_heartbeat < NOW() + INTERVAL 1 HOUR - INTERVAL ? MINUTE)";
        
        List<DistributorMonitoring> distributors = new ArrayList<>();
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, minutes);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                distributors.add(mapResultSetToDistributor(rs));
            }
            
            rs.close();
            stmt.close();
            stmt.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection(conn);
        }
        
        return distributors;
    }
    
    /**
     * Metodo helper per mappare un ResultSet in un oggetto DistributorMonitoring
     */
    private DistributorMonitoring mapResultSetToDistributor(ResultSet rs) throws SQLException {
        DistributorMonitoring distributor = new DistributorMonitoring();
        distributor.setId(rs.getString("id"));
        distributor.setLocation(rs.getString("location"));
        
        Double latitude = rs.getDouble("latitude");
        distributor.setLatitude(rs.wasNull() ? null : latitude);
        
        Double longitude = rs.getDouble("longitude");
        distributor.setLongitude(rs.wasNull() ? null : longitude);
        
        distributor.setStatus(rs.getString("status"));
        
        Timestamp timestamp = rs.getTimestamp("last_heartbeat");
        distributor.setLastHeartbeat(timestamp != null ? timestamp.toLocalDateTime() : null);
        
        return distributor;
    }
}
