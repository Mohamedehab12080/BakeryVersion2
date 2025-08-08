
package bakery.dao.interfaces;

import bakery.base.BaseDAO;
import bakery.model.InvoiceItem;
import java.util.List;


public interface InvoiceItemDAOInterface extends BaseDAO<InvoiceItem,Long>{
    
        List<InvoiceItem> findByInvoiceId(Long invoiceId);
        List<InvoiceItem> findByStatementId(int statementId);
        boolean deleteByInvoiceId(Long id);

}
