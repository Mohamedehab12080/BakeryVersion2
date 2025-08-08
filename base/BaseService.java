
package bakery.base;

import java.util.List;
import java.util.Optional;

public interface BaseService<T, ID> {
    boolean save(T entity);
    boolean update(T entity);
    boolean delete(ID id);
    Optional<T> findById(ID id); 
    List<T> findAll();
}