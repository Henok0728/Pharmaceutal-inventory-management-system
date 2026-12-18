package com.pharmacy.inventory.dao;

import com.pharmacy.inventory.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserDAO {

    private final JdbcTemplate jdbcTemplate;

    public record UserAuthRecord(User user, String passwordHash) {
    }

    @Autowired
    public UserDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Never selects password_hash into the session User model
    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        user.setRfidTag(rs.getString("rfid_tag"));
        user.setInWarehouse(rs.getBoolean("in_warehouse"));
        return user;
    };

    public Optional<UserAuthRecord> findAuthByEmail(String email) {
        String sql = "SELECT user_id, name, email, role, rfid_tag, in_warehouse, password_hash FROM users WHERE email = ?";
        List<UserAuthRecord> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            User user = userRowMapper.mapRow(rs, rowNum);
            String passwordHash = rs.getString("password_hash");
            return new UserAuthRecord(user, passwordHash);
        }, email);
        return results.stream().findFirst();
    }

    public List<User> getAllUsers() {
        String sql = "SELECT user_id, name, email, role, rfid_tag, in_warehouse FROM users ORDER BY user_id ASC";
        return jdbcTemplate.query(sql, userRowMapper);
    }

    public boolean addUser(User user, String passwordHash) {
        String sql = "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)";
        try {
            int rows = jdbcTemplate.update(sql, user.getName(), user.getEmail(), passwordHash, user.getRole());
            return rows > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean deleteUser(long userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        return jdbcTemplate.update(sql, userId) > 0;
    }

    public User findByRfidTag(String tag) {
        String sql = "SELECT user_id, name, email, role, rfid_tag, in_warehouse FROM users WHERE rfid_tag = ?";
        List<User> results = jdbcTemplate.query(sql, userRowMapper, tag);
        return results.stream().findFirst().orElse(null);
    }

    public void updateWarehouseStatus(long userId, boolean inWarehouse) {
        String sql = "UPDATE users SET in_warehouse = ? WHERE user_id = ?";
        jdbcTemplate.update(sql, inWarehouse, userId);
    }
}
