
package bakery.service;

import bakery.dao.InventoryDAOImpl;
import bakery.dao.interfaces.InventoryDAOInterface;
import bakery.model.Inventory;
import bakery.service.interfaces.InventoryServiceInterface;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author BOBO
 */
public class InventoryServiceImpl implements InventoryServiceInterface{

    private final InventoryDAOInterface inventoryDAO=new InventoryDAOImpl();
    @Override
    public List<Inventory> getByStatementId(Integer statementId) {
       return inventoryDAO.getByStatementId(statementId);
    }

    @Override
    public List<Inventory> searchByName(String name) {
        return inventoryDAO.searchByName(name);
    }

    @Override
    public boolean save(Inventory entity) {
        return inventoryDAO.insert(entity);
    }

    @Override
    public boolean update(Inventory entity) {
        return inventoryDAO.update(entity);
    }

    @Override
    public boolean delete(Integer id) {
        return inventoryDAO.delete(id);
    }

    @Override
    public Optional<Inventory> findById(Integer id) {
        return inventoryDAO.getById(id);
    }

    @Override
    public List<Inventory> findAll() {
        return inventoryDAO.getAll();
    }
    
}
