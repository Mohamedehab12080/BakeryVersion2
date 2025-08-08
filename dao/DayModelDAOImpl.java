package bakery.dao;

import bakery.dao.interfaces.DayModelDAOInterface;
import bakery.db.DBConnection;
import bakery.model.DayModel;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DayModelDAOImpl implements DayModelDAOInterface {

    @Override
    public boolean insert(DayModel entity) {
        String sql = "INSERT INTO day_model (date, billCount, day_flag) VALUES (?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(entity.getDate()));
            ps.setLong(2, entity.getBillCount());
            ps.setBoolean(3, entity.isDayFlag());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Long> findDayModelIdsBetweenDates(LocalDate fromDate, LocalDate toDate) {
        List<Long> ids = new ArrayList<>();
        String sql = "SELECT id FROM day_model WHERE date >= ? AND date <= ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, java.sql.Date.valueOf(fromDate));
            stmt.setDate(2, java.sql.Date.valueOf(toDate));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ids.add(rs.getLong("id"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return ids;
    }

    @Override
    public boolean updateBillCount(Long id, Long billCount) {
        String sql = "UPDATE day_model SET billCount=? where id=?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, billCount);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(DayModel entity) {
        StringBuilder sql = new StringBuilder("UPDATE day_model SET ");
        List<Object> params = new ArrayList<>();

        if (entity.getDate() != null) {
            sql.append("date=?, ");
            params.add(Date.valueOf(entity.getDate()));
        }
        if (entity.getBillCount() != null) {
            sql.append("billCount=?, ");
            params.add(entity.getBillCount());
        }
        // dayFlag is primitive boolean → always present
        sql.append("day_flag=? ");
        params.add(entity.isDayFlag());

        sql.append("WHERE id=?");
        params.add(entity.getId());

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        if (id == null) {
            System.out.println("Delete failed: ID is null");
            return false;
        }
        String sql = "DELETE FROM day_model WHERE id=?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Optional<DayModel> getById(Long id) {
        String sql = "SELECT * FROM day_model WHERE id=?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToDayModel(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<DayModel> getAll() {
        List<DayModel> list = new ArrayList<>();
        String sql = "SELECT * FROM day_model";
        try (Connection connection = DBConnection.getConnection();
                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToDayModel(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public DayModel findByDate(LocalDate date) {
        String sql = "SELECT * FROM day_model WHERE date=?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToDayModel(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public DayModel findOpenedDay() {
        String sql = "SELECT * FROM day_model WHERE day_flag=true";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return mapResultSetToDayModel(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public DayModel getLastRow() {
        String sql = "SELECT * FROM day_model ORDER BY id DESC LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return mapResultSetToDayModel(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private DayModel mapResultSetToDayModel(ResultSet rs) throws SQLException {
        return new DayModel.Builder()
                .id(rs.getLong("id"))
                .date(rs.getDate("date").toLocalDate())
                .billCount(rs.getLong("billCount"))
                .dayFlag(rs.getBoolean("day_flag"))
                .build();
    }
}
