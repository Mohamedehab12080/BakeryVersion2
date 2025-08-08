package bakery.service;

import bakery.dao.ContractorCustomerRelationsDAOImpl;
import bakery.dao.CustomerDAOImpl;
import bakery.model.ContractorCustomerRelations;
import bakery.model.Customer;
import bakery.utils.exceptions.DataAccessException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ContractorCustomerService {
    
    private final ContractorCustomerRelationsDAOImpl relationsDAO;
    private final CustomerDAOImpl customerDAO;
    
    public ContractorCustomerService() {
        this.relationsDAO = new ContractorCustomerRelationsDAOImpl();
        this.customerDAO = new CustomerDAOImpl();
    }
    
    /**
     * Creates a relationship between a contractor and a customer
     * @param contractorId The ID of the contractor
     * @param customerId The ID of the customer
     * @return true if the relationship was created successfully
     * @throws InvalidOperationException if either ID is invalid or the relationship already exists
     */
    public boolean createRelationship(int contractorId, int customerId) {
        validateIds(contractorId, customerId);
        
        // Check if both entities exist
        Optional<Customer> contractor = customerDAO.getById(contractorId);
        Optional<Customer> customer = customerDAO.getById(customerId);
        
        if (!contractor.isPresent() || customer.isPresent()) {
            throw new IllegalStateException("Either contractor or customer does not exist");
        }
        
        // Verify the contractor is actually a contractor
        if (!isContractor(contractor.get())) {
            throw new IllegalStateException("The specified contractor ID does not belong to a contractor");
        }
        
        // Check if relationship already exists
        if (relationshipExists(contractorId, customerId)) {
            throw new IllegalStateException("Relationship already exists between these entities");
        }
        
        // Create and save the relationship
        ContractorCustomerRelations relation = new ContractorCustomerRelations();
        relation.setContractor_id(contractorId);
        relation.setCustomer_id(customerId);
        
        return relationsDAO.insert(relation);
    }
    
    /**
     * Deletes a relationship between a contractor and a customer
     * @param relationId The ID of the relationship to delete
     * @return true if the relationship was deleted successfully
     * @throws DataAccessException if the operation fails
     */
    public boolean deleteRelationship(int relationId) {
        return relationsDAO.delete(relationId);
    }
    
    /**
     * Finds all customers associated with a specific contractor
     * @param contractorId The ID of the contractor
     * @return List of customers associated with the contractor
     * @throws DataAccessException if the operation fails
     */
    public List<Customer> findCustomersByContractor(int contractorId) {
        List<ContractorCustomerRelations> relations = relationsDAO.findByContractorId(contractorId);
        return relations.stream()
                .map(relation -> customerDAO.getById(relation.getCustomer_id()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }
    
    /**
     * Finds all contractors associated with a specific customer
     * @param customerId The ID of the customer
     * @return List of contractors associated with the customer
     * @throws DataAccessException if the operation fails
     */
    public List<Customer> findContractorsByCustomer(int customerId) {
        List<ContractorCustomerRelations> allRelations = relationsDAO.getAll();
        return allRelations.stream()
                .filter(relation -> relation.getCustomer_id().equals(customerId))
                .map(relation -> customerDAO.getById(relation.getContractor_id()))
                .filter(Optional::isPresent)
                .map(Optional::get)
               .collect(Collectors.toList());
    }
    
    /**
     * Checks if a relationship exists between a contractor and customer
     * @param contractorId The ID of the contractor
     * @param customerId The ID of the customer
     * @return true if a relationship exists
     */
    public boolean relationshipExists(int contractorId, int customerId) {
        List<ContractorCustomerRelations> relations = relationsDAO.findByContractorId(contractorId);
        return relations.stream()
                .anyMatch(relation -> relation.getCustomer_id().equals(customerId));
    }
    
    /**
     * Validates that the IDs are positive and not equal to each other
     * @param contractorId The contractor ID
     * @param customerId The customer ID
     * @throws InvalidOperationException if validation fails
     */
    private void validateIds(int contractorId, int customerId) {
        if (contractorId <= 0 || customerId <= 0) {
            throw new IllegalStateException("IDs must be positive integers");
        }
        
        if (contractorId == customerId) {
            throw new IllegalStateException("Contractor and customer cannot be the same entity");
        }
    }
    
    /**
     * Checks if a customer is a contractor type
     * @param customer The customer to check
     * @return true if the customer is a contractor type
     */
    private boolean isContractor(Customer customer) {
        return customer.getCUSTOMER_TYPE() == Customer.CustomerType.CONTRACTOR || 
               customer.getCUSTOMER_TYPE() == Customer.CustomerType.CONTRACTOR_DRIVER;
    }
}