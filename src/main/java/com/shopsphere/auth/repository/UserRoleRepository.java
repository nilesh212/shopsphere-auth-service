package com.shopsphere.auth.repository;

import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole,Long> {
    boolean existsByUser(User user);
}
