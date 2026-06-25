package com.smac.luxasia.service;

import com.smac.luxasia.email.SendEmail;
import com.smac.luxasia.model.Login;
import com.smac.luxasia.model.Users;
import com.smac.luxasia.repository.LoginRepository;
import com.smac.luxasia.repository.UserRepository;
import com.smac.luxasia.security.PasswordHashing;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.*;

@Service
public class UserService {
    @Autowired
    LoginRepository loginRepository;
    @Autowired
    Environment env;
    @Autowired
    UserRepository userRepository;
    @Autowired
    PasswordHashing passwordHashing;
    @Autowired
    SendEmail sendEmail;
    @Autowired
    SpringTemplateEngine templateEngine;
    private static final Logger log = LogManager.getLogger(UserService.class);

    public void saveUser(Users users) throws Exception {
        String hashPassword = passwordHashing.hash(users.getGeneratedPassword());
        Login login = new Login();
        login.setEmailId(users.getEmailId());
        login.setPassword(hashPassword);
        login.setRole(users.getRole());
        loginRepository.save(login);
        sendEmailForNewUser(users);
        users.setStatus(env.getProperty("active"));
        users.setGeneratedPassword(hashPassword);
        userRepository.save(users);
    }

    public void sendEmailForNewUser(Users users) throws Exception {
        log.info("Inside sendEmailFor new user ");
        Context thymeleafContext = new Context();
        HashMap<String, Object> templateModel = new HashMap<>();
        if (users.getEmailId() != null && !users.getEmailId().isEmpty()) {
            templateModel.put("role", users.getRole());
            templateModel.put("firstName", users.getFirstName());
            templateModel.put("password", users.getGeneratedPassword());
            templateModel.put("email", users.getEmailId());
            thymeleafContext.setVariables(templateModel);
            final String contentForMember = templateEngine.process("welcome.html", thymeleafContext);
            try {
                sendEmail.sendMailMethod(users.getEmailId(), "text/html", contentForMember, "Your Admin credentials for LusAsia Warranty");
            } catch (IOException e) {
                log.error("Error occurred while sending an email for " + users.getEmailId());
            }
        }
    }

    public String generatePassword() {
        // create a string of all characters
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        // create random string builder
        StringBuilder sb = new StringBuilder();
        // create an object of Random class
        Random random = new Random();
        // specify length of random string
        int length = 7;
        for (int i = 0; i < length; i++) {
            // generate random index number
            int index = random.nextInt(alphabet.length());
            // get character specified by index
            // from the string
            char randomChar = alphabet.charAt(index);
            // append the character to string builder
            sb.append(randomChar);
        }
        String randomString = sb.toString();
        return randomString;
    }

    public String updateUser(int id, Users users) {
        Optional<Users> user = userRepository.findById(id);
        Login loginById = loginRepository.findByEmailId(user.get().getEmailId());
        if (loginById != null) {
            if (user.isPresent()) {
                if (!users.getEmailId().equalsIgnoreCase(user.get().getEmailId())) {
                    user.get().setEmailId(users.getEmailId());
                    loginById.setEmailId(users.getEmailId());
                }
                if (!users.getRole().equalsIgnoreCase(user.get().getRole())) {
                    user.get().setRole(users.getRole());
                    loginById.setEmailId(users.getEmailId());
                }
                user.get().setFirstName(users.getFirstName());
                user.get().setCountryName(users.getCountryName());
                user.get().setLastName(users.getLastName());
                user.get().setMobileNumber(users.getMobileNumber());
                userRepository.save(user.get());
                return "Updated Successfully";
            } else {
                return "User Not Found";
            }
        } else {
            return "EmailId does not Exists";
        }
    }

    public String deleteUser(int id) {
        Optional<Users> user = userRepository.findById(id);
        if (user.isPresent()) {
            user.get().setStatus(env.getProperty("inActive"));
            Login login = loginRepository.findByEmailId(user.get().getEmailId());
            loginRepository.delete(login);
            userRepository.save(user.get());
            return "User Deleted Successfully";
        } else {
            return "User Not Found";
        }
    }

    public List<Users> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<Users> getUserById(int id) {
        Optional<Users> users=userRepository.findById(id);
        return users;
    }

}
