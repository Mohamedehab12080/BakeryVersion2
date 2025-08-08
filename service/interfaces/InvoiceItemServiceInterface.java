/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bakery.service.interfaces;

import bakery.base.BaseService;
import bakery.model.InvoiceItem;
import java.util.List;

/**
 *
 * @author BOBO
 */
public interface InvoiceItemServiceInterface extends BaseService<InvoiceItem,Long>{
    List<InvoiceItem> findByInvoiceId(Long invoiceId);
    List<InvoiceItem> findByStatementId(int statementId);

    boolean deleteByInvoiceId(Long id);
}
