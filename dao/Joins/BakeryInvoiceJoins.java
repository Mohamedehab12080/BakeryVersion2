package bakery.dao.Joins;

import bakery.dao.CustomerDAOImpl;
import bakery.dao.DayModelDAOImpl;
import bakery.dao.interfaces.CustomerDAO;
import bakery.dao.interfaces.DayModelDAOInterface;
import bakery.db.DBConnection;
import bakery.model.Customer;
import bakery.model.InvoiceReportRow;
import bakery.utils.BakeryInvoiceFilter;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class BakeryInvoiceJoins {

    private static final Logger LOGGER = Logger.getLogger(BakeryInvoiceJoins.class.getName());
    private static DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm:ss a", Locale.ENGLISH);
    private static DayModelDAOInterface dayModelDAO = new DayModelDAOImpl();
    private static CustomerDAO customerDAO = new CustomerDAOImpl();

    public static BakeryInvoiceJoinsResponse bakeryInvoiceReportJoin(Long dayModelId) {
        List<Object[]> returnedObjects = new ArrayList<>();
        List<InvoiceReportRow> returnedList = new ArrayList<>();

        String sql = "SELECT "
                + "    bi.updated_date, "
                + "    bi.total, "
                + "    ii.count * 4 AS rowTotal, "
                + "    ii.count * 1.5 AS weight, "
                + "    ii.count, "
                + "    bi.destination, "
                + "    bi.carNumber, "
                + "    bi.customer_id, "
                + "    bi.driver_id, "
                + "    driver_user.name AS driverCustomerName, "
                + "    bi.invoice_day_count AS invoiceDayCount, "
                + "    bi.id AS invoice_id, "
                + "    bi.is_deleted "
                + "FROM bakery_invoice bi "
                + "JOIN invoice_item ii ON bi.id = ii.bakery_invoice_id "
                + "JOIN inv_statement ist ON ii.statement_id = ist.id "
                + "LEFT JOIN customer driver_customer ON bi.driver_id = driver_customer.id "
                + "LEFT JOIN user driver_user ON driver_customer.id = driver_user.id "
                + "WHERE bi.day_model_id = ? AND bi.is_deleted = 0 "
                + "GROUP BY bi.id";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, dayModelId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                // Get bakery customer (main customer)
                Customer bakeryCustomer = customerDAO.getById(rs.getInt("customer_id"))
                        .orElseThrow(() -> new RuntimeException("Bakery customer not found"));

                // Get driver info from the query result
                String driverName = rs.getString("driverCustomerName");

                // Get contractors through many-to-many relationship
                String contractorName = "";
                if (bakeryCustomer.getContractorIds() != null && !bakeryCustomer.getContractorIds().isEmpty()) {
                    contractorName = customerDAO.getById(bakeryCustomer.getContractorIds().get(0))
                            .map(Customer::getName)
                            .orElse("");
                }

                Object[] row = new Object[]{
                    formatter2.format(rs.getTimestamp("updated_date").toLocalDateTime()),
                    rs.getDouble("total"),
                    rs.getDouble("rowTotal"),
                    rs.getDouble("weight"),
                    rs.getInt("count"),
                    rs.getString("destination"),
                    rs.getString("carNumber"), // Using carNumber from bakery_invoice
                    driverName,
                    bakeryCustomer.getName(),
                    rs.getInt("invoiceDayCount"),
                    rs.getLong("invoice_id"),};
                returnedObjects.add(row);

                InvoiceReportRow row2 = new InvoiceReportRow.Builder()
                        .createdDate(rs.getTimestamp("updated_date").toLocalDateTime())
                        .total(rs.getDouble("total"))
                        .price(rs.getDouble("rowTotal"))
                        .weight(rs.getDouble("weight"))
                        .count(rs.getInt("count"))
                        .destination(rs.getString("destination"))
                        .carNumber(rs.getString("carNumber")) // Using carNumber from bakery_invoice
                        .contractorCustomerName(contractorName)
                        .bakeryCustomerName(bakeryCustomer.getName())
                        .driverName(driverName)
                        .invoiceDayCount(rs.getInt("invoiceDayCount"))
                        .invoiceId(rs.getLong("invoice_id"))
                        .build();
                returnedList.add(row2);
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error in bakeryInvoiceReportJoin", ex);
            throw new RuntimeException("Failed to generate invoice report", ex);
        }

        return new BakeryInvoiceJoinsResponse(returnedObjects, returnedList);
    }

    public static List<InvoiceReportRow> bakeryInvoiceReportList(Long dayModelId) {
        List<InvoiceReportRow> returnedList = new ArrayList<>();

        String sql = "SELECT "
                + "    bi.updated_date, "
                + "    bi.total, "
                + "    ii.count * 4 AS rowtotal, "
                + "    ii.count * 1.5 AS weight, "
                + "    ii.count, "
                + "    bi.destination, "
                + "    bi.carNumber, "
                + "    bi.customer_id, "
                + "    bi.driver_id, "
                + "    driver_user.name AS driverCustomerName, "
                + "    bi.invoice_day_count AS invoiceDayCount, "
                + "    bi.id "
                + "FROM bakery_invoice bi "
                + "JOIN invoice_item ii ON bi.id = ii.bakery_invoice_id "
                + "JOIN inv_statement ist ON ii.statement_id = ist.id "
                + "LEFT JOIN customer driver_customer ON bi.driver_id = driver_customer.id "
                + "LEFT JOIN user driver_user ON driver_customer.id = driver_user.id "
                + "WHERE bi.day_model_id = ? AND bi.is_deleted = 0 "
                + "GROUP BY bi.id";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, dayModelId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                // Get bakery customer (main customer)
                Customer bakeryCustomer = customerDAO.getById(rs.getInt("customer_id"))
                        .orElseThrow(() -> new RuntimeException("Bakery customer not found"));

                // Get driver info from query
                String driverName = rs.getString("driverCustomerName");

                // Get contractors through many-to-many relationship
                String contractorName = "";
                if (bakeryCustomer.getContractorIds() != null && !bakeryCustomer.getContractorIds().isEmpty()) {
                    contractorName = customerDAO.getById(bakeryCustomer.getContractorIds().get(0))
                            .map(Customer::getName)
                            .orElse("");
                }

                InvoiceReportRow row = new InvoiceReportRow.Builder()
                        .createdDate(rs.getTimestamp("updated_date").toLocalDateTime())
                        .total(rs.getDouble("total"))
                        .price(rs.getDouble("rowtotal"))
                        .weight(rs.getDouble("weight"))
                        .count(rs.getInt("count"))
                        .destination(rs.getString("destination"))
                        .carNumber(rs.getString("carNumber")) // Using carNumber from bakery_invoice
                        .contractorCustomerName(contractorName)
                        .bakeryCustomerName(bakeryCustomer.getName())
                        .driverName(driverName)
                        .invoiceDayCount(rs.getInt("invoiceDayCount"))
                        .build();
                returnedList.add(row);
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error in bakeryInvoiceReportList", ex);
            throw new RuntimeException("Failed to generate invoice list", ex);
        }
        return returnedList;
    }

    public static BakeryInvoiceJoinsResponse bakeryInvoiceReportJoinSearch(BakeryInvoiceFilter filter) {
        List<Object[]> returnedObjects = new ArrayList<>();
        List<InvoiceReportRow> returnedList = new ArrayList<>();

        StringBuilder sql = new StringBuilder("SELECT "
                + "    bi.updated_date, "
                + "    bi.total, "
                + "    ii.count * 4 AS rowtotal, "
                + "    ii.count * 1.5 AS weight, "
                + "    ii.count, "
                + "    bi.destination, "
                + "    bi.carNumber, "
                + "    bi.customer_id, "
                + "    bi.driver_id, "
                + "    driver_user.name AS driverCustomerName, "
                + "    bi.invoice_day_count AS invoiceDayCount, "
                + "    bi.id AS invoice_id, "
                + "    bi.is_deleted "
                + "FROM bakery_invoice bi "
                + "JOIN invoice_item ii ON bi.id = ii.bakery_invoice_id "
                + "JOIN inv_statement ist ON ii.statement_id = ist.id "
                + "LEFT JOIN customer driver_customer ON bi.driver_id = driver_customer.id "
                + "LEFT JOIN user driver_user ON driver_customer.id = driver_user.id "
                + "WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        // Dynamically add filters
        if (filter.getId() != null) {
            sql.append(" AND bi.id = ? ");
            params.add(filter.getId());
        }

        if (filter.getCustomerId() != null) {
            sql.append(" AND bi.customer_id = ? ");
            params.add(filter.getCustomerId());
        }

        if (filter.getDriverId() != null) {
            sql.append(" AND bi.driver_id = ? ");
            params.add(filter.getDriverId());
        }

        if (filter.getContractor_id() != null) {
            // Find all customers associated with this contractor through many-to-many relationship
            List<Customer> subCustomers = customerDAO.findSubCustomers(filter.getContractor_id());
            if (!subCustomers.isEmpty()) {
                sql.append(" AND bi.customer_id IN (")
                        .append(subCustomers.stream().map(c -> "?").collect(Collectors.joining(",")))
                        .append(") ");
                subCustomers.forEach(c -> params.add(c.getId()));
            } else {
                // If no sub customers, return empty result
                return new BakeryInvoiceJoinsResponse(returnedObjects, returnedList);
            }
        }

        if (filter.getCarNumber() != null && !filter.getCarNumber().isEmpty()) {
            sql.append(" AND bi.carNumber LIKE ? ");
            params.add("%" + filter.getCarNumber() + "%");
        }

        if (filter.getDestination() != null && !filter.getDestination().isEmpty()) {
            sql.append(" AND bi.destination LIKE ? ");
            params.add("%" + filter.getDestination() + "%");
        }

        if (!filter.getDayModelIds().isEmpty()) {
            sql.append(" AND bi.day_model_id IN (")
                    .append(filter.getDayModelIds().stream().map(id -> "?").collect(Collectors.joining(",")))
                    .append(") ");
            params.addAll(filter.getDayModelIds());
        }

        if (filter.getMinTotal() != null) {
            sql.append(" AND bi.total >= ? ");
            params.add(filter.getMinTotal());
        }

        if (filter.getMaxTotal() != null) {
            sql.append(" AND bi.total <= ? ");
            params.add(filter.getMaxTotal());
        }

        sql.append(" AND bi.is_deleted = 0 GROUP BY bi.id ");

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                // Get bakery customer (main customer)
                Customer bakeryCustomer = customerDAO.getById(rs.getInt("customer_id"))
                        .orElseThrow(() -> new RuntimeException("Bakery customer not found"));

                // Get driver info from query
                String driverName = rs.getString("driverCustomerName");

                // Get contractors through many-to-many relationship
                String contractorName = "";
                if (bakeryCustomer.getContractorIds() != null && !bakeryCustomer.getContractorIds().isEmpty()) {
                    contractorName = customerDAO.getById(bakeryCustomer.getContractorIds().get(0))
                            .map(Customer::getName)
                            .orElse("");
                }

                 Object[] row = new Object[]{
                    formatter2.format(rs.getTimestamp("updated_date").toLocalDateTime()),
                    rs.getDouble("total"),
                    rs.getDouble("rowTotal"),
                    rs.getDouble("weight"),
                    rs.getInt("count"),
                    rs.getString("destination"),
                    rs.getString("carNumber"), // Using carNumber from bakery_invoice
                    driverName,
                    bakeryCustomer.getName(),
                    rs.getInt("invoiceDayCount"),
                    rs.getLong("invoice_id"),};
                returnedObjects.add(row);

                InvoiceReportRow row2 = new InvoiceReportRow.Builder()
                        .createdDate(rs.getTimestamp("updated_date").toLocalDateTime())
                        .total(rs.getDouble("total"))
                        .price(rs.getDouble("rowtotal"))
                        .weight(rs.getDouble("weight"))
                        .count(rs.getInt("count"))
                        .destination(rs.getString("destination"))
                        .carNumber(rs.getString("carNumber")) // Using carNumber from bakery_invoice
                        .contractorCustomerName(contractorName)
                        .bakeryCustomerName(bakeryCustomer.getName())
                        .driverName(driverName)
                        .invoiceDayCount(rs.getInt("invoiceDayCount"))
                        .invoiceId(rs.getLong("invoice_id"))
                        .build();
                returnedList.add(row2);
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error in bakeryInvoiceReportJoinSearch", ex);
            throw new RuntimeException("Failed to search invoice report", ex);
        }
        return new BakeryInvoiceJoinsResponse(returnedObjects, returnedList);
    }
}
