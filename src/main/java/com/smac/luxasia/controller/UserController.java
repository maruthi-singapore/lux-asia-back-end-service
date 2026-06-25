package com.smac.luxasia.controller;

import com.smac.luxasia.model.Login;
import com.smac.luxasia.model.Users;
import com.smac.luxasia.service.LoginService;
import com.smac.luxasia.service.UserService;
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
import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserService userService;
    @Autowired
    LoginService loginService;
    private static final Logger log = LogManager.getLogger(LoginController.class);

    // api for admin to signup
//    @PostMapping("/signupUser")
    @PreAuthorize("#role=='SuperAdmin'")
    public ResponseEntity<String> signupUser(@RequestBody Users users, @RequestAttribute("role") String role) {
        log.info("in user login " + users.getEmailId());
        try {
            Login loginById = loginService.findByEmailId(users.getEmailId());
            if (loginById == null) {
                userService.saveUser(users);
                log.info("User signup successfully " + users.getEmailId());
                return new ResponseEntity<String>("User Added Successfully", HttpStatus.OK);
            } else {
                log.info("user already exists with  " + users.getEmailId());
                return new ResponseEntity<String>("EmailId already exists", HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            log.error("error in user signup with emailId " + users.getEmailId() + " " + e);
            return new ResponseEntity<String>("User not added", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//    @GetMapping("/users")
    @PreAuthorize("#role=='SuperAdmin'")
    public ResponseEntity<HashMap> getAllUsers(@RequestAttribute("role") String role) {
        log.info("getting all users ");
        HashMap output = new HashMap();
        try {
            List<Users> usersList = userService.getAllUsers();
            if (!usersList.isEmpty()) {
                output.put("data", usersList);
                log.info("existing from getting all users");
                return new ResponseEntity<HashMap>(output, HttpStatus.OK);
            } else {
                output.put("data", "No Users Found");
                log.info("existing from getting all users");
                return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            output.put("data", Collections.EMPTY_MAP);
            log.error("error in getting all users " + " " + e);
            return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//    @PostMapping("/generatePassword")
    @PreAuthorize("#role=='SuperAdmin'")
    public ResponseEntity<HashMap> generatePassword(@RequestAttribute("role") String role) {
        HashMap output = new HashMap();
        try {
            String password = userService.generatePassword();
            output.put("data", password);
            return new ResponseEntity<HashMap>(output, HttpStatus.OK);
        } catch (Exception e) {
            output.put("data", Collections.EMPTY_MAP);
            return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//    @PutMapping("/user/{id}")
    @PreAuthorize("#role=='SuperAdmin'")
    public ResponseEntity<String> updateUser(@PathVariable int id, @RequestBody Users users, @RequestAttribute("role") String role) {
        log.info("in updating user " + users.getEmailId());
        try {
            String status = userService.updateUser(id, users);
            if (status.equalsIgnoreCase("User Not Found")) {
                log.info("existing from updating user " + users.getEmailId());
                return new ResponseEntity<String>(status, HttpStatus.INTERNAL_SERVER_ERROR);
            } else if (status.equalsIgnoreCase("EmailId does not Exists")) {
                log.info("existing from updating user " + users.getEmailId());
                return new ResponseEntity<String>(status, HttpStatus.INTERNAL_SERVER_ERROR);
            } else {
                log.info("existing from updating user " + users.getEmailId());
                return new ResponseEntity<String>(status, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("error in  updating user with emailId " + users.getEmailId() + " " + e);
            return new ResponseEntity<String>("Error While Updating User", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//    @GetMapping("/user/{id}")
    @PreAuthorize("#role=='SuperAdmin'")
    public ResponseEntity<HashMap> getUserById(@PathVariable int id, @RequestAttribute("role") String role) {
        log.info("get user by id :" + id);
        HashMap data = new HashMap();
        try {
            Optional<Users> status = userService.getUserById(id);
            data.put("data", status);
            log.info("existing from get user by id " + id);
            return new ResponseEntity<HashMap>(data, HttpStatus.OK);
        } catch (Exception e) {
            data.put("data", Collections.EMPTY_MAP);
            log.error("error in get user by id " + " " + e);
            return new ResponseEntity<HashMap>(data, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //delete item by id
//    @DeleteMapping(value = "/user/{id}")
    @PreAuthorize("#role=='SuperAdmin'")
    public ResponseEntity<HashMap> deleteUser(@PathVariable("id") int id, @RequestAttribute("role") String role) {
        log.info("deleting user record with id  " + id);
        HashMap output = new HashMap();
        String user = userService.deleteUser(id);
        try {
            if (user.equalsIgnoreCase("User Deleted Successfully")) {
                output.put("message", user);
                log.info("no user  record found with id" + id);
                log.info("existing from user delete by id" + id);
                return new ResponseEntity<HashMap>(output, HttpStatus.OK);
            } else {
                output.put("message", user);
                log.info("no user record found with id " + id);
                log.info("existing from user update " + id);
                return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } catch (Exception e) {
            output.put("message", "error in while deleting user");
            log.error(e);
            log.error("error in while deleting user");
            return new ResponseEntity<HashMap>(output, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
