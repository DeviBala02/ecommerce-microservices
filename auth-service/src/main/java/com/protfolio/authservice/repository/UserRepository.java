package com.protfolio.authservice.repository;

import com.protfolio.authservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByUsername(String username) ;
    boolean existsByUsername(String username);


}
