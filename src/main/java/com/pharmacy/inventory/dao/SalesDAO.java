package com.pharmacy.inventory.dao;

import com.pharmacy.inventory.model.Sale;
import com.pharmacy.inventory.model.SaleActivity;
import com.pharmacy.inventory.model.SaleItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;

@Repository
public class SalesDAO implements SalesRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public SalesDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public long createSale(Long customerId, String paymentMethod, double totalAmount, double discount) {
        String sql = "INSERT INTO sales (customer_id, total_amount, discount, payment_method, sale_date) VALUES (?, ?, ?, ?, NOW())";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            if (customerId == null || customerId <= 0) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setLong(1, customerId);
            }
            ps.setDouble(2, totalAmount);
            ps.setDouble(3, discount);
            ps.setString(4, paymentMethod);
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to retrieve generated sale_id");
        }
        return key.longValue();
    }

    @Override
    public void insertSaleItem(SaleItem item) {
        String sql = "INSERT INTO sale_items (sale_id, item_id, batch_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                item.getSaleId(),
                item.getItemId(),
                item.getBatchId(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal());
    }

    @Override
    public Sale findSaleById(int saleId) {
        String sql = "SELECT sale_id, customer_id, total_amount, discount, payment_method, sale_date FROM sales WHERE sale_id = ?";
        List<Sale> rows = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Sale s = new Sale();
            s.setSaleId(rs.getInt("sale_id"));
            s.setCustomerId(rs.getInt("customer_id"));
            s.setTotalAmount(rs.getDouble("total_amount"));
            s.setDiscount(rs.getDouble("discount"));
            s.setPaymentMethod(rs.getString("payment_method"));
            Timestamp ts = rs.getTimestamp("sale_date");
            if (ts != null) {
                s.setSaleDate(ts.toLocalDateTime());
            }
            return s;
        }, saleId);
        return rows.stream().findFirst().orElse(null);
    }

    @Override
    public List<SaleItem> findSaleItemsBySaleId(int saleId) {
        String sql = "SELECT sale_item_id, sale_id, item_id, batch_id, quantity, unit_price, subtotal FROM sale_items WHERE sale_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SaleItem item = new SaleItem();
            item.setSaleItemId(rs.getLong("sale_item_id"));
            item.setSaleId(rs.getInt("sale_id"));
            item.setItemId(rs.getInt("item_id"));
            item.setBatchId(rs.getInt("batch_id"));
            item.setQuantity(rs.getInt("quantity"));
            item.setUnitPrice(rs.getDouble("unit_price"));
            item.setSubtotal(rs.getDouble("subtotal"));
            return item;
        }, saleId);
    }

    @Override
    public void markSaleVoided(int saleId) {
        String sql = "UPDATE sales SET total_amount = 0, discount = 0 WHERE sale_id = ?";
        jdbcTemplate.update(sql, saleId);
    }

    @Override
    public double getTodaysProfit() {
        String sql = "SELECT COALESCE(SUM((si.unit_price - b.purchase_price) * si.quantity), 0.0) " +
                "FROM sale_items si " +
                "JOIN sales s ON si.sale_id = s.sale_id " +
                "JOIN batches b ON si.batch_id = b.batch_id " +
                "WHERE DATE(s.sale_date) = CURDATE() " +
                "AND s.total_amount > 0";
        Double val = jdbcTemplate.queryForObject(sql, Double.class);
        return val != null ? val : 0.0;
    }

    @Override
    public double getTodaysSalesRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0.0) FROM sales WHERE DATE(sale_date) = CURDATE()";
        Double val = jdbcTemplate.queryForObject(sql, Double.class);
        return val != null ? val : 0.0;
    }

    @Override
    public List<SaleActivity> getTodaysSalesDetails() {
        String sql = "SELECT TIME(s.sale_date) as time_only, i.name, si.quantity, si.subtotal " +
                "FROM sales s " +
                "JOIN sale_items si ON s.sale_id = si.sale_id " +
                "JOIN items i ON si.item_id = i.item_id " +
                "WHERE DATE(s.sale_date) = CURDATE() " +
                "ORDER BY s.sale_date DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new SaleActivity(
                rs.getString("time_only"),
                rs.getString("name"),
                rs.getInt("quantity"),
                rs.getDouble("subtotal")
        ));
    }

    @Override
    public List<Sale> getSalesHistory() {
        String sql = "SELECT s.sale_id, s.sale_date, " +
                "COALESCE(CONCAT(c.first_name, ' ', c.last_name), 'Walk-in') as customer_name, " +
                "s.total_amount, s.payment_method, " +
                "CASE WHEN s.total_amount = 0 THEN 'VOIDED' ELSE s.payment_method END as payment_status, " +
                "s.discount " +
                "FROM sales s " +
                "LEFT JOIN customers c ON s.customer_id = c.customer_id " +
                "ORDER BY s.sale_date DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Sale sale = new Sale();
            sale.setSaleId(rs.getInt("sale_id"));
            Timestamp ts = rs.getTimestamp("sale_date");
            if (ts != null) {
                sale.setSaleDate(ts.toLocalDateTime());
            }
            sale.setCustomerName(rs.getString("customer_name"));
            sale.setTotalAmount(rs.getDouble("total_amount"));
            sale.setPaymentMethod(rs.getString("payment_method"));
            sale.setPaymentStatus(rs.getString("payment_status"));
            sale.setDiscount(rs.getDouble("discount"));
            return sale;
        });
    }

    @Override
    public List<SaleItem> getSaleItems(int saleId) {
        String sql = "SELECT i.name, si.quantity, si.unit_price, si.subtotal " +
                "FROM sale_items si " +
                "JOIN items i ON si.item_id = i.item_id " +
                "WHERE si.sale_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SaleItem item = new SaleItem();
            item.setItemName(rs.getString("name"));
            item.setQuantity(rs.getInt("quantity"));
            item.setUnitPrice(rs.getDouble("unit_price"));
            item.setSubtotal(rs.getDouble("subtotal"));
            return item;
        }, saleId);
    }
}
