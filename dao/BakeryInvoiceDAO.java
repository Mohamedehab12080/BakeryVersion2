package bakery.dao;

import bakery.base.BaseDAO;
import bakery.db.DBConnection;
import bakery.model.BakeryInvoice;
import bakery.utils.BakeryInvoiceFilter;
import bakery.utils.SQLUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Optional;

public class BakeryInvoiceDAO implements BaseDAO<BakeryInvoice, Long> {

    private static final String TABLE_NAME = "bakery_invoice";
    private static final String[] COLUMNS = {
        "id", "customer_id", "day_model_id", "total",
        "carNumber", "destination", "created_by",
        "created_date", "updated_by", "updated_date,state,invoice_day_count"
    };

    /**
     *
     * @param invoice
     * @return
     */
    @Override
    public boolean insert(BakeryInvoice invoice) {
        String sql = String.format(
                "INSERT INTO %s (customer_id, day_model_id, total, carNumber, destination, "
                + "created_by, created_date, updated_by, updated_date,invoice_day_count,written_total,driver_Id) VALUES (%s)",
                TABLE_NAME, String.join(", ", Collections.nCopies(12, "?"))
        );
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setStatementParameters(stmt, invoice, false);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                return false;
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    invoice.setId(generatedKeys.getLong(1));
                }
            }

            return true;
        } catch (SQLException e) {
            e.printStackTrace(); // <-- This shows the root cause
            throw new RuntimeException("Failed to insert invoice", e);
        }
    }

    @Override
    public boolean update(BakeryInvoice invoice) {
        String sql = String.format(
                "UPDATE %s SET customer_id=?, day_model_id=?, total=?, carNumber=?, "
                + "destination=?, updated_by=?, updated_date=?,state=?,driver_id=? WHERE id=?",
                TABLE_NAME
        );

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            setStatementParameters(stmt, invoice, true);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update invoice with id: " + invoice.getId(), e);
        }
    }

    public boolean deleteByInvoiceId(Long id) {
        String sql = String.format(
                "UPDATE %s SET is_deleted=1 WHERE id=?",
                TABLE_NAME
        );

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update invoice with id: " + id, e);
        }
    }

    public boolean updateState(boolean state, Long id) {
        String sql = String.format(
                "UPDATE %s SET state=?,updated_date=? WHERE id=?",
                TABLE_NAME
        );

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, state);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now())); // You need to convert LocalDateTime to Timestamp
            stmt.setLong(3, id);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update invoice with id: " + id, e);
        }
    }

    @Override
    public Optional<BakeryInvoice> getById(Long id) {
        String sql = String.format("SELECT * FROM %s WHERE id=?", TABLE_NAME);

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();

            return rs.next() ? Optional.of(extractFromResultSet(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get invoice with id: " + id, e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = String.format("DELETE FROM %s WHERE id=?", TABLE_NAME);

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete invoice with id: " + id, e);
        }
    }

    @Override
    public List<BakeryInvoice> getAll() {
        List<BakeryInvoice> invoices = new ArrayList<>();
        String sql = String.format("SELECT * FROM %s", TABLE_NAME);

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                invoices.add(extractFromResultSet(rs));
            }

            return invoices;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get all invoices", e);
        }
    }

    public List<BakeryInvoice> search(BakeryInvoiceFilter filter) {
        List<BakeryInvoice> invoices = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM bakery_invoice WHERE 1=1");
        List<Object> parameters = new ArrayList<>();

        // Build dynamic SQL based on provided filters
        if (filter.getId() != null) {
            sql.append(" AND id = ?");
            parameters.add(filter.getId());
        }

        if (filter.getCustomerId() != null) {

            sql.append(" AND customer_id = ?");
            parameters.add(filter.getCustomerId());
        }

        if (filter.getDayModelId() != null) {
            sql.append(" AND day_model_id = ?");
            parameters.add(filter.getDayModelId());
        }

        if (filter.getMinTotal() != null) {
            sql.append(" AND total >= ?");
            parameters.add(filter.getMinTotal());
        }

        if (filter.getMaxTotal() != null) {
            sql.append(" AND total <= ?");
            parameters.add(filter.getMaxTotal());
        }

        if (filter.getCarNumber() != null && !filter.getCarNumber().isEmpty()) {
            sql.append(" AND carNumber LIKE ?");
            parameters.add("%" + filter.getCarNumber() + "%");
        }

        if (filter.getDestination() != null && !filter.getDestination().isEmpty()) {
            sql.append(" AND destination LIKE ?");
            parameters.add("%" + filter.getDestination() + "%");
        }

        if (filter.getFromDate() != null) {
            sql.append(" AND created_date >= ?");
            parameters.add(filter.getFromDate());
        }

        if (filter.getToDate() != null) {
            sql.append(" AND created_date <= ?");
            parameters.add(filter.getToDate());
        }

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            // Set all parameters
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                invoices.add(extractFromResultSet(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to search invoices", e);
        }

        return invoices;
    }

    private void setStatementParameters(PreparedStatement stmt, BakeryInvoice invoice, boolean includeId)
            throws SQLException {
        int index = 1;

        if (!includeId) {
            stmt.setInt(index++, invoice.getCustomerId());
            stmt.setLong(index++, invoice.getDayModelId());
            stmt.setDouble(index++, invoice.getTotal());
            SQLUtils.setNullableString(stmt, index++, invoice.getCarNumber());
            SQLUtils.setNullableString(stmt, index++, invoice.getDestination());
            SQLUtils.setNullableString(stmt, index++, invoice.getCreatedBy());
            SQLUtils.setNullableTimestamp(stmt, index++, invoice.getCreatedDate());
            SQLUtils.setNullableString(stmt, index++, invoice.getUpdatedBy());
            SQLUtils.setNullableTimestamp(stmt, index++, invoice.getUpdatedDate());
            SQLUtils.setNullableString(stmt, index++, invoice.getInvoiceDayCount());
            SQLUtils.setNullableString(stmt, index++, invoice.getWritenTotal());
            SQLUtils.setNullableInt(stmt, index++, invoice.getDriverId());

        } else {
            stmt.setInt(index++, invoice.getCustomerId());
            stmt.setLong(index++, invoice.getDayModelId());
            stmt.setDouble(index++, invoice.getTotal());
            SQLUtils.setNullableString(stmt, index++, invoice.getCarNumber());
            SQLUtils.setNullableString(stmt, index++, invoice.getDestination());
            SQLUtils.setNullableString(stmt, index++, invoice.getUpdatedBy());
            SQLUtils.setNullableTimestamp(stmt, index++, invoice.getUpdatedDate());
            SQLUtils.setNullableString(stmt, index++, invoice.getInvoiceDayCount());
            SQLUtils.setNullableString(stmt, index++, invoice.getWritenTotal());
            SQLUtils.setNullableInt(stmt, index++, invoice.getDriverId());
            stmt.setLong(index, invoice.getId());
        }
    }

    private BakeryInvoice extractFromResultSet(ResultSet rs) throws SQLException {
        BakeryInvoice.Builder builder = BakeryInvoice.builder()
                .id(SQLUtils.getNullableLong(rs, "id"))
                .customerId(rs.getInt("customer_id")) // Assuming this can't be null
                .dayModelId(SQLUtils.getNullableLong(rs, "day_model_id"))
                .total(rs.getDouble("total")) // Assuming this can't be null
                .carNumber(SQLUtils.getNullableString(rs, "carNumber"))
                .destination(SQLUtils.getNullableString(rs, "destination"))
                .createdBy(SQLUtils.getNullableString(rs, "created_by"))
                .updatedBy(SQLUtils.getNullableString(rs, "updated_by"))
                .invoiceDayCount(SQLUtils.getNullableString(rs, "invoice_day_count"))
                .writenTotal(SQLUtils.getNullableString(rs, "written_total"));

        // Handle timestamp fields
        Timestamp createdDate = rs.getTimestamp("created_date");
        if (!rs.wasNull()) {
            builder.createdDate(createdDate.toLocalDateTime());
        }

        Timestamp updatedDate = rs.getTimestamp("updated_date");
        if (!rs.wasNull()) {
            builder.updatedDate(updatedDate.toLocalDateTime());
        }

        return builder.build();
    }

}
