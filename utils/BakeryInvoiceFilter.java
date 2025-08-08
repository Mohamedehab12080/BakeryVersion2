package bakery.utils;

import java.time.LocalDate;
import java.util.List;

public class BakeryInvoiceFilter {

    private Long id;
    private Integer customerId;
    private Integer contractor_id;
    private Integer driverId;
    private Long dayModelId;
    private Double minTotal;
    private Double maxTotal;
    private String carNumber;
    private String destination;
    private LocalDate fromDate;
    private LocalDate toDate;
    private List<Long> dayModelIds;

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    
    public List<Long> getDayModelIds() {
        return dayModelIds;
    }

    public void setDayModelIds(List<Long> dayModelIds) {
        this.dayModelIds = dayModelIds;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public void setDayModelId(Long dayModelId) {
        this.dayModelId = dayModelId;
    }

    public void setMinTotal(Double minTotal) {
        this.minTotal = minTotal;
    }

    public void setMaxTotal(Double maxTotal) {
        this.maxTotal = maxTotal;
    }

    public void setCarNumber(String carNumber) {
        this.carNumber = carNumber;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }

    public Integer getContractor_id() {
        return contractor_id;
    }

    public void setContractor_id(Integer contractor_id) {
        this.contractor_id = contractor_id;
    }

    // Builder pattern for the filter
    public static class Builder {

        private final BakeryInvoiceFilter filter = new BakeryInvoiceFilter();

        public Builder dayModelIds(List<Long> dayModelIds) {
            filter.dayModelIds = dayModelIds;
            return this;
        }

        public Builder contractor_id(Integer contractor_id) {
            filter.contractor_id = contractor_id;
            return this;
        }

        public Builder id(Long id) {
            filter.id = id;
            return this;
        }

        public Builder customerId(Integer customerId) {
            filter.customerId = customerId;
            return this;
        }

        public Builder dayModelId(Long dayModelId) {
            filter.dayModelId = dayModelId;
            return this;
        }

        public Builder minTotal(Double minTotal) {
            filter.minTotal = minTotal;
            return this;
        }

        public Builder maxTotal(Double maxTotal) {
            filter.maxTotal = maxTotal;
            return this;
        }

        public Builder carNumber(String carNumber) {
            filter.carNumber = carNumber;
            return this;
        }

        public Builder destination(String destination) {
            filter.destination = destination;
            return this;
        }

        public Builder fromDate(LocalDate fromDate) {
            filter.fromDate = fromDate;
            return this;
        }

        public Builder toDate(LocalDate toDate) {
            filter.toDate = toDate;
            return this;
        }
        
           public Builder driverId(Integer driverId) {
            filter.driverId = driverId;
            return this;
        }


        public BakeryInvoiceFilter build() {
            return filter;
        }
    }

    // Getters
    public Long getId() {
        return id;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public Long getDayModelId() {
        return dayModelId;
    }

    public Double getMinTotal() {
        return minTotal;
    }

    public Double getMaxTotal() {
        return maxTotal;
    }

    public String getCarNumber() {
        return carNumber;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }
}
