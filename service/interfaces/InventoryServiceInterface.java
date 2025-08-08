/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bakery.service.interfaces;

import bakery.base.BaseService;
import bakery.model.Inventory;
import java.util.List;

/**
 *
 * @author BOBO
 */
public interface InventoryServiceInterface extends BaseService<Inventory, Integer>{
     List<Inventory> getByStatementId(Integer statementId);
     List<Inventory> searchByName(String name);
}
