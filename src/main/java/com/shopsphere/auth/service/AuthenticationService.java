package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.request.LoginRequest;
import com.shopsphere.auth.dto.response.LoginResponse;

public interface AuthenticationService {
    LoginResponse login(LoginRequest loginRequest);
}
