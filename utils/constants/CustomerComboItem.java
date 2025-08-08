package bakery.utils.constants;

import bakery.model.Customer;

public class CustomerComboItem {

    private final int id;
    private final String displayName;
    private final Customer.CustomerType type;
    private final String carNumber;
    private final double remained;
    private final String address;
    
    public CustomerComboItem(int id, String displayName, Customer.CustomerType type, String carNumber) {
        this.id = id;
        this.displayName = displayName;
        this.type = type;
        this.carNumber = carNumber;
        this.remained = 0.0;
        this.address="";
    }

    public CustomerComboItem(int id, String displayName, Customer.CustomerType type) {
        this.id = id;
        this.displayName = displayName;
        this.type = type;
        this.carNumber = "";
        this.remained = 0.0;
        this.address="";
    }

    public CustomerComboItem(int id, String displayName, Customer.CustomerType type, String address ,double remained) {
        this.id = id;
        this.displayName = displayName;
        this.type = type;
        this.carNumber = "";
        this.remained = remained;
        this.address=address;
    }

    public String getAddress() {
        return address;
    }


    public double getRemained() {
        return remained;
    }

    public String getCarNumber() {
        return carNumber;
    }

    public int getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Customer.CustomerType getType() {
        return type;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
