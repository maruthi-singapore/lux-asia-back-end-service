package com.smac.luxasia.controller;

import com.smac.luxasia.model.ProductWarrantyRegistration;
import com.smac.luxasia.service.ProductWarrantyRegistrationService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@CrossOrigin(origins = "*")
public class ProductWarrantyRegistrationController {
    @Autowired
    ProductWarrantyRegistrationService warrantyRegistrationService;

    private static final Logger log = LogManager.getLogger(ProductWarrantyRegistrationController.class);

    //serial number checking
    @PostMapping("/public/checkingSerialNumberStatus")
    public ResponseEntity<HashMap> checkingSerialNumberStatus(@RequestBody ProductWarrantyRegistration productWarrantyRegistration) {
        log.info("started checking serial number");
        try {
            HashMap status = warrantyRegistrationService.checkingSerialNumberStatus(productWarrantyRegistration);
            if (status.get("message").toString().equalsIgnoreCase("failed")) {
                log.info("exiting from checking serial number ");
                return new ResponseEntity<HashMap>(status, HttpStatus.INTERNAL_SERVER_ERROR);
            } else if (status.get("message").toString().equalsIgnoreCase("Machine is already registered, Click <a href=https://warranty.dyson.luxasia.co.id/check-product-warranty-status>here</a> for details")) {
                log.info("exiting from achecking serial number");
                return new ResponseEntity<HashMap>(status, HttpStatus.INTERNAL_SERVER_ERROR);
            } else if (status.get("message").toString().equalsIgnoreCase("Unknown Serial Number. Click <a href=https://warranty.dyson.luxasia.co.id/serial-number-advice>here</a> for advice")) {
                log.info("exiting from checking serial number");
                return new ResponseEntity<HashMap>(status, HttpStatus.INTERNAL_SERVER_ERROR);
            } else {
                log.info("exiting from checking serial number");
                return new ResponseEntity<HashMap>(status, HttpStatus.OK);
            }
        } catch (Exception e) {
            HashMap data = new HashMap();
            data.put("data", Collections.EMPTY_MAP);
            log.error("error in checking serial number" + " " + e);
            return new ResponseEntity<HashMap>(data, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // add product warranty registration
    @PostMapping("/public/warrantyRegistration")
    public ResponseEntity<HashMap> addProductWarranty(@RequestBody ProductWarrantyRegistration productWarrantyRegistration) {
        log.info("started adding product warrant registration");
        try {
            HashMap status = warrantyRegistrationService.addProductWarranty(productWarrantyRegistration);
            log.info("exiting from adding product warrant registration");
            return new ResponseEntity<HashMap>(status, HttpStatus.OK);
        } catch (Exception e) {
            HashMap data = new HashMap();
            data.put("data", Collections.EMPTY_MAP);
            log.error("error in while adding product warrant registration" + " " + e);
            return new ResponseEntity<HashMap>(data, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    //get all product warranty registration
//    @GetMapping("/warrantyRegistrations")
    @PreAuthorize("#role=='SuperAdmin' or #role=='Admin' ")
    public ResponseEntity<HashMap> getAllWarrantyRegistrations(@RequestAttribute("role") String role, @RequestAttribute("emailId") String emailId) {
        log.info("started getting all product warrant registrations");
        HashMap output = new HashMap();
        try {
            List<ProductWarrantyRegistration> warrantyRegistrations = warrantyRegistrationService.getAllWarrantyRegistrations(emailId);
            if (warrantyRegistrations.isEmpty()) {
                output.put("data", "No Data Found");
                log.info("exiting from getting all product warrant registration");
                return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
            } else {
                output.put("data", warrantyRegistrations);
                log.info("exiting from getting all product warrant registration");
                return new ResponseEntity<HashMap>(output, HttpStatus.OK);
            }
        } catch (Exception e) {
            output.put("data", Collections.EMPTY_MAP);
            log.error("error in getting all product warrant registration " + " " + e);
            return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //get product warranty registration by warrantId
//    @GetMapping("/public/warrantyRegistrations/{warrantId}")
    public ResponseEntity<HashMap> getWarrantyRegistrationsById(@PathVariable("warrantId") String warrantyId) {


        log.info("started getting product warrant registration by warrantyId " + warrantyId);
        HashMap output = new HashMap();
        try {
            Optional<ProductWarrantyRegistration> warrantyRegistrationsById = warrantyRegistrationService.getWarrantyRegistrationsById(warrantyId);
            output.put("data", warrantyRegistrationsById);
            log.info("exiting from getting product warrant registration by warrantyId " + warrantyId);
            return new ResponseEntity<HashMap>(output, HttpStatus.OK);
        } catch (Exception e) {
            output.put("data", Collections.EMPTY_MAP);
            log.error("error in getting product warrant registration by warrantyId " + warrantyId + " " + e);
            return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //get product warranty registration by serialNumber
    @GetMapping("/public/warrantyRegistrationsByNameAndNumber")
    public ResponseEntity<HashMap> getWarrantyByNameAndWarrantyNumber(@RequestParam(value = "serialNumber", required = false) String serialNumber) {
        log.info("started getting product warrant registration by serialNumber");
        HashMap output = new HashMap();
        try {
            HashMap warrantyRegistrationsById = warrantyRegistrationService.getWarrantyByNameAndWarrantyNumber(serialNumber);
            if (warrantyRegistrationsById.get("data").toString().equalsIgnoreCase("Serial Number Does Not Exists")) {
                log.info("exiting from getting product warrant registration by serialNumber " + serialNumber);
                return new ResponseEntity<HashMap>(warrantyRegistrationsById, HttpStatus.INTERNAL_SERVER_ERROR);
            } else if (warrantyRegistrationsById.get("data").toString().equalsIgnoreCase("No Data Found")) {
                log.info("exiting from getting product warrant registration by serialNumber " + serialNumber);
                return new ResponseEntity<HashMap>(warrantyRegistrationsById, HttpStatus.INTERNAL_SERVER_ERROR);
            } else {
                log.info("exiting from getting product warrant registration by serialNumber " + serialNumber);
                return new ResponseEntity<HashMap>(warrantyRegistrationsById, HttpStatus.OK);
            }
        } catch (Exception e) {
            output.put("data", Collections.EMPTY_MAP);
            log.error("error in getting product warrant registration by serialNumber " + serialNumber + " " + e);
            return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //importWarranty Registrations
//    @PostMapping(value = "importSerialNumbers", consumes = "multipart/form-data")
    @PreAuthorize("#role=='SuperAdmin' or #role=='Admin' ")
    public ResponseEntity<Map> importSerialNumbers(@RequestParam(value = "numbers") MultipartFile serialNumbers,@RequestAttribute("role") String role) {
        log.info("adding all  serial numbers from sheet to save");
        try {
            ResponseEntity<Map> result =warrantyRegistrationService.importSerialNumbers(serialNumbers);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            log.info(e);
            log.error("failed to upload serial numbers" + e);
            return new ResponseEntity<Map>(Collections.EMPTY_MAP, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
