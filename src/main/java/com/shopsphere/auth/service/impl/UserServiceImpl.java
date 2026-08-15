package com.shopsphere.auth.service.impl;

import com.shopsphere.auth.constants.RoleConstants;
import com.shopsphere.auth.dto.request.UserRegistrationRequest;
import com.shopsphere.auth.dto.response.UserRegistrationResponse;
import com.shopsphere.auth.entity.Role;
import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.entity.UserRole;
import com.shopsphere.auth.exception.DuplicateEmailException;
import com.shopsphere.auth.exception.DuplicatePhoneNumberException;
import com.shopsphere.auth.exception.ResourceNotFoundException;
import com.shopsphere.auth.repository.RoleRepository;
import com.shopsphere.auth.repository.UserRepository;
import com.shopsphere.auth.repository.UserRoleRepository;
import com.shopsphere.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

  private final  UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final UserRoleRepository userRoleRepository;
  private final  PasswordEncoder passwordEncoder;


    @Override
    @Transactional
    public UserRegistrationResponse register(UserRegistrationRequest request) {
        /**
         * Validate the uniqueness of Email and Phone Number.
         * Encrypt password
         *
         *
         */
        // Validation
        boolean existsEmail = userRepository.existsByEmail(request.getEmail());

        if(existsEmail){
            throw new DuplicateEmailException("Email already exists.");
        }

        boolean existsPhoneNumber = userRepository.existsByPhoneNumber(request.getPhoneNumber());

        if(existsPhoneNumber){
            throw new DuplicatePhoneNumberException("Phone Number already exists.");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();


       user = userRepository.save(user);

       Role role = roleRepository.findByName(RoleConstants.ROLE_USER).orElseThrow(()->
           new ResourceNotFoundException("Default role not found.")
       );


           UserRole userRole = new UserRole();

           userRole.setUser(user);
           userRole.setRole(role);

           userRoleRepository.save(userRole);

        return new UserRegistrationResponse(user.getUuid(),"User registered successfully.");
    }
}
