package com.smac.luxasia.repository;

import com.smac.luxasia.model.Login;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoginRepository extends JpaRepository<Login,Integer> {
    Login findByEmailId(String emailId);
}
