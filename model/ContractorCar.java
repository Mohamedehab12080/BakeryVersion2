/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package bakery.model;

public class ContractorCar {

    private Integer id;
    private Integer contractorId;
    private String carNumber;

    // Constructors
    public ContractorCar() {
    }

    public ContractorCar(Integer id, Integer contractorId, String carNumber) {
        this.id = id;
        this.contractorId = contractorId;
        this.carNumber = carNumber;
    }

    // Getters and setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getContractorId() {
        return contractorId;
    }

    public void setContractorId(Integer contractorId) {
        this.contractorId = contractorId;
    }

    public String getCarNumber() {
        return carNumber;
    }

    public void setCarNumber(String carNumber) {
        this.carNumber = carNumber;
    }

    @Override
    public String toString() {
        return carNumber; // Or: return this.getCarNumber();
    }
}
