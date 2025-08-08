
    package bakery.dao.interfaces;

    import bakery.base.BaseDAO;
    import bakery.model.DayModel;
    import java.time.LocalDate;
import java.util.List;


    public interface DayModelDAOInterface extends BaseDAO<DayModel,Long>{

        DayModel findByDate(LocalDate date);
        DayModel getLastRow();
        DayModel findOpenedDay() ;
        boolean updateBillCount(Long id ,Long billCount);
        List<Long> findDayModelIdsBetweenDates(LocalDate fromDate, LocalDate toDate);
    }
