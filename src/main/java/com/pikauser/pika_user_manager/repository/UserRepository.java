package com.pikauser.pika_user_manager.repository;

import com.pikauser.pika_user_manager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    User findByUsername(String username);
    List<User> findByrealCompany(String realCompany);
    User findByUsernameAndIsDeleted(String username, Boolean deleted);

}