
package bakery.service;

import bakery.base.BaseService;
import bakery.dao.BakeryInvoiceDAO;
import bakery.model.BakeryInvoice;
import bakery.utils.BakeryInvoiceFilter;
import java.util.List;
import java.util.Optional;


public class BakeryInvoiceService implements BaseService<BakeryInvoice, Long> {

    private final BakeryInvoiceDAO invoiceDAO=new BakeryInvoiceDAO();
    
    public boolean updateState(boolean state,Long id){
        return invoiceDAO.updateState(state,id);
    }
    @Override
    public boolean save(BakeryInvoice invoice) {
        return invoiceDAO.insert(invoice);
    }

    @Override
    public boolean update(BakeryInvoice invoice) {
       return invoiceDAO.update(invoice);
    }

    @Override
    public boolean delete(Long id) {
      return  invoiceDAO.delete(id);
    }

    @Override
    public Optional<BakeryInvoice> findById(Long id) {
        return invoiceDAO.getById(id);
    }

    @Override
    public List<BakeryInvoice> findAll() {
        return invoiceDAO.getAll();
    }

    public List<BakeryInvoice> searchFilter(BakeryInvoiceFilter filter) {
       return invoiceDAO.search(filter);
    }

    
    
}
