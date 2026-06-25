package com.smac.luxasia.model;

import com.smac.luxasia.utils.EntityAudit;

import javax.persistence.*;

@Entity
public class SerialNumber extends EntityAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String productSerialNumber;
    private String availableOrNot;
    private double warrantyMonths;

    public double getWarrantyMonths() {
        return warrantyMonths;
    }

    public void setWarrantyMonths(double warrantyMonths) {
        this.warrantyMonths = warrantyMonths;
    }

    public String getAvailableOrNot() {
        return availableOrNot;
    }

    public void setAvailableOrNot(String availableOrNot) {
        this.availableOrNot = availableOrNot;
    }

    public String getProductSerialNumber() {
        return productSerialNumber;
    }


    public void setProductSerialNumber(String productSerialNumber) {
        this.productSerialNumber = productSerialNumber;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
