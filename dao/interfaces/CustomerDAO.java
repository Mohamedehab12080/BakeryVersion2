package bakery.dao.interfaces;

import bakery.base.BaseDAO;
import bakery.model.Customer;
import java.util.List;

public interface CustomerDAO extends BaseDAO<Customer, Integer> {

    List<Customer> findByType(Customer.CustomerType type) throws Exception;

    List<Customer> findContractors();

    List<Customer> findSubCustomers(int contractorId);

    Customer findByPhone(String phone);

    List<Customer> findAllSubCustomers();

    List<Customer> findByContractorCarNumber(String contractorCarNumber);

    boolean restore(Integer id);

    boolean deleteByContractorId(int contractorId);

    Customer getByName(String name);

    public List<Customer> findDeletedCustomers();

    List<Customer> findContractorsByBakeryId(Integer bakeryId);

    List<Integer> findContractorsIdsByCustomerId(Integer bakeryId);
}
