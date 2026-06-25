package com.smac.luxasia.controller;

import com.smac.luxasia.service.ProductService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class ProductController {
    @Autowired
    ProductService productService;
    private static final Logger log = LogManager.getLogger(ProductController.class);

    //product dropdown
//    @GetMapping("/public/productDropdown")
    public ResponseEntity<HashMap> getProductDropDown() {
        log.info("getting all products for dropdown");
        HashMap output=new HashMap();
        try {
            List<Map> productDropDown = productService.getProductDropDown();
            output.put("data",productDropDown);
            log.info("exiting getting all products for dropdown");
            return new ResponseEntity<HashMap>(output, HttpStatus.OK);
        } catch (Exception e) {
            output.put("data", Collections.EMPTY_MAP);
            log.error("error in getting all products for dropdown" +" " + e);
            return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
