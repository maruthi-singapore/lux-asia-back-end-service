package com.smac.luxasia.service;

import com.smac.luxasia.model.Product;
import com.smac.luxasia.model.SerialNumber;
import com.smac.luxasia.repository.ProductRepository;
import com.smac.luxasia.repository.SerialNumberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {
    @Autowired
    ProductRepository productRepository;
    @Autowired
    SerialNumberRepository serialNumberRepository;

    public List<Map> getProductDropDown() {
        List<Product> productList = productRepository.getUniqueProductName();
        List<Map> finalList = new ArrayList<>();
        for (Product product : productList) {
            HashMap eachResult = new HashMap();
            eachResult.put("key", product.getProductName());
            eachResult.put("value", product.getProductId());
            finalList.add(eachResult);
        }
        return finalList;
    }

}
