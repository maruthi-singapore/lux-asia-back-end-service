package com.smac.luxasia.service;

import com.smac.luxasia.model.Product;
import com.smac.luxasia.model.Store;
import com.smac.luxasia.repository.StoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StoreService {
    @Autowired
    StoreRepository storeRepository;

    public List<Map> getStoreDropdown() {
        List<Store> storeList=storeRepository.findAll();
        List<Map> finalList=new ArrayList<>();
        for (Store store:storeList){
            HashMap eachResult = new HashMap();
            eachResult.put("key",store.getStoreName());
            eachResult.put("value",store.getStoreId());
            finalList.add(eachResult);
        }
        return finalList;
    }
}
