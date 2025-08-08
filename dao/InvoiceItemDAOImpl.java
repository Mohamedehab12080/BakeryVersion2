
package bakery.dao;

import bakery.dao.interfaces.InvoiceItemDAOInterface;
import bakery.db.DBConnection;
import bakery.model.InvoiceItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InvoiceItemDAOImpl implements InvoiceItemDAOInterface {
   

    @Override
    public boolean insert(InvoiceItem entity) {
        String sql = "INSERT INTO invoice_item (statement_id, count, weight, rowTotal, bakery_invoice_id) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, entity.getStatementId());
            statement.setDouble(2, entity.getCount());
            statement.setDouble(3, entity.getWeight());
            statement.setDouble(4, entity.getRowTotal());
            statement.setLong(5, entity.getBakeryInvoiceId());
            
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows == 0) {
                return false;
            }
            
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entity.setId(generatedKeys.getLong(1));
                }
            }
            
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(InvoiceItem entity) {
        String sql = "UPDATE invoice_item SET statement_id = ?, count = ?, weight = ?, " +
                     "rowTotal = ?, bakery_invoice_id = ? WHERE id = ?";
        
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, entity.getStatementId());
            statement.setDouble(2, entity.getCount());
            statement.setDouble(3, entity.getWeight());
            statement.setDouble(4, entity.getRowTotal());
            statement.setLong(5, entity.getBakeryInvoiceId());
            statement.setLong(6, entity.getId());
            
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM invoice_item WHERE id = ?";
        
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Optional<InvoiceItem> getById(Long id) {
        String sql = "SELECT * FROM invoice_item WHERE id = ?";
        
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToInvoiceItem(resultSet));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return Optional.empty();
    }

    @Override
    public List<InvoiceItem> getAll() {
        List<InvoiceItem> items = new ArrayList<>();
        String sql = "SELECT * FROM invoice_item";
        
        try (Connection connection = DBConnection.getConnection();
                Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            
            while (resultSet.next()) {
                items.add(mapResultSetToInvoiceItem(resultSet));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return items;
    }

    @Override
    public List<InvoiceItem> findByInvoiceId(Long invoiceId) {
        List<InvoiceItem> items = new ArrayList<>();
        String sql = "SELECT * FROM invoice_item WHERE bakery_invoice_id = ?";
        
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, invoiceId);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    items.add(mapResultSetToInvoiceItem(resultSet));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return items;
    }

    @Override
    public List<InvoiceItem> findByStatementId(int statementId) {
        List<InvoiceItem> items = new ArrayList<>();
        String sql = "SELECT * FROM invoice_item WHERE statement_id = ?";
        
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, statementId);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    items.add(mapResultSetToInvoiceItem(resultSet));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return items;
    }
    
    /**
     *
     * @param id
     */
    @Override
      public boolean deleteByInvoiceId(Long id) {
             String sql = "DELETE FROM invoice_item WHERE bakery_invoice_id= ?";
        
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
      
    private InvoiceItem mapResultSetToInvoiceItem(ResultSet resultSet) throws SQLException {
        return InvoiceItem.builder()
                .id(resultSet.getLong("id"))
                .statementId(resultSet.getInt("statement_id"))
                .count(resultSet.getDouble("count"))
                .weight(resultSet.getDouble("weight"))
                .rowTotal(resultSet.getDouble("rowTotal"))
                .bakeryInvoiceId(resultSet.getLong("bakery_invoice_id"))
                .build();
    }
}