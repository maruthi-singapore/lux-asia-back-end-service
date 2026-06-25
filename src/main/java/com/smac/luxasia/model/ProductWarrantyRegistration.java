package com.smac.luxasia.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.smac.luxasia.utils.EntityAudit;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "warranty_registration")
public class ProductWarrantyRegistration extends EntityAudit {
    @Id
    @GeneratedValue(generator = "productWarranty-generator")
    @GenericGenerator(name = "productWarranty-generator",
            parameters = @org.hibernate.annotations.Parameter(name = "prefix", value = "LUX-PWR"),
            strategy = "com.smac.luxasia.utils.MyGenerator")
    private String warrantyId;
    private String customerName;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private Date dateOfPurchase;
    private String emailId;
    private String warrantyStatus;
    private String surname;
//    @ManyToOne(cascade = CascadeType.MERGE)
//    @JoinColumn(name = "product_product_id", nullable = false)
//    private Product product;
//    @ManyToOne(cascade = CascadeType.MERGE)
//    @JoinColumn(name = "store_store_id")
//    private Store store;
    @OneToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "serial_number_id", nullable = false)
    private SerialNumber serialNumber;
    private String marketConsentFlag;
    private String phoneNumber;
//    private String invoiceNumber;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private Date warrantyStartsOn;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private Date warrantyEnds;

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

//    public String getInvoiceNumber() {
//        return invoiceNumber;
//    }
//
//    public void setInvoiceNumber(String invoiceNumber) {
//        this.invoiceNumber = invoiceNumber;
//    }


    public String getMarketConsentFlag() {
        return marketConsentFlag;
    }

    public void setMarketConsentFlag(String marketConsentFlag) {
        this.marketConsentFlag = marketConsentFlag;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Date getWarrantyStartsOn() {
        return warrantyStartsOn;
    }

    public void setWarrantyStartsOn(Date warrantyStartsOn) {
        this.warrantyStartsOn = warrantyStartsOn;
    }

    public Date getWarrantyEnds() {
        return warrantyEnds;
    }

    public void setWarrantyEnds(Date warrantyEnds) {
        this.warrantyEnds = warrantyEnds;
    }

    public SerialNumber getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(SerialNumber serialNumber) {
        this.serialNumber = serialNumber;
    }

//    public Store getStore() {
//        return store;
//    }
//
//    public void setStore(Store store) {
//        this.store = store;
//    }

    public String getWarrantyStatus() {
        return warrantyStatus;
    }

    public void setWarrantyStatus(String warrantyStatus) {
        this.warrantyStatus = warrantyStatus;
    }

    public String getWarrantyId() {
        return warrantyId;
    }

    public void setWarrantyId(String warrantyId) {
        this.warrantyId = warrantyId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Date getDateOfPurchase() {
        return dateOfPurchase;
    }

    public void setDateOfPurchase(Date dateOfPurchase) {
        this.dateOfPurchase = dateOfPurchase;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

//        public Product getProduct() {
//        return product;
//    }
//
//    public void setProduct(Product product) {
//        this.product = product;
//    }

}
