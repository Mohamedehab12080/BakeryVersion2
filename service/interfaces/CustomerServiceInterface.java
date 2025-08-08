
package bakery.service.interfaces;

import bakery.base.BaseService;
import bakery.model.Customer;
import bakery.utils.exceptions.BusinessException;
import java.util.List;

/**
 *
 * @author BOBO
 */
public interface CustomerServiceInterface extends BaseService<Customer,Integer>{
   List<Customer> findByType(Customer.CustomerType type) throws Exception;
   List<Customer> findContractors();
   List<Customer> findSubCustomers(int contractorId);
   List<Customer> findAllSubCustomers();
    Customer findByPhone(String phone);
     List<Customer> findByContractorCarNumber(String contractorCarNumber);
     boolean deleteByContractorId(int contractorId);
     List<Customer> findDeletedCustomers();
     Customer getByName(String name);
     boolean restoreCustomer(Integer id) throws BusinessException ;
        }
