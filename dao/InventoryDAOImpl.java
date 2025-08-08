/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bakery.dao;

import bakery.dao.interfaces.InventoryDAOInterface;
import bakery.db.DBConnection;
import bakery.model.Inventory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InventoryDAOImpl implements InventoryDAOInterface {

    @Override
    public boolean insert(Inventory inventory) {
        String sql = "INSERT INTO inventory (statement_id, name, productQuantity, created_by, created_date, updated_by, updated_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, inventory.getProductId());
            stmt.setString(2, inventory.getName());
            stmt.setDouble(3, inventory.getProductQuantity());
            stmt.setString(4, inventory.getCreatedBy());
            stmt.setTimestamp(5, Timestamp.valueOf(inventory.getCreatedDate()));
            stmt.setString(6, inventory.getUpdatedBy());
            stmt.setTimestamp(7, Timestamp.valueOf(inventory.getUpdatedDate()));
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace(); // You can use a logger instead
            return false;
        }
    }

    @Override
    public boolean update(Inventory inventory) {
        // First get the existing inventory item
        Optional<Inventory> existingOpt = getById(inventory.getId());
        if (!existingOpt.isPresent()) {
            return false;
        }
        Inventory existing = existingOpt.get();
        
        // Build the SQL dynamically based on which fields are not null
        StringBuilder sql = new StringBuilder("UPDATE inventory SET ");
        List<Object> params = new ArrayList<>();
        
        if (inventory.getProductId()!= null) {
            sql.append("statement_id=?, ");
            params.add(inventory.getProductId());
        }
        
        if (inventory.getName() != null) {
            sql.append("name=?, ");
            params.add(inventory.getName());
        }
        
        if (inventory.getProductQuantity() != null) {
            sql.append("productQuantity=?, ");
            params.add(inventory.getProductQuantity());
        }
        
        // Updated_by and updated_date should always be set
        sql.append("updated_by=?, updated_date=? ");
        params.add(inventory.getUpdatedBy());
        params.add(Timestamp.valueOf(inventory.getUpdatedDate()));
        
        sql.append("WHERE id=?");
        params.add(inventory.getId());
        
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            // Set all parameters
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM inventory WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Optional<Inventory> getById(Integer id) {
        String sql = "SELECT * FROM inventory WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapResultSetToInventory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Inventory> getAll() {
        List<Inventory> list = new ArrayList<>();
        String sql = "SELECT * FROM inventory";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToInventory(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    @Override
    public List<Inventory> getByStatementId(Integer statementId) {
        List<Inventory> list = new ArrayList<>();
        String sql = "SELECT * FROM inventory WHERE statement_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, statementId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToInventory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    @Override
    public List<Inventory> searchByName(String name) {
        List<Inventory> list = new ArrayList<>();
        String sql = "SELECT * FROM inventory WHERE name LIKE ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToInventory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Inventory mapResultSetToInventory(ResultSet rs) throws SQLException {
        return new Inventory.Builder()
                .id(rs.getInt("id"))
                .productId(rs.getInt("statement_id"))
                .name(rs.getString("name"))
                .productQuantity(rs.getDouble("productQuantity"))
                .createdBy(rs.getString("created_by"))
                .createdDate(rs.getTimestamp("created_date").toLocalDateTime())
                .updatedBy(rs.getString("updated_by"))
                .updatedDate(rs.getTimestamp("updated_date").toLocalDateTime())
                .build();
    }
}