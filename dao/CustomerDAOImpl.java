package bakery.dao;

import bakery.dao.interfaces.CustomerDAO;
import bakery.db.DBConnection;
import bakery.model.ContractorCustomerRelations;
import bakery.model.Customer;
import bakery.model.Customer.CustomerType;
import bakery.utils.SQLUtils;
import bakery.utils.exceptions.DataAccessException;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CustomerDAOImpl implements CustomerDAO {

    private static final Logger LOGGER = Logger.getLogger(CustomerDAOImpl.class.getName());
    private static final String CUSTOMER_TABLE = "customer";
    private static final String USER_TABLE = "user";

    // SQL Constants
    private static final String BASE_SELECT_QUERY
            = "SELECT u.*, c.remained, c.customerType, c.is_deleted "
            + "FROM " + USER_TABLE + " u JOIN " + CUSTOMER_TABLE + " c ON u.id = c.id ";

    @Override
    public boolean delete(Integer id) {
        validateId(id);
        String sql = String.format("UPDATE %s SET is_deleted = 1 WHERE id = ?", CUSTOMER_TABLE);

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error soft-deleting customer with ID: " + id, e);
            throw new DataAccessException("Failed to soft-delete customer with ID: " + id, e);
        }
    }

    @Override
    public List<Customer> findByType(CustomerType type) {
        validateCustomerType(type);
        String sql = BASE_SELECT_QUERY + "WHERE c.customerType = ? AND c.is_deleted = 0";
        return executeCustomerQuery(sql, stmt -> stmt.setString(1, type.name()));
    }

    @Override
    public boolean insert(Customer customer) {
        validateCustomer(customer);

        String userSql = String.format(
                "INSERT INTO %s (name, email, address, phone) VALUES (?, ?, ?, ?)", USER_TABLE);
        String customerSql = String.format(
                "INSERT INTO %s (id, remained, customerType) VALUES (?, ?, ?)",
                CUSTOMER_TABLE);

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Insert into user table first
                int userId = executeUserInsert(conn, userSql, customer);

                // 2. Insert into customer table before any relations
                try (PreparedStatement stmt = conn.prepareStatement(customerSql)) {
                    stmt.setInt(1, userId);
                    stmt.setDouble(2, customer.getRemained());
                    stmt.setString(3, customer.getCUSTOMER_TYPE().name());

                    if (stmt.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                // 3. Only now insert contractor relations (customer exists)
                if (customer.getContractorIds() != null && !customer.getContractorIds().isEmpty()) {
                    String sql = "INSERT INTO contractor_customer_relations (contractor_id, customer_id) VALUES (?, ?)";
                    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        for (Integer contractorId : customer.getContractorIds()) {
                            stmt.setInt(1, contractorId);
                            stmt.setInt(2, userId);
                            stmt.addBatch(); // Using batch for better performance
                        }
                        int[] results = stmt.executeBatch();
                        for (int result : results) {
                            if (result == 0) {
                                conn.rollback();
                                return false;
                            }
                        }
                    }
                }

                conn.commit();
                customer.setId(userId);
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error inserting customer", e);
            throw new DataAccessException("Failed to insert customer", e);
        }
    }

    @Override
    public boolean update(Customer customer) {
        validateCustomer(customer);
        validateId(customer.getId());

        // Build dynamic update queries
        UpdateBuilder userUpdate = new UpdateBuilder("user");
        userUpdate.addField("name", customer.getName());
        userUpdate.addField("email", customer.getEmail());
        userUpdate.addField("address", customer.getAddress());
        userUpdate.addField("phone", customer.getPhone());

        UpdateBuilder customerUpdate = new UpdateBuilder("customer");
        customerUpdate.addField("remained", customer.getRemained());
        customerUpdate.addField("customerType", customer.getCUSTOMER_TYPE() != null
                ? customer.getCUSTOMER_TYPE().name() : null);

        // If nothing to update, return false
        if (!userUpdate.hasFields() && !customerUpdate.hasFields()) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userAffected = 0;
                int customerAffected = 0;

                if (userUpdate.hasFields()) {
                    userUpdate.addCondition("id = ?", customer.getId());
                    userAffected = executeUpdate(conn, userUpdate.build(), userUpdate.getValues());
                }

                if (customerUpdate.hasFields()) {
                    customerUpdate.addCondition("id = ?", customer.getId());
                    customerAffected = executeUpdate(conn, customerUpdate.build(), customerUpdate.getValues());
                }

                conn.commit();
                return userAffected > 0 || customerAffected > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating customer with ID: " + customer.getId(), e);
            throw new DataAccessException("Failed to update customer with ID: " + customer.getId(), e);
        }
    }

    @Override
    public Customer findByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty");
        }

        String sql = BASE_SELECT_QUERY + "WHERE u.phone = ? AND c.is_deleted = 0";
        return executeSingleCustomerQuery(sql, stmt -> stmt.setString(1, phone.trim()));
    }

    @Override
    public boolean restore(Integer id) {
        validateId(id);
        String sql = String.format("UPDATE %s SET is_deleted = 0 WHERE id = ?", CUSTOMER_TABLE);

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error restoring customer with ID: " + id, e);
            throw new DataAccessException("Failed to restore customer with ID: " + id, e);
        }
    }

    @Override
    public List<Customer> findDeletedCustomers() {
        String sql = BASE_SELECT_QUERY + "WHERE c.is_deleted = 1";
        return executeCustomerQuery(sql, stmt -> {
        });
    }

    // Helper method to execute a query that returns a single customer
    private Customer executeSingleCustomerQuery(String sql, StatementPreparer preparer) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            preparer.prepare(stmt);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapResultSetToCustomer(rs) : null;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error executing single customer query: " + sql, e);
            throw new DataAccessException("Failed to execute single customer query", e);
        }
    }

    // Helper method to execute a query that returns multiple customers
    private List<Customer> executeCustomerQuery(String sql, StatementPreparer preparer) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            preparer.prepare(stmt);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Customer> customers = new ArrayList<>();
                while (rs.next()) {
                    customers.add(mapResultSetToCustomer(rs));
                }
                return customers;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error executing customer query: " + sql, e);
            throw new DataAccessException("Failed to execute customer query", e);
        }
    }

    // Helper method to map a ResultSet to a Customer object
    private Customer mapResultSetToCustomer(ResultSet rs) throws SQLException {
        return new Customer.Builder()
                .id(rs.getInt("id"))
                .name(rs.getString("name"))
                .email(SQLUtils.getNullableString(rs, "email"))
                .address(SQLUtils.getNullableString(rs, "address"))
                .phone(SQLUtils.getNullableString(rs, "phone"))
                .remained(SQLUtils.getNullableDouble(rs, "remained"))
                .customerType(CustomerType.valueOf(rs.getString("customerType")))
                .isDeleted(rs.getBoolean("is_deleted"))
                .build();
    }

    @Override
    public List<Customer> findContractors() {
        String sql = BASE_SELECT_QUERY + "WHERE c.customerType IN ('CONTRACTOR', 'CONTRACTOR_DRIVER') AND c.is_deleted = 0";
        return executeCustomerQuery(sql, stmt -> {
        });
    }

    @Override
    public List<Customer> findSubCustomers(int contractorId) {
        String sql = BASE_SELECT_QUERY
                + "JOIN contractor_customer_relations ccr ON u.id = ccr.customer_id "
                + "WHERE ccr.contractor_id = ? AND c.is_deleted = 0";
        return executeCustomerQuery(sql, stmt -> stmt.setInt(1, contractorId));
    }

    @Override
    public List<Customer> findAllSubCustomers() {
        String sql = BASE_SELECT_QUERY
                + "JOIN contractor_customer_relations ccr ON u.id = ccr.customer_id "
                + "WHERE c.is_deleted = 0";
        return executeCustomerQuery(sql, stmt -> {
        });
    }

    @Override
    public List<Customer> findByContractorCarNumber(String contractorCarNumber) {
        if (contractorCarNumber == null || contractorCarNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Car number cannot be empty");
        }

        String sql = BASE_SELECT_QUERY
                + "WHERE c.carNumber = ? AND c.is_deleted = 0";
        return executeCustomerQuery(sql, stmt -> stmt.setString(1, contractorCarNumber.trim()));
    }

    @Override
    public boolean deleteByContractorId(int contractorId) {
        String sql = "DELETE FROM contractor_customer_relations WHERE contractor_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, contractorId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting relations for contractor ID: " + contractorId, e);
            throw new DataAccessException("Failed to delete relations for contractor ID: " + contractorId, e);
        }
    }

    @Override
    public Customer getByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        String sql = BASE_SELECT_QUERY + "WHERE u.name = ? AND c.is_deleted = 0";
        return executeSingleCustomerQuery(sql, stmt -> stmt.setString(1, name.trim()));
    }

    @Override
    public Optional<Customer> getById(Integer id) {
        validateId(id);
        String sql = BASE_SELECT_QUERY + "WHERE u.id = ? AND c.is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapResultSetToCustomer(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error getting customer by ID: " + id, e);
            throw new DataAccessException("Failed to get customer by ID: " + id, e);
        }
    }

    @Override
    public List<Customer> getAll() {
        String sql = BASE_SELECT_QUERY + "WHERE c.is_deleted = 0";
        return executeCustomerQuery(sql, stmt -> {
        });
    }

    @Override
    public List<Customer> findContractorsByBakeryId(Integer bakeryId) {
        return new ContractorCustomerRelationsDAOImpl().findContractorsByBakeryId(bakeryId);
    }

    @Override
    public List<Integer> findContractorsIdsByCustomerId(Integer bakeryId) {
        return new ContractorCustomerRelationsDAOImpl().findContractorIdsByCustomerId(bakeryId);
    }

    // Helper class for building dynamic update queries
    private static class UpdateBuilder {

        private final String table;
        private final List<String> fields = new ArrayList<>();
        private final List<Object> values = new ArrayList<>();
        private String condition;
        private Object conditionValue;

        public UpdateBuilder(String table) {
            this.table = table;
        }

        public void addField(String field, Object value) {
            if (value != null) {
                fields.add(field + " = ?");
                values.add(value);
            }
        }

        public void addCondition(String condition, Object value) {
            this.condition = condition;
            this.conditionValue = value;
        }

        public boolean hasFields() {
            return !fields.isEmpty();
        }

        public String build() {
            if (fields.isEmpty()) {
                throw new IllegalStateException("No fields to update");
            }

            StringBuilder sql = new StringBuilder("UPDATE ")
                    .append(table)
                    .append(" SET ")
                    .append(String.join(", ", fields));

            if (condition != null) {
                sql.append(" WHERE ").append(condition);
                values.add(conditionValue);
            }

            return sql.toString();
        }

        public List<Object> getValues() {
            return values;
        }
    }

    // Helper interface for preparing statements
    @FunctionalInterface
    private interface StatementPreparer {

        void prepare(PreparedStatement stmt) throws SQLException;
    }

    // Helper method for user insert
    private int executeUserInsert(Connection conn, String sql, Customer customer) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.setString(3, customer.getAddress());
            stmt.setString(4, customer.getPhone());

            if (stmt.executeUpdate() == 0) {
                throw new SQLException("Creating user failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }
        }
    }

    public boolean addSubCustomer(int contractorId, int customerId) {
        ContractorCustomerRelations relation = new ContractorCustomerRelations();
        relation.setContractor_id(contractorId);
        relation.setCustomer_id(customerId);
        return new ContractorCustomerRelationsDAOImpl().insert(relation);
    }

    public boolean removeSubCustomer(int contractorId, int customerId) {
        String sql = "DELETE FROM contractor_customer_relations WHERE contractor_id = ? AND customer_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, contractorId);
            stmt.setInt(2, customerId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error removing subcustomer relation", e);
            throw new DataAccessException("Failed to remove subcustomer relation", e);
        }
    }

    // Helper method for executing updates
    private int executeUpdate(Connection conn, String sql, List<Object> params) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            return stmt.executeUpdate();
        }
    }

    // Validation methods
    private void validateId(Integer id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid customer ID");
        }
    }

    private void validateCustomerType(CustomerType type) {
        if (type == null) {
            throw new IllegalArgumentException("Customer type cannot be null");
        }
    }

    private void validateCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null");
        }
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        if (customer.getCUSTOMER_TYPE() == null) {
            throw new IllegalArgumentException("Customer type is required");
        }
    }
}
