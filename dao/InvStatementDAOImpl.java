/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bakery.dao;

import bakery.base.BaseDAO;
import bakery.dao.interfaces.InvStatementDAOInterface;
import bakery.db.DBConnection;
import bakery.model.InvStatement;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InvStatementDAOImpl implements InvStatementDAOInterface {

    @Override
    public boolean insert(InvStatement entity) {
        String sql = "INSERT INTO inv_statement (name, price, created_by, created_date) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, entity.getName());
            statement.setDouble(2, entity.getPrice());
            statement.setString(3, entity.getCreatedBy());
            statement.setTimestamp(4, Timestamp.valueOf(entity.getCreatedDate()));

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                return false;
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getInt(1));
                }
            }

            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(InvStatement entity) {
        String sql = "UPDATE inv_statement SET name = ?, price = ?, updated_by = ?, updated_date = ? WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getName());
            statement.setDouble(2, entity.getPrice());
            statement.setString(3, entity.getUpdatedBy());
            statement.setTimestamp(4, Timestamp.valueOf(entity.getUpdatedDate()));
            statement.setInt(5, entity.getId());

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM inv_statement WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Optional<InvStatement> getById(Integer id) {
        String sql = "SELECT * FROM inv_statement WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToInvStatement(resultSet));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return Optional.empty();
    }

    @Override
    public List<InvStatement> getAll() {
        List<InvStatement> statements = new ArrayList<>();
        String sql = "SELECT * FROM inv_statement";

        try (Connection connection = DBConnection.getConnection();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                statements.add(mapResultSetToInvStatement(resultSet));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return statements;
    }

    private InvStatement mapResultSetToInvStatement(ResultSet resultSet) throws SQLException {
        return new InvStatement.Builder()
                .id(resultSet.getInt("id"))
                .name(resultSet.getString("name"))
                .price(resultSet.getDouble("price"))
                .createdBy(resultSet.getString("created_by"))
                .createdDate(resultSet.getTimestamp("created_date").toLocalDateTime())
                .updatedBy(resultSet.getString("updated_by"))
                .updatedDate(resultSet.getTimestamp("updated_date") != null
                        ? resultSet.getTimestamp("updated_date").toLocalDateTime() : null)
                .build();
    }

  @Override
public List<InvStatement> searchByName(String name) {
    List<InvStatement> statements = new ArrayList<>();
    String sql = "SELECT * FROM inv_statement WHERE name LIKE ?";
    
    try (Connection connection = DBConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setString(1, "%" + name + "%");
        
        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                statements.add(mapResultSetToInvStatement(resultSet));
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    
    return statements;
}
}
