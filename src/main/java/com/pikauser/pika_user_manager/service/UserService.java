package com.pikauser.pika_user_manager.service;

import com.pikauser.pika_user_manager.Exception.CustomDataException;
import com.pikauser.pika_user_manager.entity.User;
import com.pikauser.pika_user_manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public User authenticateUser(User user) {
        User found = userRepository.findByUsername(user.getUsername());
        if (found != null && passwordEncoder.matches(user.getPassword(), found.getPassword())) {
            return found;
        }
        return null;
    }

    public List<String> getAllCompanyAdmins(String companyName){
        List<User> users = userRepository.findByrealCompany(companyName);
        List<User> filtered = users.stream().filter(user -> user.getRole().equalsIgnoreCase("ADMIN") && !user.getIsDeleted()).toList();
        return filtered.stream().map(User::getUsername).toList();
    }

    public boolean userExists(String username) {
        return userRepository.findByUsername(username) != null;
    }

    public List<User> getAllUsers(String realCompany) {
        return userRepository.findByrealCompany(realCompany);
    }

    public User getUsernameAndIsDeleted(final String username, final Boolean deleted) {
        log.info("Retrieved user by username: {} and isDeleted: {}", username, deleted);
        User user = userRepository.findByUsernameAndIsDeleted(username, deleted);
        if (user == null) {
            throw new CustomDataException("USER_NOT_EXISTS", null, HttpStatus.NOT_FOUND);
        }
        log.info("Fetched user details: {}", user);
        return user;
    }
}