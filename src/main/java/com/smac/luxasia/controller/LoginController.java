package com.smac.luxasia.controller;

import com.smac.luxasia.model.Login;
import com.smac.luxasia.service.LoginService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class LoginController {
    @Autowired
    LoginService loginService;
    private static final Logger log = LogManager.getLogger(LoginController.class);

    //validate login
//    @PostMapping("/public/login")
    public ResponseEntity<Map> validateLogin(@RequestBody Login login) {
        log.info("started user login " + login.getEmailId());
        try {
            ResponseEntity<Map> response = loginService.LoginValidation(login);
            log.info("exiting user login " + login.getEmailId());
            return response;
        } catch (Exception e) {
            log.error("error in user login for user " + login.getEmailId() + " " + e);
            return new ResponseEntity<Map>(Collections.EMPTY_MAP, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    // api for super admin to signup
//    @PostMapping("/public/signupSuperAdmin")
    public ResponseEntity<String> signupSuperAdmin(@RequestBody Login login) {
        log.info("in super admin login "+login.getEmailId());
        try {
            Login loginById = loginService.findByEmailId(login.getEmailId());
            if (loginById == null) {
                loginService.saveSuperAdmin(login);
                log.info("SuperAdmin signup successfully "+login.getEmailId());
                return new ResponseEntity<String>("Super Admin Added Successfully", HttpStatus.OK);
            } else {
                log.info("SuperAdmin already exists with  "+login.getEmailId());
                return new ResponseEntity<String>("EmailId already exists", HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            log.error("error in SuperAdmin signup with emailId "+ login.getEmailId()+" "+e);
            return new ResponseEntity<String>("SuperAdmin not added", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //rest password
//    @PostMapping("/public/changePassword")
    @PreAuthorize("#role=='SuperAdmin' or #role=='Admin'")
    public ResponseEntity<Map> resetPassword(@RequestAttribute("role") String role,@RequestParam("oldPassword") String oldPassword,@RequestParam("newPassword") String newPassword,@RequestAttribute("emailId") String loginEmailId) {
        log.info("in change password for user "+loginEmailId);
        Map output = new HashMap();
        try {
            Login loginByEmailId = loginService.findByEmailId(loginEmailId);
            if (loginByEmailId == null) {
                log.info("email not found to change password " + loginEmailId);
                output.put("data", "Email Not Found");
                return new ResponseEntity<Map>(output, HttpStatus.INTERNAL_SERVER_ERROR);
            } else {
                String status = loginService.changePassword(oldPassword, newPassword, loginByEmailId);
                if (status.equalsIgnoreCase("old password not matched")) {
                    log.info("old password not matched for user" + loginEmailId);
                    output.put("data", status);
                    return new ResponseEntity<Map>(output, HttpStatus.INTERNAL_SERVER_ERROR);
                } else {
                    log.info("password updated for user" + loginEmailId);
                    output.put("data", status);
                    return new ResponseEntity<Map>(output, HttpStatus.OK);
                }
            }
        } catch (Exception e) {
            log.error("error in changing password fr user " + loginEmailId + " " + e);
            output.put("data", "error while updating password");
            return new ResponseEntity<Map>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //forgot password
//    @PostMapping("/public/forgotPassword")
    public ResponseEntity<HashMap> forgotPwd(@RequestBody Login login) {
        log.info("Request for Forgot password has started...emailId: " + login.getEmailId());
        HashMap data=new HashMap();
        try {
            Login loginEmailId = loginService.findByEmailId(login.getEmailId());
            if (loginEmailId != null) {
                loginService.sendEmailForForgotPwd(login);
                data.put("data","Mail Has Been Sent For Reset Password");
                log.info("Mail has been sent for reset password" + login.getEmailId());
                return new ResponseEntity<HashMap>(data, HttpStatus.OK);
            } else {
                data.put("data","User Not Found For Sending Mail");
                log.info("user not found to send mail for forgot password" + login.getEmailId());
                return new ResponseEntity<HashMap>(data, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            data.put("data","error occurred while sending mail");
            log.error("error in forgot password for user " + login.getEmailId() + " " + e);
            return new ResponseEntity<HashMap>(data, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //rest password
//    @PostMapping("/public/resetPassword")
    public ResponseEntity<Map> resetPassword(@RequestBody Login login) {
        log.info("in reset password for user " + login.getEmailId());
        Map output = new HashMap();
        try {
            Login loginByEmailId = loginService.findByEmailId(login.getEmailId());
            if (loginByEmailId == null) {
                log.info("email not found to reset password " + login.getEmailId());
                output.put("data", "Email Not Found");
                return new ResponseEntity<Map>(output, HttpStatus.INTERNAL_SERVER_ERROR);
            } else {
                loginService.resetPassword(loginByEmailId, login);
                log.info("password updated for user" + login.getEmailId());
                output.put("data", "Password updated");
                return new ResponseEntity<Map>(output, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("error in resetting password fr user " + login.getEmailId() + " " + e);
            output.put("data", "error while updating password");
            return new ResponseEntity<Map>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}

