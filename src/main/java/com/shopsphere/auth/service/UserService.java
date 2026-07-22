package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.request.UserRegistrationRequest;

public interface UserService {
    public String register(UserRegistrationRequest request);
}
