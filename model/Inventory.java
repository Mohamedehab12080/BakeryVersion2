package bakery.model;

import bakery.base.BaseEntity;
import java.time.LocalDateTime;

public class Inventory extends BaseEntity {

    private Integer id;
    private Integer productId;
    private String name;
    private Double productQuantity;

    public void setId(Integer id) {
        this.id = id;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setProductQuantity(Double productQuantity) {
        this.productQuantity = productQuantity;
    }

    
    // Private constructor to enforce use of the builder
    private Inventory(Builder builder) {
        this.id = builder.id;
        this.productId = builder.productId;
        this.name = builder.name;
        this.productQuantity = builder.productQuantity;

        this.createdBy=builder.createdBy;
        this.createdDate=builder.createdDate;
        this.updatedBy=builder.updatedBy;
        this.updatedDate=builder.updatedDate;
    }

    // Getters
    public Integer getId() {
        return id;
    }

    public Integer getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public Double getProductQuantity() {
        return productQuantity;
    }

    // Static inner Builder class
    public static class Builder {
        private Integer id;
        private Integer productId;
        private String name;
        private Double productQuantity;
        private String createdBy;
        private LocalDateTime createdDate;
        private String updatedBy;
        private LocalDateTime updatedDate;

        public Builder id(Integer id) {
            this.id = id;
            return this;
        }

        public Builder productId(Integer productId) {
            this.productId = productId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder productQuantity(Double productQuantity) {
            this.productQuantity = productQuantity;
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

        public Inventory build() {
            return new Inventory(this);
        }
    }
}
