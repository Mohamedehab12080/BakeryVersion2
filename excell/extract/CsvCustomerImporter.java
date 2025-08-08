package bakery.excell.extract;

import bakery.model.Customer;
import bakery.model.Customer.CustomerType;
import bakery.service.CustomerServiceImpl;

import java.io.BufferedReader;
import java.io.FileReader;

public class CsvCustomerImporter {

    private final CustomerServiceImpl customerService;

    public CsvCustomerImporter(CustomerServiceImpl customerService) {
        this.customerService = customerService;
    }

    public void importFromCsv(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                String[] fields = line.split(",", -1); // Handle empty fields
                String name = fields[0].trim();
                String address = fields[1].trim();
                String typeStr = fields[2].trim();
                int contractorId = Integer.parseInt(fields[3].trim());

                CustomerType customerType = CustomerType.valueOf(typeStr.toUpperCase());

                Customer customer = new Customer.Builder()
                        .name(name)
                        .address(address)
                        .customerType(customerType)
                        .remained(0.0)
                        .build();

                boolean success = customerService.save(customer);
                System.out.println("Inserted: " + name + " -> " + (success ? "Success" : "Failed"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        CustomerServiceImpl customerService = new CustomerServiceImpl(); // your implementation
        CsvCustomerImporter importer = new CsvCustomerImporter(customerService);
        importer.importFromCsv("C:\\Users\\moeha\\Downloads\\Customers.csv"); // adjust path
    }
}
