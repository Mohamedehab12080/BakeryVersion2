package bakery.model;

public class InvoiceItem {
    
    private Long id;
    private int statementId;
    private double count;
    private double weight;
    private double rowTotal;
    private Long bakeryInvoiceId; //wait

    // Private constructor
    private InvoiceItem(Builder builder) {
        this.id = builder.id;
        this.statementId = builder.statementId;
        this.count = builder.count;
        this.weight = builder.weight;
        this.rowTotal = builder.rowTotal;
        this.bakeryInvoiceId = builder.bakeryInvoiceId;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public int getStatementId() {
        return statementId;
    }


    public double getCount() {
        return count;
    }

    public double getWeight() {
        return weight;
    }

    public double getRowTotal() {
        return rowTotal;
    }

    public Long getBakeryInvoiceId() {
        return bakeryInvoiceId;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setStatementId(int statementId) {
        this.statementId = statementId;
    }


    public void setCount(double count) {
        this.count = count;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public void setRowTotal(double rowTotal) {
        this.rowTotal = rowTotal;
    }

    public void setBakeryInvoiceId(Long bakeryInvoiceId) {
        this.bakeryInvoiceId = bakeryInvoiceId;
    }

    // Builder class
    public static class Builder {
        private Long id;
        private int statementId;
        private double count;
        private double weight;
        private double rowTotal;
        private Long bakeryInvoiceId;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder statementId(int statementId) {
            this.statementId = statementId;
            return this;
        }


        public Builder count(double count) {
            this.count = count;
            return this;
        }

        public Builder weight(double weight) {
            this.weight = weight;
            return this;
        }

        public Builder rowTotal(double rowTotal) {
            this.rowTotal = rowTotal;
            return this;
        }

        public Builder bakeryInvoiceId(Long bakeryInvoiceId) {
            this.bakeryInvoiceId = bakeryInvoiceId;
            return this;
        }

        public InvoiceItem build() {
            return new InvoiceItem(this);
        }
    }

    // Optional: Create a builder instance
    public static Builder builder() {
        return new Builder();
    }
}