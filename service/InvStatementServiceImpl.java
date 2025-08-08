/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bakery.service;

import bakery.dao.InvStatementDAOImpl;
import bakery.dao.interfaces.InvStatementDAOInterface;
import bakery.model.InvStatement;
import bakery.service.interfaces.InvStatementServiceInterface;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author BOBO
 */
public class InvStatementServiceImpl implements InvStatementServiceInterface{
 
    
    private final InvStatementDAOInterface invStatementDAO=new InvStatementDAOImpl();

   

    @Override
    public boolean save(InvStatement entity) {
        return invStatementDAO.insert(entity);
    }

    @Override
    public boolean update(InvStatement entity) {
        return invStatementDAO.update(entity);
    }

    @Override
    public boolean delete(Integer id) {
        return invStatementDAO.delete(id);
    }

    @Override
    public Optional<InvStatement> findById(Integer id) {
        return invStatementDAO.getById(id);
    }

    @Override
    public List<InvStatement> findAll() {
        return invStatementDAO.getAll();
    }

    @Override
    public List<InvStatement> searchByName(String name) {
          return invStatementDAO.searchByName(name);
    }       


}
