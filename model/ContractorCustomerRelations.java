
package bakery.model;

public class ContractorCustomerRelations {
    
    private Integer id;
    private Integer contractor_id;
    private Integer customer_id;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getContractor_id() {
        return contractor_id;
    }

    public void setContractor_id(Integer contractor_id) {
        this.contractor_id = contractor_id;
    }

    public Integer getCustomer_id() {
        return customer_id;
    }

    public void setCustomer_id(Integer customer_id) {
        this.customer_id = customer_id;
    }
    
}
