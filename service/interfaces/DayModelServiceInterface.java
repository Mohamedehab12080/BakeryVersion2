
package bakery.service.interfaces;

import bakery.base.BaseService;
import bakery.model.DayModel;
import java.time.LocalDate;

public interface DayModelServiceInterface extends BaseService<DayModel, Long>{
    DayModel findByDate(LocalDate date);
        DayModel getLastRow();
        DayModel findOpenedDay() ;
        boolean updateBillCount(Long id ,Long billCount);
}
