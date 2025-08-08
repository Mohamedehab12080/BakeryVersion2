
package bakery.dao.interfaces;

import bakery.base.BaseDAO;
import bakery.model.InvStatement;
import java.util.List;


public interface InvStatementDAOInterface extends BaseDAO<InvStatement, Integer>{
    
    List<InvStatement> searchByName(String name);
}
