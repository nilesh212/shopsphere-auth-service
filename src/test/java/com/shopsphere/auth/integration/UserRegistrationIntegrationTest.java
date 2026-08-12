package com.shopsphere.auth.integration;

import com.shopsphere.auth.dto.request.UserRegistrationRequest;
import com.shopsphere.auth.entity.User;
import com.shopsphere.auth.repository.UserRepository;
import com.shopsphere.auth.repository.UserRoleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
public class UserRegistrationIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName(
            "Should register user successfully when request is valid"
    )
    void shouldRegisterUserSuccessfully_WhenRequestIsValid() throws Exception {
        // ============================
        // Arrange
        // ============================

        UserRegistrationRequest request = buildRegistrationRequest();

        String json = toJson(request);

        // ============================
        // Act + Assert (HTTP)
        // ============================

        register(json)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered successfully."))
                .andExpect(jsonPath("$.userId").exists());

        // ============================
        // Assert (Database)
        // ============================

        User savedUser = userRepository.findByEmail(request.getEmail())
                .orElseThrow(
                        ()->new AssertionError("Expected registered user to exist in the database."));

        assertEquals(request.getFirstName(),savedUser.getFirstName());
        assertEquals(request.getLastName(),savedUser.getLastName());
        assertEquals(request.getEmail(),savedUser.getEmail());
        assertEquals(request.getPhoneNumber(),savedUser.getPhoneNumber());

        // Password should never be stored in plain text
        assertNotEquals(request.getPassword(), savedUser.getPassword());

        // Match Encoded password
        assertTrue(
                passwordEncoder.matches(
                        request.getPassword(),
                        savedUser.getPassword()
                )
        );

        // Verify UserRole mapping
        assertTrue(
                userRoleRepository.existsByUser(savedUser),
                "UserRole mapping should exist."
        );
    }

    @Test
    @DisplayName(
            "Should return 409 Conflict when email already exists"
    )
    void shouldReturn409Conflict_WhenEmailAlreadyExists() throws Exception{
        // ============================
        // Arrange
        // ============================

        UserRegistrationRequest request = buildRegistrationRequest();

        String json = toJson(request);

        // ============================
        // Act + Assert (HTTP)
        // ============================

        register(json)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered successfully."))
                .andExpect(jsonPath("$.userId").exists());

        UserRegistrationRequest duplicateEmailRequest = UserRegistrationRequest.builder()
                .firstName("Test")
                .lastName("Test2")
                .email(request.getEmail())
                .phoneNumber("9364705812")
                .password("Password@123")
                .build();

        String json1 = toJson(duplicateEmailRequest);

        register(json1)
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Email already exists."))
                .andExpect(jsonPath("$.path").value("/auth/v1/auth/register"));

    }

    @Test
    @DisplayName(
            "Should return 409 Conflict when phone number already exists"
    )
    void shouldReturn409Conflict_WhenPhoneNumberAlreadyExists() throws Exception{
        // ============================
        // Arrange
        // ============================

        UserRegistrationRequest request = buildRegistrationRequest();

        String json = toJson(request);

        // ============================
        // Act + Assert (HTTP)
        // ============================

        register(json)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("User registered successfully."))
                .andExpect(jsonPath("$.userId").exists());

        UserRegistrationRequest duplicatePhoneNumberRequest = UserRegistrationRequest.builder()
                .firstName("Test")
                .lastName("xyz")
                .email("Testxyz@email.com")
                .phoneNumber(request.getPhoneNumber())
                .password("Password@123")
                .build();

        String json1 = toJson(duplicatePhoneNumberRequest);

        register(json1)
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Phone Number already exists."))
                .andExpect(jsonPath("$.path").value("/auth/v1/auth/register"));

    }

    @Test
    @DisplayName(
            "Should show bad request when validation error"
    )
    void shouldShowBadRequest_WhenValidationError() throws Exception{

        // ============================
        // Arrange
        // ============================

        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("johntest.com")
                .phoneNumber("2876543210")
                .password("word123")
                .build();

        String json = toJson(request);

        // ============================
        // Act + Assert (HTTP)
        // ============================

        register(json)
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation Failed."))
                .andExpect(jsonPath("$.path").value("/auth/v1/auth/register"))
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.phoneNumber").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    private UserRegistrationRequest buildRegistrationRequest(){
        return UserRegistrationRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@test.com")
                .phoneNumber("9876543210")
                .password("Password@123")
                .build();
    }

    private ResultActions register(String json) throws Exception{
       return mockMvc.perform(
                post("/auth/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json)
        );
    }

    private String toJson(Object object) throws Exception {
        return objectMapper.writeValueAsString(object);
    }
}
