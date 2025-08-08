/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bakery.dao;

import bakery.base.BaseDAO;
import bakery.db.DBConnection;
import bakery.model.ContractorCar;
    import java.sql.*;
import java.util.*;

public class ContractorCarDao implements BaseDAO<ContractorCar,Integer>  {

    @Override
    public boolean insert(ContractorCar car) {
        String sql = "INSERT INTO ContractorCar (contractor_id, carNumber) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, car.getContractorId());
            ps.setString(2, car.getCarNumber());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean update(ContractorCar car) {
        String sql = "UPDATE ContractorCar SET contractor_id = ?, carNumber = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, car.getContractorId());
            ps.setString(2, car.getCarNumber());
            ps.setInt(3, car.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM ContractorCar WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

  

    
    @Override
    public List<ContractorCar> getAll() {
        List<ContractorCar> returned=new ArrayList<>();
        String sql = "SELECT * FROM ContractorCar";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
               returned.add(new ContractorCar(
                    rs.getInt("id"),
                    rs.getInt("contractor_id"),
                    rs.getString("carNumber")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    
    public List<ContractorCar> findByContractorId(int contractorId) {
        String sql = "SELECT * FROM ContractorCar WHERE contractor_id = ?";
        List<ContractorCar> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contractorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new ContractorCar(
                    rs.getInt("id"),
                    rs.getInt("contractor_id"),
                    rs.getString("carNumber")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<ContractorCar> findByCarNumber(String carNumber) {
        String sql = "SELECT * FROM ContractorCar WHERE carNumber LIKE ?";
        List<ContractorCar> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + carNumber + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new ContractorCar(
                    rs.getInt("id"),
                    rs.getInt("contractor_id"),
                    rs.getString("carNumber")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

  /**
     *
     * @param id
     * @return
     */
    @Override
    public Optional<ContractorCar> getById (Integer id) {
        String sql = "SELECT * FROM ContractorCar WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(new ContractorCar(
                    rs.getInt("id"),
                    rs.getInt("contractor_id"),
                    rs.getString("carNumber")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


}
