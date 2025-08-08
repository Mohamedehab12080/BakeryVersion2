package bakery.dao;

import bakery.dao.interfaces.ConstantDAOInterface;
import bakery.db.DBConnection;
import bakery.model.Constant;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConstantDAOImpl implements ConstantDAOInterface {

    @Override
    public boolean insert(Constant entity) {
        String sql = "INSERT INTO constants (name, value) VALUES (?, ?)";
        
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getName());
            statement.setString(2, entity.getValue());
            
            int rowsInserted = statement.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(Constant entity) {
        String sql = "UPDATE constants SET name = ?, value = ? WHERE id = ?";
        
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getName());
            statement.setString(2, entity.getValue());
            statement.setInt(3, entity.getId());
            
            int rowsUpdated = statement.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM constants WHERE id = ?";
        
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            
            int rowsDeleted = statement.executeUpdate();
            return rowsDeleted > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Optional<Constant> getById(Integer id) {
        String sql = "SELECT * FROM constants WHERE id = ?";
        Constant constant = null;
        
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    constant = new Constant();
                    constant.setId(resultSet.getInt("id"));
                    constant.setName(resultSet.getString("name"));
                    constant.setValue(resultSet.getString("value"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return Optional.ofNullable(constant);
    }

     public Optional<Constant> getByName(String name) {
        String sql = "SELECT * FROM constants WHERE name = ?";
        Constant constant = null;
        
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    constant = new Constant();
                    constant.setId(resultSet.getInt("id"));
                    constant.setName(resultSet.getString("name"));
                    constant.setValue(resultSet.getString("value"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return Optional.ofNullable(constant);
    }
    public Optional<Constant> getByValue(String value) {
        String sql = "SELECT * FROM constants WHERE value = ?";
        Constant constant = null;
        
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    constant = new Constant();
                    constant.setId(resultSet.getInt("id"));
                    constant.setName(resultSet.getString("name"));
                    constant.setValue(resultSet.getString("value"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return Optional.ofNullable(constant);
    }

    @Override
    public List<Constant> getAll() {
        String sql = "SELECT * FROM constants";
        List<Constant> constants = new ArrayList<>();
        
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                Constant constant = new Constant();
                constant.setId(resultSet.getInt("id"));
                constant.setName(resultSet.getString("name"));
                constant.setValue(resultSet.getString("value"));
                constants.add(constant);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return constants;
    }
}