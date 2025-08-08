package bakery.dao;

import bakery.dao.interfaces.ContractorCustomerRelationsDAOInterface;
import bakery.db.DBConnection;
import bakery.model.ContractorCustomerRelations;
import bakery.model.Customer;
import bakery.utils.exceptions.DataAccessException;
import com.itextpdf.text.log.Logger;
import com.itextpdf.text.log.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContractorCustomerRelationsDAOImpl implements ContractorCustomerRelationsDAOInterface {

    private static final Logger logger = LoggerFactory.getLogger(ContractorCustomerRelationsDAOImpl.class);
    
    @Override
    public List<ContractorCustomerRelations> findByContractorId(Integer contractorId) {
        List<ContractorCustomerRelations> list = new ArrayList<>();
        String sql = "SELECT * FROM contractor_customer_relations WHERE contractor_id = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, contractorId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    @Override
    public List<Customer> findContractorsByBakeryId(Integer bakeryId) {
        List<Customer> contractors = new ArrayList<>();
        String sql = "SELECT c.id, c.remained, c.customerType, c.contractor_id, c.carNumber, c.is_deleted, "
                   + "u.name, u.email, u.address, u.phone "
                   + "FROM contractor_customer_relations crr "
                   + "JOIN customer c ON crr.contractor_id = c.id "
                   + "JOIN user u ON c.id = u.id "
                   + "WHERE crr.customer_id = ? AND c.is_deleted = 0 AND u.is_deleted = 0";
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, bakeryId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                contractors.add(mapRowToCustomer(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding contractors for bakery ID: " + bakeryId, e);
            throw new DataAccessException("Failed to retrieve contractors for bakery", e);
        }
        return contractors;
    }

    private Customer mapRowToCustomer(ResultSet rs) throws SQLException {
        return new Customer.Builder()
                .id(rs.getInt("id"))
                .name(rs.getString("name"))
                .email(rs.getString("email"))
                .address(rs.getString("address"))
                .phone(rs.getString("phone"))
                .remained(rs.getDouble("remained"))
                .customerType(Customer.CustomerType.valueOf(rs.getString("customerType")))
                .carNumber(rs.getString("carNumber"))
                .isDeleted(rs.getBoolean("is_deleted"))
                .build();
    }

    @Override
    public List<Integer> findContractorIdsByCustomerId(Integer customerId) {
        List<Integer> contractorIds = new ArrayList<>();
        String sql = "SELECT contractor_id FROM contractor_customer_relations WHERE customer_id = ?";
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                contractorIds.add(rs.getInt("contractor_id"));
            }
        } catch (SQLException e) {
            logger.error("Error finding contractor IDs for customer ID: " + customerId, e);
            throw new DataAccessException("Failed to retrieve contractor IDs", e);
        }
        return contractorIds;
    }
    
    @Override
    public boolean insert(ContractorCustomerRelations entity) {
        String sql = "INSERT INTO contractor_customer_relations (contractor_id, customer_id) VALUES (?, ?)";
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, entity.getContractor_id());
            stmt.setInt(2, entity.getCustomer_id());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(ContractorCustomerRelations entity) {
        String sql = "UPDATE contractor_customer_relations SET contractor_id = ?, customer_id = ? WHERE id = ?";
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, entity.getContractor_id());
            stmt.setInt(2, entity.getCustomer_id());
            stmt.setInt(3, entity.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM contractor_customer_relations WHERE id = ?";
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
@Override
    public boolean deleteByContractorAndCustomerId(Integer customerId,Integer contractorId) {
        String sql = "DELETE FROM contractor_customer_relations WHERE contractor_id=? and customer_id = ?";
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, contractorId);
            stmt.setInt(2, customerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Optional<ContractorCustomerRelations> getById(Integer id) {
        String sql = "SELECT * FROM contractor_customer_relations WHERE id = ?";
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<ContractorCustomerRelations> getAll() {
        List<ContractorCustomerRelations> list = new ArrayList<>();
        String sql = "SELECT * FROM contractor_customer_relations";
        try  (Connection connection = DBConnection.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private ContractorCustomerRelations mapRow(ResultSet rs) throws SQLException {
        ContractorCustomerRelations relation = new ContractorCustomerRelations();
        relation.setId(rs.getInt("id"));
        relation.setContractor_id(rs.getInt("contractor_id"));
        relation.setCustomer_id(rs.getInt("customer_id"));
        return relation;
    }
}
