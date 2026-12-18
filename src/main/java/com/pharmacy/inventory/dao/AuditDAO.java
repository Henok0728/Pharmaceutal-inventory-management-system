package com.pharmacy.inventory.dao;

import com.pharmacy.inventory.model.AuditLog;
import com.pharmacy.inventory.util.UserSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AuditDAO {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public AuditDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void logAction(long userId, String action, String description) {
        String sql = "INSERT INTO audit_logs (user_id, action, table_affected) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, (int) userId, action, description);
    }

    public void log(String action, String table, Integer recordId) {
        String sql = "INSERT INTO audit_logs (user_id, action, table_affected, record_id) VALUES (?, ?, ?, ?)";
        long userId = UserSession.getCurrentUser() != null ? UserSession.getCurrentUser().getUserId() : 0;
        jdbcTemplate.update(sql, userId, action, table, recordId);
    }

    public List<AuditLog> getAllLogs() {
        String sql = "SELECT a.log_id, COALESCE(u.name, 'SYSTEM') AS staff_name, a.action, a.table_affected, a.record_id, a.timestamp " +
                "FROM audit_logs a LEFT JOIN users u ON a.user_id = u.user_id " +
                "ORDER BY a.timestamp DESC LIMIT 200";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Object recIdObj = rs.getObject("record_id");
            Integer recId = recIdObj != null ? ((Number) recIdObj).intValue() : null;
            return new AuditLog(
                    rs.getLong("log_id"),
                    rs.getString("staff_name"),
                    rs.getString("action"),
                    rs.getString("table_affected"),
                    recId,
                    rs.getTimestamp("timestamp")
            );
        });
    }
}
