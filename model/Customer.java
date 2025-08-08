package bakery.model;

import java.util.List;

public class Customer extends User {

    private Double remained;
    private CustomerType CUSTOMER_TYPE;
    private String carNumber;
    private boolean isDeleted;
    private List<Integer> contractorIds;

    public List<Integer> getContractorIds() {
        return contractorIds;
    }

    public void setContractorIds(List<Integer> contractorIds) {
        this.contractorIds = contractorIds;
    }

  
    public boolean isIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(boolean isDeleted) {
        this.isDeleted = isDeleted;
    }

  

    public String getCarNumber() {
        return carNumber;
    }

    public void setCarNumber(String carNumber) {
        this.carNumber = carNumber;
    }

    private Customer(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.email = builder.email;
        this.phone = builder.phone;
        this.address = builder.address;
        this.remained = builder.remained;
        this.CUSTOMER_TYPE = builder.CUSTOMER_TYPE;
        this.carNumber = builder.carNumber;
        this.isDeleted = builder.isDeleted;
        this.contractorIds=builder.contractorIds;
    }

    public static class Builder {

        private int id;
        private String name;
        private String email;
        private String phone;
        private String address;
        private String carNumber;
        private Double remained;
        private CustomerType CUSTOMER_TYPE;
        private boolean isDeleted;
        private List<Integer> contractorIds;
        
        public Builder contractorIds(List<Integer> contractorIds) {
            this.contractorIds = contractorIds;
            return this;
        }  
        
        public Builder isDeleted(boolean isDeleted) {
            this.isDeleted = isDeleted;
            return this;
        }

        public Builder carNumber(String carNumber) {
            this.carNumber = carNumber;
            return this;
        }

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder remained(Double remained) {
            this.remained = remained;
            return this;
        }

        public Builder customerType(CustomerType CUSTOMER_TYPE) {
            this.CUSTOMER_TYPE = CUSTOMER_TYPE;
            return this;
        }

        public Customer build() {
            return new Customer(this);
        }
    }

    public Double getRemained() {
        return remained;
    }

    public void setRemained(double remained) {
        this.remained = remained;
    }

    public CustomerType getCUSTOMER_TYPE() {
        return CUSTOMER_TYPE;
    }

    public void setCUSTOMER_TYPE(CustomerType CUSTOMER_TYPE) {
        this.CUSTOMER_TYPE = CUSTOMER_TYPE;
    }

    public enum CustomerType {
        BAKERY("مخبز"),
        CONTRACTOR("متعهد"),
        CONTRACTOR_DRIVER("متعهد_سائق"),
        DRIVER("سائق");
        private final String displayName;

        CustomerType(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    @Override
    public String toString() {
        return name;
    }

}
