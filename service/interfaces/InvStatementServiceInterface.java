package bakery.service.interfaces;

import bakery.base.BaseService;
import bakery.model.InvStatement;
import java.util.List;

/**
 *
 * @author BOBO
 */
public interface InvStatementServiceInterface extends BaseService<InvStatement,Integer>{
    
    List<InvStatement> searchByName(String name);
    
}
