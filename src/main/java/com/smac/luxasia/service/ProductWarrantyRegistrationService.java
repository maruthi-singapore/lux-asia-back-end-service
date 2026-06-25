package com.smac.luxasia.service;

import com.smac.luxasia.email.SendEmail;
import com.smac.luxasia.model.*;
import com.smac.luxasia.repository.*;
//import com.smac.luxasia.utils.Excel;
//import org.apache.commons.io.FilenameUtils;
import com.smac.luxasia.utils.Excel;
import org.apache.commons.io.FilenameUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
//import org.apache.poi.ss.usermodel.DataFormatter;
//import org.apache.poi.ss.usermodel.Row;
//import org.apache.poi.ss.usermodel.Sheet;
//import org.apache.poi.ss.usermodel.Workbook;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class ProductWarrantyRegistrationService {
    @Autowired
    ProductWarrantyRegistrationRepository warrantyRegistrationRepository;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    StoreRepository storeRepository;
    @Autowired
    SerialNumberRepository serialNumberRepository;
    @Autowired
    SendEmail sendEmail;
    @Autowired
    SpringTemplateEngine templateEngine;
    @Autowired
    Environment env;
    @Autowired
    LoginRepository loginRepository;
    @Autowired
    UserRepository userRepository;
    private static final Logger log = LogManager.getLogger(ProductWarrantyRegistrationService.class);

    public HashMap checkingSerialNumberStatus(ProductWarrantyRegistration productWarrantyRegistration) {
        log.info("checking serial number for user ");
        HashMap data = new HashMap();
        Optional<SerialNumber> number = serialNumberRepository.findBySerialNumberAndAvailableOrNot(productWarrantyRegistration.getSerialNumber().getProductSerialNumber(), env.getProperty("active"));
        if (number.isPresent()) {
            data.put("message", "Serial Number Exist");
        } else {
            Optional<SerialNumber> serialNumber = serialNumberRepository.findByProductSerialNumber(productWarrantyRegistration.getSerialNumber().getProductSerialNumber());
            if (serialNumber.isPresent()) {
                data.put("message", "Machine is already registered, Click <a href=https://warranty.dyson.luxasia.co.id/check-product-warranty-status>here</a> for details");
            } else {
                data.put("message", "Unknown Serial Number. Click <a href=https://warranty.dyson.luxasia.co.id/serial-number-advice>here</a> for advice");
            }
            return data;
        }
        return data;
    }


    public void sendEmailForCustomer(ProductWarrantyRegistration productWarrantyRegistration) throws Exception {
        log.info("Inside sending email for customer ");
        Context thymeleafContext = new Context();
        HashMap<String, Object> templateModel = new HashMap<>();
        if (productWarrantyRegistration.getEmailId() != null && !productWarrantyRegistration.getEmailId().isEmpty()) {
            templateModel.put("customerName", productWarrantyRegistration.getCustomerName());
//            templateModel.put("productName", productWarrantyRegistration.getProduct().getProductName());
            templateModel.put("warrantyId", productWarrantyRegistration.getWarrantyId());
            templateModel.put("surname", productWarrantyRegistration.getSurname());
            templateModel.put("dateOfPurchase", productWarrantyRegistration.getDateOfPurchase());
            SimpleDateFormat dateFormat=new SimpleDateFormat("dd-MM-yyyy");
            templateModel.put("startDate", dateFormat.format(productWarrantyRegistration.getWarrantyStartsOn()));
            templateModel.put("endDate", dateFormat.format(productWarrantyRegistration.getWarrantyEnds()));
            templateModel.put("serialNumber", productWarrantyRegistration.getSerialNumber().getProductSerialNumber());
//            templateModel.put("storeName", productWarrantyRegistration.getStore().getStoreName());
            thymeleafContext.setVariables(templateModel);
            final String contentForMember = templateEngine.process("customerRegistrationDone.html", thymeleafContext);
            try {
                sendEmail.sendMailMethod(productWarrantyRegistration.getEmailId(), "text/html", contentForMember, "Your Dyson Warranty details");
            } catch (IOException e) {
                log.error("Error occurred while sending an email for customer " + productWarrantyRegistration.getEmailId());
            }
        }
    }

    public List<ProductWarrantyRegistration> getAllWarrantyRegistrations(String emailId) {
        List<ProductWarrantyRegistration> finalList = new ArrayList<>();
        Login login = loginRepository.findByEmailId(emailId);
        List<ProductWarrantyRegistration> productWarrantyRegistrations = warrantyRegistrationRepository.findAll();
        if (login.getRole().equalsIgnoreCase(env.getProperty("admin"))) {
//            Users users=userRepository.findByEmailId(login.getEmailId());
//            List<Store> storeList=storeRepository.findByCountryName(users.getCountryName());
//            if (!storeList.isEmpty()) {
//                for (Store store : storeList) {
//                    List<ProductWarrantyRegistration> productWarrantyRegistrations = warrantyRegistrationRepository.findByStoreStoreId(store.getStoreId());
            if (!productWarrantyRegistrations.isEmpty()) {
                for (ProductWarrantyRegistration warrantyRegistration : productWarrantyRegistrations) {
                    finalList.add(warrantyRegistration);
                }
//                    }
//                }
            }
        } else if (login.getRole().equalsIgnoreCase(env.getProperty("superAdmin"))) {
//            List<ProductWarrantyRegistration> productWarrantyRegistrations = warrantyRegistrationRepository.findAll();
            for (ProductWarrantyRegistration warrantyRegistration : productWarrantyRegistrations) {
                finalList.add(warrantyRegistration);
            }
        }
        return finalList;
    }

    public Optional<ProductWarrantyRegistration> getWarrantyRegistrationsById(String warrantId) {
        return warrantyRegistrationRepository.findById(warrantId);
    }

    public HashMap getWarrantyByNameAndWarrantyNumber(String serialNumber) {
        HashMap output = new HashMap();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
        if (serialNumber != null) {
            Optional<SerialNumber> sno = serialNumberRepository.findByProductSerialNumber(serialNumber);
            if (sno.isEmpty()) {
                output.put("data", "Serial Number Does Not Exists");
            } else {
                Optional<ProductWarrantyRegistration> registration = warrantyRegistrationRepository.findSerialNumberId(sno.get().getId());
                if (registration.isPresent()) {
                    HashMap data = new HashMap();
                    data.put("productSerialNumber", registration.get().getSerialNumber().getProductSerialNumber());
                    data.put("warrantyMonths", registration.get().getSerialNumber().getWarrantyMonths());
                    Date date = warrantyRegistrationRepository.findCreatedDate(registration.get().getWarrantyId());
                    data.put("registeredDate", dateFormat.format(date));
                    data.put("warrantyEndsDate",registration.get().getWarrantyEnds());
                    output.put("data", data);
                } else {
                    output.put("data", "No Data Found");
                }
            }
        }
        return output;
    }

    public HashMap addProductWarranty(ProductWarrantyRegistration productWarrantyRegistration) throws Exception {
        HashMap data = new HashMap();
        Optional<SerialNumber> number = serialNumberRepository.findBySerialNumberAndAvailableOrNot(productWarrantyRegistration.getSerialNumber().getProductSerialNumber(), env.getProperty("active"));
        if (number.isPresent()) {
            number.get().setAvailableOrNot(env.getProperty("inActive"));
            serialNumberRepository.save(number.get());
            productWarrantyRegistration.setSerialNumber(number.get());
            Calendar calendar = Calendar.getInstance();
            if (number.get().getWarrantyMonths() != 0) {
                calendar.setTime(productWarrantyRegistration.getDateOfPurchase());
                productWarrantyRegistration.setWarrantyStartsOn(calendar.getTime());
                calendar.add(Calendar.MONTH, (int) number.get().getWarrantyMonths());
                productWarrantyRegistration.setWarrantyEnds(calendar.getTime());
            } else {
                data.put("message", "Warranty Not Available For This Product");
                return data;
            }
        }
//        Optional<Store> storeById = storeRepository.findById(productWarrantyRegistration.getStore().getStoreId());
        productWarrantyRegistration.setCustomerName(productWarrantyRegistration.getCustomerName());
        productWarrantyRegistration.setEmailId(productWarrantyRegistration.getEmailId());
        productWarrantyRegistration.setDateOfPurchase(productWarrantyRegistration.getDateOfPurchase());
        productWarrantyRegistration.setPhoneNumber(productWarrantyRegistration.getPhoneNumber());
//        productWarrantyRegistration.setStore(storeById.get());
        warrantyRegistrationRepository.save(productWarrantyRegistration);
        sendEmailForCustomer(productWarrantyRegistration);
        data.put("data", productWarrantyRegistration);
        data.put("message", "Warranty Updated Successfully");
        return data;
    }


    public ResponseEntity<Map> importSerialNumbers(MultipartFile serialNum) throws Exception {
        Map result = new HashMap();
        if (FilenameUtils.isExtension(serialNum.getOriginalFilename(), "xls") || FilenameUtils.isExtension(serialNum.getOriginalFilename(), "xlsx")) {
            Excel partiesExcel = new Excel();
            Sheet sheet = null;
            List<Sheet> sheets = new ArrayList<Sheet>();
            try {
                InputStream inputStream = new BufferedInputStream(serialNum.getInputStream());
                Workbook workbook = new XSSFWorkbook(inputStream);
                Iterator<Sheet> sheetIterator = workbook.iterator();
                while (sheetIterator.hasNext()) {
                    sheet = sheetIterator.next();
                    sheets.add(sheet);
                }
                workbook.close();
                inputStream.close();
            } catch (Exception e) {
                result.put("data", Collections.EMPTY_LIST);
                result.put("message", "Failed processing file");
                log.error("error while processing file ");
                return new ResponseEntity<Map>(result, HttpStatus.INTERNAL_SERVER_ERROR);
            }
            partiesExcel.setSheets(sheets);
            List<Sheet> masterSheets = partiesExcel.getSheets();
            List<SerialNumber> serialNumbers = new ArrayList<SerialNumber>();
            for (Sheet eachSheet : masterSheets) {
                serialNumbers.addAll(readSerialNumbers(eachSheet));
            }
            if (!serialNumbers.isEmpty()) {
                serialNumberRepository.saveAll(serialNumbers);
                result.put("message", "Loaded Successfully");
                log.info("upload warranty registration service ended");

                return new ResponseEntity<Map>(result, HttpStatus.OK);
            } else {
                log.error("No warranty registration in file uploaded");
                result.put("data", Collections.EMPTY_LIST);
                result.put("message", "Empty file");
                return new ResponseEntity<Map>(result, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } else {
            log.error("File uploaded is not in required format .xlsx");
            result.put("data", Collections.EMPTY_LIST);
            result.put("message", "File format should be in .xls or .xlsx");
            return new ResponseEntity<Map>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public List<SerialNumber> readSerialNumbers(Sheet sheet) throws Exception {
        List<SerialNumber> rows = new ArrayList<>();
        int rowCount = 0;
        for (Row row : sheet) {
            if (rowCount == 0) {
                rowCount++;
                continue;
            }
            SerialNumber number = new SerialNumber();
            DataFormatter formatter = new DataFormatter();
            if (row.getCell(0) == null || formatter.formatCellValue(row.getCell(0)).equals("")) {

            } else {
                if (row.getCell(0) != null) {
                    String val = formatter.formatCellValue(row.getCell(0));
                    number.setProductSerialNumber(val);
                }else  if(row.getCell(1) != null) {
                    String val = formatter.formatCellValue(row.getCell(1));
                    number.setWarrantyMonths(Double.parseDouble(val));
                }
                number.setAvailableOrNot(env.getProperty("active"));
                rows.add(number);
            }
            rowCount++;
        }
        return rows;
    }
}
