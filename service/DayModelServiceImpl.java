package bakery.service;

import bakery.dao.DayModelDAOImpl;
import bakery.dao.interfaces.DayModelDAOInterface;
import bakery.model.DayModel;
import bakery.service.interfaces.DayModelServiceInterface;
import bakery.utils.exceptions.DataAccessException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DayModelServiceImpl implements DayModelServiceInterface {

    private static final Logger LOGGER = Logger.getLogger(DayModelServiceImpl.class.getName());

    // Direct instantiation instead of constructor injection
    private final DayModelDAOInterface dao = new DayModelDAOImpl();

    @Override
    public DayModel findByDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        try {
            return dao.findByDate(date);
        } catch (DataAccessException e) {
            LOGGER.log(Level.SEVERE, "Error finding DayModel by date: " + date, e);
            throw e;
        }
    }

    @Override
    public boolean save(DayModel entity) {
        validateDayModel(entity);
        try {
            return dao.insert(entity);
        } catch (DataAccessException e) {
            LOGGER.log(Level.SEVERE, "Error saving DayModel: " + entity, e);
            throw e;
        }
    }

    @Override
    public boolean update(DayModel entity) {
        if (entity.getId() == null) {
            throw new IllegalArgumentException("ID is required for update");
        }
        validateDayModel(entity);
        try {
            return dao.update(entity);
        } catch (DataAccessException e) {
            LOGGER.log(Level.SEVERE, "Error updating DayModel with ID: " + entity.getId(), e);
            throw e;
        }
    }

    @Override
    public boolean delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        try {
            return dao.delete(id);
        } catch (DataAccessException e) {
            LOGGER.log(Level.SEVERE, "Error deleting DayModel with ID: " + id, e);
            throw e;
        }
    }

    @Override
    public Optional<DayModel> findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        try {
            return dao.getById(id);
        } catch (DataAccessException e) {
            LOGGER.log(Level.SEVERE, "Error finding DayModel by ID: " + id, e);
            throw e;
        }
    }

    @Override
    public List<DayModel> findAll() {
        try {
            return dao.getAll();
        } catch (DataAccessException e) {
            LOGGER.log(Level.SEVERE, "Error fetching all DayModels", e);
            throw e;
        }
    }

    private void validateDayModel(DayModel entity) {
        if (entity == null) {
            throw new IllegalArgumentException("DayModel cannot be null");
        }
        if (entity.getDate() == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        if (entity.getBillCount() != null && entity.getBillCount() < 0) {
            throw new IllegalArgumentException("Bill count cannot be negative");
        }
    }
    @Override
public boolean updateBillCount(Long id ,Long billCount){
    return dao.updateBillCount(id, billCount);
}
    @Override
    public DayModel getLastRow() {
      return dao.getLastRow();
    }

    @Override
    public DayModel findOpenedDay() {
        return dao.findOpenedDay();
    }
}
