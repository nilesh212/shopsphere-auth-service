package com.shopsphere.auth.repository;

import com.shopsphere.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

// @REpository not needed as JPARepository takes care of it.
public interface UserRepository extends JpaRepository<User,Long> {

        Optional<User> findByEmail(String email);
        Optional<User> findByUuid(UUID uuid);
        boolean existsByEmail(String email);
        boolean existsByPhoneNumber(String phoneNumber);

}

