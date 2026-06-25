package com.smac.luxasia.repository;

import com.smac.luxasia.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface StoreRepository extends JpaRepository<Store,Integer> {
    List<Store> findByCountryName(String country);
}
