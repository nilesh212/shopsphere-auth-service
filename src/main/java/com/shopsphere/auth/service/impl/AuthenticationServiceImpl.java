package com.shopsphere.auth.service.impl;

import com.shopsphere.auth.dto.request.LoginRequest;
import com.shopsphere.auth.dto.response.LoginResponse;
import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.exception.ResourceNotFoundException;
import com.shopsphere.auth.repository.UserRepository;
import com.shopsphere.auth.service.AuthenticationService;
import com.shopsphere.auth.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow(
                ()-> new ResourceNotFoundException("Incorrect email and password")
        );

        if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())){
            throw new ResourceNotFoundException("Incorrect email and password");
        }

        String jwtToken = jwtService.generateToken();

        long expiresIn = jwtService.getExpirationTime()/1000; // In seconds

        LoginResponse response = new LoginResponse(jwtToken,"Bearer", expiresIn);

        return response;
    }
}
