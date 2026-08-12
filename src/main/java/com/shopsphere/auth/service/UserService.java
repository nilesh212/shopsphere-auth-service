package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.request.UserRegistrationRequest;
import com.shopsphere.auth.dto.response.UserRegistrationResponse;

public interface UserService {
    public UserRegistrationResponse register(UserRegistrationRequest request);
}
