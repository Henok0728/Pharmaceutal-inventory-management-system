package com.pharmacy.inventory.dao;

import com.pharmacy.inventory.model.Batch;
import com.pharmacy.inventory.model.WasteRecord;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class WasteDAO {
    private final DataSource dataSource;

    public WasteDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Batch> getExpiredBatches() {
        List<Batch> list = new ArrayList<>();
        String sql = "SELECT b.batch_id, i.item_id, i.name, b.batch_number, b.quantity_remaining, b.expiration_date " +
                "FROM batches b JOIN items i ON b.item_id = i.item_id " +
                "WHERE b.expiration_date <= CURDATE() AND b.quantity_remaining > 0";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Batch b = new Batch();
                b.setBatchId(rs.getLong("batch_id"));
                b.setItemId(rs.getInt("item_id"));
                b.setItemName(rs.getString("name"));
                b.setBatchNumber(rs.getString("batch_number"));
                b.setQuantityRemaining(rs.getInt("quantity_remaining"));
                b.setExpirationDate(rs.getString("expiration_date"));
                list.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void moveToWaste(int batchId, int itemId, int qty, String reason, int userId) {
        String sql = "INSERT INTO waste (batch_id, item_id, quantity_removed, reason, processed_by) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, batchId);
            ps.setInt(2, itemId);
            ps.setInt(3, qty);
            ps.setString(4, reason);
            ps.setInt(5, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<WasteRecord> getWasteLogs() {
        List<WasteRecord> records = new ArrayList<>();
        String sql = "SELECT w.waste_id, w.batch_id, w.item_id, i.name as item_name, b.batch_number, w.quantity_removed, " +
                "w.reason, u.name as staff_name, w.recorded_at " +
                "FROM waste w " +
                "JOIN items i ON w.item_id = i.item_id " +
                "JOIN batches b ON w.batch_id = b.batch_id " +
                "JOIN users u ON w.processed_by = u.user_id " +
                "ORDER BY w.recorded_at DESC";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                WasteRecord record = new WasteRecord();
                record.setWasteId(rs.getLong("waste_id"));
                record.setBatchId(rs.getInt("batch_id"));
                record.setItemId(rs.getInt("item_id"));
                record.setItemName(rs.getString("item_name"));
                record.setBatchNumber(rs.getString("batch_number"));
                record.setQuantityRemoved(rs.getInt("quantity_removed"));
                record.setReason(rs.getString("reason"));
                record.setStaffName(rs.getString("staff_name"));
                record.setRecordedAt(rs.getTimestamp("recorded_at"));
                records.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    public void removeStockFromBatch(int batchId) {
        String sql = "UPDATE batches SET quantity_remaining = 0, status = 'expired' WHERE batch_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, batchId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
