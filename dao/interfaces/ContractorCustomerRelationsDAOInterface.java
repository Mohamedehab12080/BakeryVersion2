package bakery.dao.interfaces;

import bakery.base.BaseDAO;
import bakery.model.ContractorCustomerRelations;
import bakery.model.Customer;
import java.util.List;

public interface ContractorCustomerRelationsDAOInterface extends BaseDAO<ContractorCustomerRelations, Integer> {

    List<ContractorCustomerRelations> findByContractorId(Integer contractorId);

    List<Customer> findContractorsByBakeryId(Integer bakeryId);

    List<Integer> findContractorIdsByCustomerId(Integer customerId);

    boolean deleteByContractorAndCustomerId(Integer customerId, Integer contractorId);
}
