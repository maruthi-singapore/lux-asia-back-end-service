package com.smac.luxasia.service;

import com.smac.luxasia.email.SendEmail;
import com.smac.luxasia.model.Login;
import com.smac.luxasia.model.Users;
import com.smac.luxasia.repository.LoginRepository;
import com.smac.luxasia.repository.UserRepository;
import com.smac.luxasia.security.JWTUtil;
import com.smac.luxasia.security.PasswordHashing;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
public class LoginService {
    @Autowired
    LoginRepository loginRepository;
    @Autowired
    JWTUtil jwtUtil;
    @Autowired
    PasswordHashing passwordHashing;
    @Autowired
    Environment env;
    @Autowired
    SendEmail sendEmail;
    @Autowired
    SpringTemplateEngine templateEngine;
    @Autowired
    UserRepository userRepository;
    private static final Logger log = LogManager.getLogger(LoginService.class);


    public Login findByEmailId(String emailId) {
        Login login = loginRepository.findByEmailId(emailId);
        return login;
    }


    public ResponseEntity<Map> LoginValidation(Login loggedInUser) {
        log.info("in user login service " + loggedInUser.getEmailId());
        Login loginById = loginRepository.findByEmailId(loggedInUser.getEmailId());
        Map output = new HashMap();
        if (loginById != null) {
            //check the hashed password here
            if (passwordHashing.verifyHash(loggedInUser.getPassword(), loginById.getPassword())) {
                String token = jwtUtil.generateToken(loggedInUser.getEmailId(), loginById);
                output.put("token", token);
                return new ResponseEntity<Map>(output, HttpStatus.OK);
            } else {
                log.info("password not matched for user " + loggedInUser.getEmailId());
                output.put("Error", "Password not matched");
                return new ResponseEntity<Map>(output, HttpStatus.UNAUTHORIZED);
            }
        } else {
            log.info("user not found with user " + loggedInUser.getEmailId());
            output.put("Error", "Email Id not found");
            return new ResponseEntity<Map>(output, HttpStatus.UNAUTHORIZED);
        }
    }


    public String changePassword(String oldPassword,String newPassword,Login loginByEmailId) {
        log.info("in reset password service " + loginByEmailId.getEmailId());
        if (passwordHashing.verifyHash(oldPassword,loginByEmailId.getPassword())){
            String hashedPassword = passwordHashing.hash(newPassword);
            loginByEmailId.setPassword(hashedPassword);
            loginRepository.save(loginByEmailId);
            if (!loginByEmailId.getRole().equalsIgnoreCase(env.getProperty("superAdmin"))){
                Users users=userRepository.findByEmailId(loginByEmailId.getEmailId());
                if (users!=null){
                    users.setUpdatedPassword(hashedPassword);
                    userRepository.save(users);
                }
            }
            log.info("exiting from reset password service " + loginByEmailId.getEmailId());
            return "Password updated Successfully";
        }else {
            return "old password not matched";
        }
    }

    public void saveSuperAdmin(Login login) {
        login.setRole(env.getProperty("superAdmin"));
       String password= passwordHashing.hash(login.getPassword());
       login.setPassword(password);
        loginRepository.save(login);
    }

    public void sendEmailForForgotPwd(Login login) throws Exception {
        log.info("Inside sendEmailForForgotPwd sending email on request of forgot password " );
        Context thymeleafContext = new Context();
        Login loginByMailId=loginRepository.findByEmailId(login.getEmailId());
        HashMap<String, Object> templateModel = new HashMap<>();
        if (login.getEmailId()!= null && !login.getEmailId().isEmpty()) {
            templateModel.put("emailId",login.getEmailId());
            templateModel.put("role",loginByMailId.getRole());
            thymeleafContext.setVariables(templateModel);
            final String contentForMember = templateEngine.process("forgotPassword.html", thymeleafContext);
            try {
                sendEmail.sendMailMethod(login.getEmailId(), "text/html", contentForMember, "Forgot password link/details received");
            } catch (IOException e) {
                log.error("Error occurred while sending an email for " + login.getEmailId());
            }
        }
    }

    @Transactional
    public void resetPassword(Login loginEmailId, Login login) throws Exception {
        log.info("in reset password service " + loginEmailId.getEmailId());
        String hashedPassword = passwordHashing.hash(login.getPassword());
        loginEmailId.setPassword(hashedPassword);
        loginRepository.save(loginEmailId);
        if (!loginEmailId.getRole().equalsIgnoreCase(env.getProperty("superAdmin"))){
            Users users=userRepository.findByEmailId(loginEmailId.getEmailId());
            if (users!=null){
                users.setUpdatedPassword(hashedPassword);
                userRepository.save(users);
            }
        }
        log.info("exiting from reset password service " + loginEmailId.getEmailId());
    }
}
