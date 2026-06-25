package com.smac.luxasia.repository;

import com.smac.luxasia.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product,Integer> {
   @Query(value = "SELECT * from product",nativeQuery = true)
    List<Product> getUniqueProductName();
   
    @Query(value = "SELECT * from product where product_name=:productName",nativeQuery = true)
    List<Product> findByName(@Param("productName") String productName);

    Product findByProductName(String productName);
}
