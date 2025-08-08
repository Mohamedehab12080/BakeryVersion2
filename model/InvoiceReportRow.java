package bakery.model;

import java.time.LocalDateTime;

public class InvoiceReportRow {

    private final LocalDateTime createdDate;
    private final double total;
    private final double price;
    private final double weight;
    private final int count;
    private final String destination;
    private final String contractorCustomerCarNumber;
    private final String contractorCustomerName;
    private final String bakeryCustomerName;
    private final int invoiceDayCount;
    private final Long invoiceId;
    private final boolean isDeleted;
    private final String carNumber;
    private final String driverName;

    private InvoiceReportRow(Builder builder) {
        this.createdDate = builder.createdDate;
        this.total = builder.total;
        this.price = builder.price;
        this.weight = builder.weight;
        this.count = builder.count;
        this.destination = builder.destination;
        this.contractorCustomerCarNumber = builder.contractorCustomerCarNumber;
        this.contractorCustomerName = builder.contractorCustomerName;
        this.bakeryCustomerName = builder.bakeryCustomerName;
        this.invoiceDayCount = builder.invoiceDayCount;
        this.invoiceId = builder.invoiceId;
        this.isDeleted = builder.isDeleted;
        this.carNumber = builder.carNumber;
        this.driverName = builder.driverName;
    }

    public String getCarNumber() {
        return carNumber;
    }

    // Getters
    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public double getTotal() {
        return total;
    }

    public double getPrice() {
        return price;
    }

    public double getWeight() {
        return weight;
    }

    public int getCount() {
        return count;
    }

    public String getDestination() {
        return destination;
    }

    public String getContractorCustomerCarNumber() {
        return contractorCustomerCarNumber;
    }

    public String getContractorCustomerName() {
        return contractorCustomerName;
    }

    public String getBakeryCustomerName() {
        return bakeryCustomerName;
    }

    public int getInvoiceDayCount() {
        return invoiceDayCount;
    }

    public boolean isIsDeleted() {
        return isDeleted;
    }

    public Long getInvoiceId() {
        return invoiceId;
    }

    public String getDriverName() {
        return driverName;
    }

    // Builder class
    public static class Builder {

        private LocalDateTime createdDate;
        private double total;
        private double price;
        private double weight;
        private int count;
        private String destination;
        private String contractorCustomerCarNumber;
        private String contractorCustomerName;
        private String bakeryCustomerName;
        private int invoiceDayCount;
        private Long invoiceId;
        private boolean isDeleted;
        private String carNumber;
        private String driverName;

        public Builder driverName(String driverName) {
            this.driverName = driverName;
            return this;
        }

        public Builder carNumber(String carNumber) {
            this.carNumber = carNumber;
            return this;
        }

        public Builder isDeleted(boolean isDeleted) {
            this.isDeleted = isDeleted;
            return this;
        }

        public Builder invoiceId(Long invoiceId) {
            this.invoiceId = invoiceId;
            return this;
        }

        public Builder createdDate(LocalDateTime createdDate) {
            this.createdDate = createdDate;
            return this;
        }

        public Builder total(double total) {
            this.total = total;
            return this;
        }

        public Builder price(double price) {
            this.price = price;
            return this;
        }

        public Builder weight(double weight) {
            this.weight = weight;
            return this;
        }

        public Builder count(int count) {
            this.count = count;
            return this;
        }

        public Builder destination(String destination) {
            this.destination = destination;
            return this;
        }

        public Builder contractorCustomerCarNumber(String contractorCustomerCarNumber) {
            this.contractorCustomerCarNumber = contractorCustomerCarNumber;
            return this;
        }

        public Builder contractorCustomerName(String contractorCustomerName) {
            this.contractorCustomerName = contractorCustomerName;
            return this;
        }

        public Builder bakeryCustomerName(String bakeryCustomerName) {
            this.bakeryCustomerName = bakeryCustomerName;
            return this;
        }

        public Builder invoiceDayCount(int invoiceDayCount) {
            this.invoiceDayCount = invoiceDayCount;
            return this;
        }

        public InvoiceReportRow build() {
            return new InvoiceReportRow(this);
        }
    }
}
