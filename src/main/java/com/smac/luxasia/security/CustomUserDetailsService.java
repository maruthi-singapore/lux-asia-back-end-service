package com.smac.luxasia.security;

import com.smac.luxasia.model.Login;
import com.smac.luxasia.service.LoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    LoginService loginService;


    @Override
    public UserDetails loadUserByUsername(String emailId) throws UsernameNotFoundException {
        Login user = null;
        try {
            user = loginService.findByEmailId(emailId);
       if(user!=null){
           return new org.springframework.security.core.userdetails.User(user.getEmailId(), user.getPassword(), new ArrayList<>());
       }else
           return null;
        } catch (Exception e) {
            return null;
        }

    }

}



