//package org.example.Controller;
//
//import org.example.Entity.CurrentUser;
//import org.example.Entity.User;
//import org.example.Entity.UserLogin;
//import org.example.Repository.UserRepository;
//import org.example.Service.UserService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import java.util.Optional;
//
////@CrossOrigin(origins = "http://10.193.74.146:3000/")
//@CrossOrigin(origins ="http://localhost:8080/fileupload-0.0.1-SNAPSHOT/")
////, "http://localhost:8080/"},methods = {RequestMethod.GET, RequestMethod.POST}
//@RestController
//@RequestMapping(value = "/user")
//public class UserController {
//    @Autowired
//    UserService service;
//    @Autowired
//    UserRepository repo;
//
//    @PostMapping("/add")
//    public ResponseEntity<User> addUSer(@RequestBody User user) {
//        String email = user.getEmail();
//        if (repo.existsByEmail(email)) {
//            return new ResponseEntity<>(HttpStatus.CONFLICT);
//        }
//        User registeredUser = service.registerUser(user);
//        return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
//    }
//
//    @PostMapping("/login")
//    public ResponseEntity<?> loginUser(@RequestBody UserLogin userLogin) {
//        Optional<User> user = repo.findByEmail(userLogin.getEmail());
//        String password = userLogin.getPassword();
//        if (user.isPresent() && service.checkPassword(password, user.get().getPassword())) {
//            User loggedInUser = user.get();
//            CurrentUser userDTO = new CurrentUser();
//            userDTO.setCurrUserId(loggedInUser.getUserId());
//            userDTO.setCurrEmail(loggedInUser.getEmail());
//            userDTO.setCurrName(loggedInUser.getName());
//            return ResponseEntity.ok(userDTO);
////            return ResponseEntity.ok("Login successfull");
//        }
//        else {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials!");
//        }
//    }
//
//    @GetMapping("/details")
//    public ResponseEntity<CurrentUser> getUserDetails(@RequestParam String email) {
//        Optional<User> user = repo.findByEmail(email);
//        if (user.isEmpty()) {
//            return ResponseEntity.notFound().build();
//        }
//        User loggedInUser = user.get();
//        CurrentUser userDTO = new CurrentUser();
//        userDTO.setCurrUserId(loggedInUser.getUserId());
//        userDTO.setCurrEmail(loggedInUser.getEmail());
//        userDTO.setCurrName(loggedInUser.getName());
//        return ResponseEntity.ok(userDTO);
////        return ResponseEntity.ok(user);
//    }
//}
package org.example.Controller;

import lombok.extern.slf4j.Slf4j;
import org.example.Entity.CurrentUser;
import org.example.Entity.User;
import org.example.Entity.UserLogin;
import org.example.Repository.UserRepository;
import org.example.Service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

//@Slf4j
@CrossOrigin(origins = "http://localhost:8080/fileupload-0.0.1-SNAPSHOT/")
@RestController
@RequestMapping(value = "/user")
public class UserController {

    @Autowired
    UserService service;

    @Autowired
    UserRepository repo;
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    @PostMapping("/add")
    public ResponseEntity<User> addUSer(@RequestBody User user) {
        String email = user.getEmail();
        log.info("Attempting to register user with email: {}", email);

        if (repo.existsByEmail(email)) {
            log.warn("Registration failed: Email already exists - {}", email);
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }

        User registeredUser = service.registerUser(user);
        log.info("User registered successfully: {}", registeredUser.getEmail());
        return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody UserLogin userLogin) {
        String email = userLogin.getEmail();
        log.info("Login attempt for email: {}", email);

        Optional<User> user = repo.findByEmail(email);
        String password = userLogin.getPassword();

        if (user.isPresent() && service.checkPassword(password, user.get().getPassword())) {
            User loggedInUser = user.get();
            log.info("Login successful for user: {}", loggedInUser.getEmail());

            CurrentUser userDTO = new CurrentUser();
            userDTO.setCurrUserId(loggedInUser.getUserId());
            userDTO.setCurrEmail(loggedInUser.getEmail());
            userDTO.setCurrName(loggedInUser.getName());

            return ResponseEntity.ok(userDTO);
        } else {
            log.warn("Login failed for email: {}", email);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials!");
        }
    }

    @GetMapping("/details")
    public ResponseEntity<CurrentUser> getUserDetails(@RequestParam String email) {
        log.info("Fetching user details for email: {}", email);

        Optional<User> user = repo.findByEmail(email);
        if (user.isEmpty()) {
            log.warn("User not found for email: {}", email);
            return ResponseEntity.notFound().build();
        }

        User loggedInUser = user.get();
        CurrentUser userDTO = new CurrentUser();
        userDTO.setCurrUserId(loggedInUser.getUserId());
        userDTO.setCurrEmail(loggedInUser.getEmail());
        userDTO.setCurrName(loggedInUser.getName());

        log.info("User details retrieved for email: {}", email);
        return ResponseEntity.ok(userDTO);
    }
}
