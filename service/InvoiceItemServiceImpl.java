
package bakery.service;

import bakery.service.interfaces.InvoiceItemServiceInterface;
import bakery.dao.InvoiceItemDAOImpl;
import bakery.dao.interfaces.InvoiceItemDAOInterface;
import bakery.model.InvoiceItem;
import java.util.List;
import java.util.Optional;

public class InvoiceItemServiceImpl implements InvoiceItemServiceInterface {
    
    
    private final InvoiceItemDAOInterface invoiceItemDAO=new InvoiceItemDAOImpl();


    @Override
    public boolean save(InvoiceItem entity) {
        return invoiceItemDAO.insert(entity);
    }

    @Override
    public boolean update(InvoiceItem entity) {
        return invoiceItemDAO.update(entity);
    }

    @Override
    public boolean delete(Long id) {
        return invoiceItemDAO.delete(id);
    }

    @Override
    public Optional<InvoiceItem> findById(Long id) {
        return invoiceItemDAO.getById(id);
    }

    @Override
    public List<InvoiceItem> findAll() {
        return invoiceItemDAO.getAll();
    }

    @Override
    public List<InvoiceItem> findByInvoiceId(Long invoiceId) {
        return invoiceItemDAO.findByInvoiceId(invoiceId);
    }

    @Override
    public List<InvoiceItem> findByStatementId(int statementId) {
        return invoiceItemDAO.findByStatementId(statementId);
    }

    @Override
    public boolean deleteByInvoiceId(Long id) {
            return invoiceItemDAO.deleteByInvoiceId(id ); 
    }
}
