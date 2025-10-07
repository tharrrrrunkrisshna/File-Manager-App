package org.example.Service;

import org.example.Controller.UserController;
import org.example.Entity.User;
import org.example.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    @Autowired
    UserRepository repo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    public User registerUser(User user) {
        String encryptedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encryptedPassword);
        return repo.save(user);
    }

    public boolean checkPassword(String Inputpassword, String Existpassword) {
        if(passwordEncoder.matches(Inputpassword, Existpassword)){
            log.info("password matches");
            return true;
        }
        else{
            log.error("password mismatches");
            return false;
        }
    }
    public Optional<User> findUserByEmail(String email) {
        return repo.findByEmail(email);
    }


}