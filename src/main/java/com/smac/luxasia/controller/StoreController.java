package com.smac.luxasia.controller;

import com.smac.luxasia.service.StoreService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class StoreController {
    @Autowired
    StoreService storeService;
    private static final Logger log = LogManager.getLogger(StoreController.class);

//    @GetMapping("/public/storeDropdown")
    public ResponseEntity<HashMap> getStoreDropdown() {
        log.info("getting all stores for dropdown");
        HashMap output=new HashMap();
        try {
            List<Map> storeDropdown = storeService.getStoreDropdown();
            output.put("data",storeDropdown);
            log.info("exiting getting all stores for dropdown");
            return new ResponseEntity<HashMap>(output, HttpStatus.OK);
        } catch (Exception e) {
            output.put("data", Collections.EMPTY_MAP);
            log.error("error in getting all stores for dropdown" +" " + e);
            return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
