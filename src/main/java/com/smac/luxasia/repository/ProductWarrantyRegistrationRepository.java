package com.smac.luxasia.repository;

import com.smac.luxasia.model.ProductWarrantyRegistration;
import com.smac.luxasia.model.SerialNumber;
import com.smac.luxasia.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductWarrantyRegistrationRepository extends JpaRepository<ProductWarrantyRegistration,String> {

    List<ProductWarrantyRegistration> findByEmailIdIn(List<String> customerEmailId);

    @Query(value = "select * from warranty_registration where serial_number_id=:serialNumberId",nativeQuery = true)
    Optional<ProductWarrantyRegistration> findSerialNumberId(@Param("serialNumberId") int sno);

//    List<ProductWarrantyRegistration> findByStoreStoreId(int store);
    @Query(value = "select created_date from warranty_registration where warranty_id=:warrantyId",nativeQuery = true)
    Date findCreatedDate(@Param("warrantyId") String warrantyId);
}
