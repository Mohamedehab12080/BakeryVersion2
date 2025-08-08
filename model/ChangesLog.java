
package bakery.model;

import bakery.base.BaseEntity;
import java.time.LocalDateTime;

public class ChangesLog extends BaseEntity {
    private int id;
    private String name;
    private double prevValue;
    private double updatedValue;

    // Private constructor
    private ChangesLog(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.prevValue = builder.prevValue;
        this.updatedValue = builder.updatedValue;

        this.createdBy = builder.createdBy;
        this.createdDate = builder.createdDate;
        this.updatedBy = builder.updatedBy;
        this.updatedDate = builder.updatedDate;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrevValue() {
        return prevValue;
    }

    public double getUpdatedValue() {
        return updatedValue;
    }

    // Builder class
    public static class Builder {
        private int id;
        private String name;
        private double prevValue;
        private double updatedValue;
        private String createdBy;
        private LocalDateTime createdDate;
        private String updatedBy;
        private LocalDateTime updatedDate;

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder prevValue(double prevValue) {
            this.prevValue = prevValue;
            return this;
        }

        public Builder updatedValue(double updatedValue) {
            this.updatedValue = updatedValue;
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

        public ChangesLog build() {
            return new ChangesLog(this);
        }
    }
}
