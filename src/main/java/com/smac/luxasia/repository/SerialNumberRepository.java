package com.smac.luxasia.repository;

import com.smac.luxasia.model.SerialNumber;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

@Repository
public interface SerialNumberRepository extends JpaRepository<SerialNumber,Integer> {

    Optional<SerialNumber> findByProductSerialNumber(String serialNumber);

    @Query(value = "select * from  serial_number where product_serial_number=:productSerialNumber and available_or_not=:availableOrNot",nativeQuery = true)
    Optional<SerialNumber> findBySerialNumberAndAvailableOrNot(@Param("productSerialNumber") String id,@Param("availableOrNot") String b);
}
