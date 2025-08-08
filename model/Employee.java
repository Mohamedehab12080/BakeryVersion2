
package bakery.model;

public class Employee extends User{
    
    private String password;
    private double salary;
    private EmployeeType EMPLOYEE_TYPE;

    public EmployeeType getEMPLOYEE_TYPE() {
        return EMPLOYEE_TYPE;
    }

    public void setEMPLOYEE_TYPE(EmployeeType EMPLOYEE_TYPE) {
        this.EMPLOYEE_TYPE = EMPLOYEE_TYPE;
    }
    
    private Employee(Builder builder) {
        this.id=builder.id;
        this.name=builder.name;
        this.email=builder.email;
        this.phone=builder.phone;
        this.address=builder.address;
        
        this.password=builder.password;
        this.salary=builder.salary; 
        this.EMPLOYEE_TYPE=builder.EMPLOYEE_TYPE;
    }

     public static class Builder{
        private int id;
        private String name;
        private String email;
        private String phone;
        private String address;
        private String password;
        private double salary;
        private EmployeeType EMPLOYEE_TYPE;
        
        public Builder EMPLOYEE_TYPE(EmployeeType EMPLOYEE_TYPE){
            this.EMPLOYEE_TYPE=EMPLOYEE_TYPE;
            return this;
        }
        public Builder id(int id){
            this.id=id;
            return this;
        }
         public Builder name(String name){
            this.name=name;
            return this;
        }
          public Builder email(String email){
            this.email=email;
            return this;
        }
           public Builder phone(String phone){
            this.phone=phone;
            return this;
        }
            public Builder address(String address){
            this.address=address;
            return this;
        }
            public Builder salary(double salary){
            this.salary=salary;
            return this;
        }
         
           public Employee build(){
               return new Employee(this);
           }
    }
   
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }
    
    public enum EmployeeType{
        SYSTEM_ADMIN,
        SYSTEM_USER,
        OTHER
    }
}
