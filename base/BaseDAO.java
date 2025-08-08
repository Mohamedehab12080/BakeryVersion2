
package bakery.base;
import java.util.List;
import java.util.Optional;

public interface BaseDAO<T, ID> {
    boolean insert(T entity);
    boolean update(T entity);
    boolean delete(ID id);
    Optional<T> getById(ID id);
    List<T> getAll();
}

