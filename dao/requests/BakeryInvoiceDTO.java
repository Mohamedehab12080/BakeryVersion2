
package bakery.dao.requests;

import bakery.base.BaseEntity;
import bakery.model.InvoiceItem;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author BOBO
 */
public class BakeryInvoiceDTO extends BaseEntity{
    private  Long id;
    private  int customerId; // done 
    private  Long dayModelId; // done 
    private  double total; // done 
    private  String carNumber; // done 
    private  String destination; // done 
    private String invoiceDayCount; // done
    private int driverId; // done
    private List<InvoiceItem> invoiceItmes=new ArrayList<>();
    
    private String writenTotal;

    public String getWritenTotal() {
        return writenTotal;
    }

    public int getDriverId() {
        return driverId;
    }

    public void setDriverId(int driverId) {
        this.driverId = driverId;
    }

    public void setWritenTotal(String writenTotal) {
        this.writenTotal = writenTotal;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void setDayModelId(Long dayModelId) {
        this.dayModelId = dayModelId;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void setCarNumber(String carNumber) {
        this.carNumber = carNumber;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getInvoiceDayCount() {
        return invoiceDayCount;
    }

    public void setInvoiceDayCount(String invoiceDayCount) {
        this.invoiceDayCount = invoiceDayCount;
    }

    public List<InvoiceItem> getInvoiceItmes() {
        return invoiceItmes;
    }

    public void setInvoiceItmes(List<InvoiceItem> invoiceItmes) {
        this.invoiceItmes = invoiceItmes;
    }
    
    
    private BakeryInvoiceDTO(Builder builder) {
        super(builder.createdBy, builder.createdDate, builder.updatedBy, builder.updatedDate);
        this.id = builder.id;
        this.customerId = builder.customerId;
        this.dayModelId = builder.dayModelId;
        this.total = builder.total;
        this.carNumber = builder.carNumber;
        this.destination = builder.destination;
        this.writenTotal=builder.writenTotal;
        this.invoiceDayCount=builder.invoiceDayCount;
        this.driverId=builder.driverId;
        this.invoiceItmes=builder.invoiceItmes;
    }

    // Getters only (immutable)
    public Long getId() { return id; }
    public int getCustomerId() { return customerId; }
    public Long getDayModelId() { return dayModelId; }
    public double getTotal() { return total; }
    public String getCarNumber() { return carNumber; }
    public String getDestination() { return destination; }
    
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private int customerId;
        private Long dayModelId;
        private double total;
        private String carNumber;
        private String destination;
        private String createdBy;
        private LocalDateTime createdDate;
        private String updatedBy;
        private LocalDateTime updatedDate;
        private String writenTotal;
        private String invoiceDayCount;
        private int driverId;
        private List<InvoiceItem> invoiceItmes=new ArrayList<>();
        
        public Builder invoiceItems(List<InvoiceItem> invItems){
            this.invoiceItmes=invItems;
            return this;
        }
        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        public Builder driverId(int driverId) {
            this.driverId = driverId;
            return this;
        }
 public Builder invoiceDayCount(String invoiceDayCount){
            this.invoiceDayCount=invoiceDayCount;
            return this;
        }
       
        public Builder writenTotal(String writenTotal){
            this.writenTotal=writenTotal;
            return this;
        }
        public Builder customerId(int customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder dayModelId(Long dayModelId) {
            this.dayModelId = dayModelId;
            return this;
        }

        public Builder total(double total) {
            this.total = total;
            return this;
        }

        public Builder carNumber(String carNumber) {
            this.carNumber = carNumber;
            return this;
        }

        public Builder destination(String destination) {
            this.destination = destination;
            return this;
        }

        public Builder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public Builder createdDate(LocalDateTime createdDate) {
            this.createdDate = createdDate;
            return this;
        }

        public Builder updatedBy(String updatedBy) {
            this.updatedBy = updatedBy;
            return this;
        }

        public Builder updatedDate(LocalDateTime updatedDate) {
            this.updatedDate = updatedDate;
            return this;
        }

        public BakeryInvoiceDTO build() {
            // Add validation here if needed
            if (customerId <= 0) {
                throw new IllegalArgumentException("Customer ID must be positive");
            }
            if (total < 0) {
                throw new IllegalArgumentException("Total cannot be negative");
            }
            
            // Set timestamps if not provided
            LocalDateTime now = LocalDateTime.now();
            if (createdDate == null) {
                createdDate = now;
            }
            if (updatedDate == null) {
                updatedDate = now;
            }
            
            return new BakeryInvoiceDTO(this);
        }
    }
}

