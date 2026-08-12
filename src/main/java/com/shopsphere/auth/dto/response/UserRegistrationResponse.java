package com.shopsphere.auth.dto.response;

import java.util.UUID;

public record UserRegistrationResponse(UUID userId, String message) {}
