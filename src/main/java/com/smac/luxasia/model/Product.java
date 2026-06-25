package com.smac.luxasia.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.smac.luxasia.utils.EntityAudit;

import javax.persistence.*;
import java.util.Date;

@Entity
public class Product extends EntityAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int productId;
    private String productName;
    private double warrantyMonths;
    private String brand;
    private String brandName;

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getWarrantyMonths() {
        return warrantyMonths;
    }

    public void setWarrantyMonths(double warrantyMonths) {
        this.warrantyMonths = warrantyMonths;
    }
}
