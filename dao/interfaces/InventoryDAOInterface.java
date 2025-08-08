/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bakery.dao.interfaces;

import bakery.base.BaseDAO;
import bakery.model.Inventory;
import java.util.List;

/**
 *
 * @author BOBO
 */
public interface InventoryDAOInterface extends BaseDAO<Inventory,Integer>{
     List<Inventory> getByStatementId(Integer statementId);
     List<Inventory> searchByName(String name);
}
