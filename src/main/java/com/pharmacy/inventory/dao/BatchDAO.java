package com.pharmacy.inventory.dao;

import com.pharmacy.inventory.model.Batch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

@Repository
public class BatchDAO implements BatchRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public BatchDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean addBatch(Batch batch) {
        if (batch.getSellingPrice() <= batch.getPurchasePrice()) {
            System.err.println("Validation Error: Selling price must be higher than purchase price.");
            return false;
        }

        String sql = "INSERT INTO batches (batch_number, item_id, quantity_received, quantity_remaining, " +
                "manufactured_date, expiration_date, purchase_price, selling_price, " +
                "storage_location, status, received_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURDATE())";

        try {
            String bNum = (batch.getBatchNumber() == null || batch.getBatchNumber().isEmpty())
                    ? "BCH-" + System.currentTimeMillis() : batch.getBatchNumber();

            int rows = jdbcTemplate.update(sql,
                    bNum,
                    batch.getItemId(),
                    batch.getQuantityReceived(),
                    batch.getQuantityReceived(),
                    Date.valueOf(batch.getManufacturedDate()),
                    Date.valueOf(batch.getExpirationDate()),
                    batch.getPurchasePrice(),
                    batch.getSellingPrice(),
                    batch.getStorageLocation(),
                    batch.getStatus() == null ? "active" : batch.getStatus());
            return rows > 0;
        } catch (Exception e) {
            System.err.println("Error adding batch: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Batch> findAvailableBatchesFefo(int itemId, LocalDate today) {
        String sql = "SELECT batch_id, batch_number, item_id, quantity_received, quantity_remaining, " +
                "expiration_date, purchase_price, selling_price, storage_location, status, received_date " +
                "FROM batches " +
                "WHERE item_id = ? AND quantity_remaining > 0 AND status = 'active' " +
                "AND expiration_date > ? " +
                "ORDER BY expiration_date ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Batch b = new Batch();
            b.setBatchId(rs.getLong("batch_id"));
            b.setBatchNumber(rs.getString("batch_number"));
            b.setItemId(rs.getInt("item_id"));
            b.setQuantityReceived(rs.getInt("quantity_received"));
            b.setQuantityRemaining(rs.getInt("quantity_remaining"));
            b.setExpirationDate(rs.getString("expiration_date"));
            b.setPurchasePrice(rs.getDouble("purchase_price"));
            b.setSellingPrice(rs.getDouble("selling_price"));
            b.setStorageLocation(rs.getString("storage_location"));
            b.setStatus(rs.getString("status"));
            b.setReceivedDate(rs.getString("received_date"));
            return b;
        }, itemId, Date.valueOf(today));
    }

    @Override
    public void decrementQuantity(long batchId, int quantity) {
        String sql = "UPDATE batches SET quantity_remaining = quantity_remaining - ? WHERE batch_id = ? AND quantity_remaining >= ?";
        int updated = jdbcTemplate.update(sql, quantity, batchId, quantity);
        if (updated == 0) {
            throw new IllegalStateException("Failed to decrement batch " + batchId + " by " + quantity);
        }
    }

    @Override
    public void incrementQuantity(long batchId, int quantity) {
        String sql = "UPDATE batches SET quantity_remaining = quantity_remaining + ? WHERE batch_id = ?";
        jdbcTemplate.update(sql, quantity, batchId);
    }

    @Override
    public List<Batch> getLowStockBatches() {
        String sql = "SELECT i.name, b.batch_number, b.quantity_remaining " +
                "FROM batches b JOIN items i ON b.item_id = i.item_id " +
                "WHERE b.quantity_remaining < 10 AND b.status = 'active'";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Batch b = new Batch();
            b.setItemName(rs.getString("name"));
            b.setBatchNumber(rs.getString("batch_number"));
            b.setQuantityRemaining(rs.getInt("quantity_remaining"));
            return b;
        });
    }

    @Override
    public List<Batch> getExpiringBatches() {
        String sql = "SELECT i.name, b.batch_number, b.expiration_date " +
                "FROM batches b JOIN items i ON b.item_id = i.item_id " +
                "WHERE b.expiration_date <= DATE_ADD(CURDATE(), INTERVAL 30 DAY) " +
                "AND b.expiration_date >= CURDATE() AND b.status = 'active'";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Batch b = new Batch();
            b.setItemName(rs.getString("name"));
            b.setBatchNumber(rs.getString("batch_number"));
            b.setExpirationDate(rs.getString("expiration_date"));
            return b;
        });
    }

    @Override
    public List<Batch> getBatchesByItem(int itemId) {
        String sql = "SELECT batch_id, batch_number, quantity_remaining, purchase_price, " +
                "expiration_date, storage_location " +
                "FROM batches " +
                "WHERE item_id = ? AND quantity_remaining > 0 AND status = 'active' " +
                "ORDER BY expiration_date ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Batch b = new Batch();
            b.setBatchId(rs.getLong("batch_id"));
            b.setBatchNumber(rs.getString("batch_number"));
            b.setQuantityRemaining(rs.getInt("quantity_remaining"));
            b.setPurchasePrice(rs.getDouble("purchase_price"));
            b.setExpirationDate(rs.getString("expiration_date"));
            b.setStorageLocation(rs.getString("storage_location"));
            return b;
        }, itemId);
    }
}
