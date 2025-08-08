package bakery.service;

import bakery.dao.CustomerDAOImpl;
import bakery.dao.interfaces.CustomerDAO;
import bakery.model.Customer;
import bakery.model.Customer.CustomerType;
import bakery.service.interfaces.CustomerServiceInterface;
import bakery.utils.exceptions.BusinessException;
import bakery.utils.exceptions.DataAccessException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class CustomerServiceImpl implements CustomerServiceInterface {
    
    private final CustomerDAO customerDAO;
    
    // Constructor with dependency injection
    public CustomerServiceImpl() {
        this.customerDAO = new CustomerDAOImpl();
    }
    
    // Alternative constructor for testing
    public CustomerServiceImpl(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    @Override
    public List<Customer> findByType(Customer.CustomerType type) throws BusinessException, Exception {
        validateCustomerType(type);
        try {
            return customerDAO.findByType(type);
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to find customers by type: " + type, e);
        }
    }

    @Override
    public boolean save(Customer entity) throws BusinessException {
        validateCustomer(entity);
        try {
            if (entity.getId() != null && customerDAO.getById(entity.getId()).isPresent()) {
                return customerDAO.update(entity);
            }
            return customerDAO.insert(entity);
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to save customer", e);
        }
    }

    @Override
    public boolean update(Customer entity) throws BusinessException {
        validateCustomer(entity);
        validateCustomerExists(entity.getId());
        try {
            return customerDAO.update(entity);
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to update customer with ID: " + entity.getId(), e);
        }
    }

    @Override
    public boolean delete(Integer id) throws BusinessException {
        validateCustomerId(id);
        validateCustomerExists(id);
        try {
            return customerDAO.delete(id);
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to delete customer with ID: " + id, e);
        }
    }

    @Override
    public Optional<Customer> findById(Integer id) throws BusinessException {
        validateCustomerId(id);
        try {
            return customerDAO.getById(id);
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to find customer with ID: " + id, e);
        }
    }

    @Override
    public List<Customer> findAll() throws BusinessException {
        try {
            return customerDAO.getAll();
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to retrieve all customers", e);
        }
    }

    @Override
    public List<Customer> findContractors() throws BusinessException {
        try {
            return customerDAO.findContractors();
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to retrieve contractors", e);
        }
    }

    @Override
    public List<Customer> findSubCustomers(int contractorId) throws BusinessException {
        validateCustomerId(contractorId);
        validateCustomerIsContractor(contractorId);
        try {
            return customerDAO.findSubCustomers(contractorId);
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to retrieve sub-customers for contractor ID: " + contractorId, e);
        }
    }

    @Override
    public Customer findByPhone(String phone) throws BusinessException {
        validatePhoneNumber(phone);
        try {
            Customer customer = customerDAO.findByPhone(phone.trim());
            if (customer == null) {
                throw new BusinessException("No customer found with phone: " + phone);
            }
            return customer;
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to find customer by phone: " + phone, e);
        }
    }

    @Override
    public List<Customer> findAllSubCustomers() throws BusinessException {
        try {
            return customerDAO.findAllSubCustomers();
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to retrieve all sub-customers", e);
        }
    }

    @Override
    public List<Customer> findByContractorCarNumber(String contractorCarNumber) throws BusinessException {
        validateCarNumber(contractorCarNumber);
        try {
            List<Customer> customers = customerDAO.findByContractorCarNumber(contractorCarNumber.trim());
            if (customers.isEmpty()) {
                throw new BusinessException("No customers found with contractor car number: " + contractorCarNumber);
            }
            return customers;
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to find customers by contractor car number: " + contractorCarNumber, e);
        }
    }

    @Override
    public boolean deleteByContractorId(int contractorId) throws BusinessException {
        validateCustomerId(contractorId);
        validateCustomerIsContractor(contractorId);
        try {
            return customerDAO.deleteByContractorId(contractorId);
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to delete contractor with ID: " + contractorId, e);
        }
    }

    @Override
    public boolean restoreCustomer(Integer id) throws BusinessException {
        validateCustomerId(id);
        try {
            return customerDAO.restore(id);
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to restore customer with ID: " + id, e);
        }
    }

    @Override
    public List<Customer> findDeletedCustomers() throws BusinessException {
        try {
            return customerDAO.findDeletedCustomers();
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to retrieve deleted customers", e);
        }
    }

    @Override
    public Customer getByName(String name) throws BusinessException {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException("Customer name cannot be empty");
        }
        try {
            Customer customer = customerDAO.getByName(name.trim());
            if (customer == null) {
                throw new BusinessException("No customer found with name: " + name);
            }
            return customer;
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to find customer by name: " + name, e);
        }
    }

    // Business logic methods
    public double calculateTotalDebtByContractor(int contractorId) throws BusinessException {
        List<Customer> subCustomers = findSubCustomers(contractorId);
        return subCustomers.stream()
                .mapToDouble(Customer::getRemained)
                .sum();
    }

    public List<Customer> findActiveCustomers() throws BusinessException {
        try {
            return customerDAO.getAll().stream()
                    .filter(c -> !c.isIsDeleted())
                    .collect(Collectors.toList());
        } catch (DataAccessException e) {
            throw new BusinessException("Failed to retrieve active customers", e);
        }
    }

    // Validation methods
    private void validateCustomer(Customer customer) throws BusinessException {
        if (customer == null) {
            throw new BusinessException("Customer cannot be null");
        }
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            throw new BusinessException("Customer name is required");
        }
        if (customer.getCUSTOMER_TYPE() == null) {
            throw new BusinessException("Customer type is required");
        }
        validatePhoneNumber(customer.getPhone());
    }

    private void validateCustomerId(Integer id) throws BusinessException {
        if (id == null || id <= 0) {
            throw new BusinessException("Invalid customer ID");
        }
    }

    private void validateCustomerType(CustomerType type) throws BusinessException {
        if (type == null) {
            throw new BusinessException("Customer type cannot be null");
        }
    }

    private void validatePhoneNumber(String phone) throws BusinessException {
        if (phone != null && !phone.trim().isEmpty() && !phone.matches("\\+?[0-9\\-\\s]{10,15}")) {
            throw new BusinessException("Invalid phone number format");
        }
    }

    private void validateCarNumber(String carNumber) throws BusinessException {
        if (carNumber == null || carNumber.trim().isEmpty()) {
            throw new BusinessException("Car number cannot be empty");
        }
    }

    private void validateCustomerExists(Integer id) throws BusinessException {
        try {
            if (!customerDAO.getById(id).isPresent()) {
                throw new BusinessException("Customer with ID " + id + " does not exist");
            }
        } catch (DataAccessException e) {
            throw new BusinessException("Error validating customer existence", e);
        }
    }

    private void validateCustomerIsContractor(Integer id) throws BusinessException {
        try {
            Optional<Customer> customer = customerDAO.getById(id);
            if (customer.isPresent() && !isContractor(customer.get())) {
                throw new BusinessException("Customer with ID " + id + " is not a contractor");
            }
        } catch (DataAccessException e) {
            throw new BusinessException("Error validating contractor status", e);
        }
    }

    private boolean isContractor(Customer customer) {
        return customer.getCUSTOMER_TYPE() == CustomerType.CONTRACTOR || 
               customer.getCUSTOMER_TYPE() == CustomerType.CONTRACTOR_DRIVER;
    }
}