package com.pharmacy.inventory.dao;

import com.pharmacy.inventory.model.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ItemDAO {

    @Autowired
    private DataSource dataSource;

    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT i.item_id, i.name, i.generic_name, i.brand_name, i.barcode, " +
                "i.category, i.dosage_form, i.strength, i.retail_price, i.reorder_level, " +
                "i.prescription_required, COALESCE(SUM(b.quantity_remaining), 0) AS total_stock " +
                "FROM items i LEFT JOIN batches b ON i.item_id = b.item_id " +
                "GROUP BY i.item_id, i.name, i.generic_name, i.brand_name, i.barcode, " +
                "i.category, i.dosage_form, i.strength, i.retail_price, i.reorder_level, " +
                "i.prescription_required";

        try (Connection con = dataSource.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Item item = new Item();
                item.setItem_id(rs.getInt("item_id"));
                item.setName(rs.getString("name"));
                item.setGenericName(rs.getString("generic_name"));
                item.setBrandName(rs.getString("brand_name"));
                item.setBarcode(rs.getString("barcode"));
                item.setCategory(rs.getString("category"));
                item.setDosageForm(rs.getString("dosage_form"));
                item.setStrength(rs.getString("strength"));
                item.setRetailPrice(rs.getDouble("retail_price"));
                item.setReorderLevel(rs.getInt("reorder_level"));
                item.setPrescriptionRequired(rs.getInt("prescription_required") == 1);
                item.setTotalStock(rs.getInt("total_stock"));
                items.add(item);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching items: " + e.getMessage());
        }
        return items;
    }

    public int addItem(Item item) {
        String sql = "INSERT INTO items (name, generic_name, brand_name, barcode, category, " +
                "dosage_form, strength, retail_price, reorder_level, prescription_required) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, item.getName());
            pstmt.setString(2, item.getGenericName());
            pstmt.setString(3, item.getBrandName());
            pstmt.setString(4, item.getBarcode());
            pstmt.setString(5, item.getCategory().toLowerCase());
            pstmt.setString(6, item.getDosageForm());
            pstmt.setString(7, item.getStrength());
            pstmt.setDouble(8, item.getRetailPrice());
            pstmt.setInt(9, item.getReorderLevel());
            pstmt.setInt(10, item.isPrescriptionRequired() ? 1 : 0);

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error inserting item: " + e.getMessage());
        }
        return -1;
    }

    public List<Item> searchItems(String query) {
        String sql = "SELECT i.item_id, i.name, i.brand_name, i.category, i.retail_price, " +
                "COALESCE(SUM(b.quantity_remaining), 0) as total_stock, MAX(b.expiration_date) as latest_expiry, " +
                "i.prescription_required " +
                "FROM items i " +
                "LEFT JOIN batches b ON i.item_id = b.item_id " +
                "WHERE i.name LIKE ? OR i.brand_name LIKE ? OR i.barcode LIKE ? " +
                "GROUP BY i.item_id";

        List<Item> results = new ArrayList<>();
        String searchPattern = "%" + query + "%";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Item item = new Item();
                item.setItem_id(rs.getInt("item_id"));
                item.setName(rs.getString("name"));
                item.setBrandName(rs.getString("brand_name"));
                item.setCategory(rs.getString("category"));
                item.setRetailPrice(rs.getDouble("retail_price"));
                item.setTotalStock(rs.getInt("total_stock"));
                item.setLatestExpiry(rs.getString("latest_expiry"));
                item.setPrescriptionRequired(rs.getBoolean("prescription_required"));
                results.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public void updateItem(Item item) {
        String sql = "UPDATE items SET name=?, generic_name=?, brand_name=?, barcode=?, " +
                "category=?, dosage_form=?, strength=?, retail_price=?, " +
                "reorder_level=?, prescription_required=? WHERE item_id=?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, item.getName());
            pstmt.setString(2, item.getGenericName());
            pstmt.setString(3, item.getBrandName());
            pstmt.setString(4, item.getBarcode());
            pstmt.setString(5, item.getCategory());
            pstmt.setString(6, item.getDosageForm());
            pstmt.setString(7, item.getStrength());
            pstmt.setDouble(8, item.getRetailPrice());
            pstmt.setInt(9, item.getReorderLevel());
            pstmt.setInt(10, item.isPrescriptionRequired() ? 1 : 0);
            pstmt.setInt(11, item.getItem_id());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating item: " + e.getMessage());
        }
    }

    public void removeItem(int item_id) {
        String sql = "DELETE FROM items WHERE item_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, item_id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting item: " + e.getMessage());
        }
    }

    public Item findItemByBarcode(String barcode) {
        String sql = "SELECT * FROM items WHERE barcode = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, barcode);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Item item = new Item();
                    item.setItem_id(rs.getInt("item_id"));
                    item.setName(rs.getString("name"));
                    item.setRetailPrice(rs.getDouble("retail_price"));
                    return item;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int getAnyAvailableBatch(int itemId) {
        String sql = "SELECT batch_id FROM batches WHERE item_id = ? AND quantity_remaining > 0 LIMIT 1";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("batch_id");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public List<Item> getAllItemsList() {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT item_id, name, strength, dosage_form FROM items ORDER BY name ASC";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Item item = new Item();
                item.setItem_id(rs.getInt("item_id"));
                item.setName(rs.getString("name"));
                item.setStrength(rs.getString("strength"));
                item.setDosageForm(rs.getString("dosage_form"));
                items.add(item);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching item list: " + e.getMessage());
        }
        return items;
    }
}
