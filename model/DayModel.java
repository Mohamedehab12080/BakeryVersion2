
package bakery.model;

import java.time.LocalDate;


public class DayModel {
     private Long id;

    private LocalDate date;
    private Long billCount;
    private boolean dayFlag;

    private DayModel(Builder builder) {
        this.id=builder.id;
        this.date=builder.date;
        this.billCount=builder.billCount;
        this.dayFlag=builder.dayFlag;
    }

    public static class Builder{
    
        private Long id;
        private LocalDate date;
        private Long billCount;
        private boolean dayFlag;
        
        public Builder id(Long id){
            this.id=id;
            return this;
        }
         public Builder date(LocalDate date){
            this.date=date;
            return this;
        }
          public Builder billCount(Long billCount){
            this.billCount=billCount;
            return this;
        }
           public Builder dayFlag(boolean dayFlag){
            this.dayFlag=dayFlag;
            return this;
        }
        public DayModel build(){
            return new DayModel(this);
        }
}
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getBillCount() {
        return billCount;
    }

    public void setBillCount(Long billCount) {
        this.billCount = billCount;
    }

    public boolean isDayFlag() {
        return dayFlag;
    }

    public void setDayFlag(boolean dayFlag) {
        this.dayFlag = dayFlag;
    }
    
    
}
