    package bakery.model;

    import bakery.base.BaseEntity;
    import java.time.LocalDateTime;

    public class InvStatement extends BaseEntity {

        private Integer id;
        private String name;
        private double price;

        private InvStatement(Builder builder) {
            this.id = builder.id;
            this.name = builder.name;
            this.price = builder.price;

            this.createdBy = builder.createdBy;
            this.createdDate = builder.createdDate;
            this.updatedBy = builder.updatedBy;
            this.updatedDate = builder.updatedDate;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public static class Builder {

            private Integer id;
            private String name;
            private double price;

            private String createdBy;
            private LocalDateTime createdDate;
            private String updatedBy;
            private LocalDateTime updatedDate;

            public Builder id(Integer id) {
                this.id = id;
                return this;
            }

            public Builder name(String name) {
                this.name = name;
                return this;
            }

            public Builder price(double price) {
                this.price = price;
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

            public InvStatement build() {
                return new InvStatement(this);
            }
        }

    @Override
    public String toString() {
        return name;
    }
        
    }
