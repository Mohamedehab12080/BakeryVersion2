
package bakery.dao.Joins;

import bakery.model.InvoiceReportRow;
import java.util.List;

/**
 *
 * @author BOBO
 */
public class BakeryInvoiceJoinsResponse {
    
    private List<Object[]> tableItems;
    private List <InvoiceReportRow> listItems;

    public BakeryInvoiceJoinsResponse(){}

    public BakeryInvoiceJoinsResponse(List<Object[]> tableItems, List<InvoiceReportRow> listItems) {
        this.tableItems = tableItems;
        this.listItems = listItems;
    }
    
    public List<Object[]> getTableItems() {
        return tableItems;
    }

    public void setTableItems(List<Object[]> tableItems) {
        this.tableItems = tableItems;
    }

    public List<InvoiceReportRow> getListItems() {
        return listItems;
    }

    public void setListItems(List<InvoiceReportRow> listItems) {
        this.listItems = listItems;
    }
    
    
    
}
