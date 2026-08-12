package com.shopsphere.auth.service;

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
import com.shopsphere.auth.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserRoleRepository userRoleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private UserRegistrationRequest buildRegistrationRequest(){
        return UserRegistrationRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@test.com")
                .phoneNumber("9876543210")
                .password("Password@123")
                .build();
    }


    @Test
    void shouldRegisterUserSuccessfully(){
        // ============================
        // Arrange
        // ============================
        UserRegistrationRequest request = buildRegistrationRequest();

        Role role = new Role();

        role.setName(RoleConstants.ROLE_USER);

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail(request.getEmail());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        ArgumentCaptor<UserRole> userRoleArgumentCaptor = ArgumentCaptor.forClass(UserRole.class);

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);

        when(userRepository.existsByPhoneNumber(request.getPhoneNumber())).thenReturn(false);

        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(roleRepository.findByName(RoleConstants.ROLE_USER)).thenReturn(Optional.of(role));

        // ============================
        // Act
        // ============================

        UserRegistrationResponse response = userService.register(request);

        // ============================
        // Assert
        // ============================

        assertEquals(savedUser.getUuid(),response.userId());
        assertEquals("User registered successfully.",response.message());

        verify(userRepository).existsByEmail(request.getEmail());

        verify(userRepository).existsByPhoneNumber(request.getPhoneNumber());

        verify(passwordEncoder).encode(request.getPassword());

        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();

        assertEquals(request.getFirstName(),capturedUser.getFirstName());
        assertEquals(request.getLastName(), capturedUser.getLastName());
        assertEquals(request.getEmail(), capturedUser.getEmail());
        assertEquals(request.getPhoneNumber(), capturedUser.getPhoneNumber());
        assertEquals("encodedPassword", capturedUser.getPassword());

        verify(roleRepository).findByName(RoleConstants.ROLE_USER);

        verify(userRoleRepository).save(userRoleArgumentCaptor.capture());
        UserRole capturedUserRole = userRoleArgumentCaptor.getValue();
        assertSame(capturedUserRole.getUser(),savedUser);
        assertSame(capturedUserRole.getRole(),role);

        verifyNoMoreInteractions(
                userRepository,
                roleRepository,
                userRoleRepository,
                passwordEncoder
        );
    /**
     * 2. verify(...)
     * Means
     * "I don't care what it returns.
     * Just prove that this method was called."
      */

    }

    @Test
    void shouldThrowDuplicateEmailException_WhenEmailAlreadyExists(){
        // ============================
        // Arrange
        // ============================
        UserRegistrationRequest request = buildRegistrationRequest();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);


        // ============================
        // Act + Assert
        // ============================

        DuplicateEmailException exception =
                assertThrows(
                        DuplicateEmailException.class,
                        ()->userService.register(request)
                );

        assertEquals("Email already exists.",exception.getMessage());

        verify(userRepository).existsByEmail(request.getEmail());

        verify(userRepository,never()).existsByPhoneNumber(request.getPhoneNumber());

        verify(passwordEncoder,never()).encode(request.getPassword());

        verify(userRepository,never()).save(any(User.class));

        verify(roleRepository,never()).findByName(RoleConstants.ROLE_USER);

        verify(userRoleRepository,never()).save(any(UserRole.class));

        verifyNoMoreInteractions(
                userRepository,
                roleRepository,
                userRoleRepository,
                passwordEncoder
        );
    }

    @Test
    void shouldThrowDuplicatePhoneNumberException_WhenPhoneNumberAlreadyExists(){
        // ============================
        // Arrange
        // ============================
        UserRegistrationRequest request = buildRegistrationRequest();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);

        when(userRepository.existsByPhoneNumber(request.getPhoneNumber())).thenReturn(true);

        // ============================
        // Act + Assert
        // ============================

        DuplicatePhoneNumberException exception =
                assertThrows(
                        DuplicatePhoneNumberException.class,
                        ()->userService.register(request)
                );

        assertEquals("Phone Number already exists.",exception.getMessage());

        verify(userRepository).existsByEmail(request.getEmail());

        verify(userRepository).existsByPhoneNumber(request.getPhoneNumber());

        verify(passwordEncoder,never()).encode(request.getPassword());

        verify(userRepository,never()).save(any(User.class));

        verify(roleRepository,never()).findByName(RoleConstants.ROLE_USER);

        verify(userRoleRepository,never()).save(any(UserRole.class));

        verifyNoMoreInteractions(
                userRepository,
                roleRepository,
                userRoleRepository,
                passwordEncoder
        );
    }

    @Test
    void shouldThrowResourceNotFoundException_WhenDefaultRoleNotFound(){
        // ============================
        // Arrange
        // ============================
        UserRegistrationRequest request = buildRegistrationRequest();

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setEmail(request.getEmail());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);

        when(userRepository.existsByPhoneNumber(request.getPhoneNumber())).thenReturn(false);

        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(roleRepository.findByName(RoleConstants.ROLE_USER)).thenReturn(Optional.empty());


        // ============================
        // Act + Assert
        // ============================

        ResourceNotFoundException exception =
                assertThrows(
                        ResourceNotFoundException.class,
                        ()->userService.register(request)
                );

        assertEquals("Default role not found.",exception.getMessage());

        verify(userRepository).existsByEmail(request.getEmail());

        verify(userRepository).existsByPhoneNumber(request.getPhoneNumber());

        verify(passwordEncoder).encode(request.getPassword());

        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();

        assertEquals(request.getFirstName(),capturedUser.getFirstName());
        assertEquals(request.getLastName(), capturedUser.getLastName());
        assertEquals(request.getEmail(), capturedUser.getEmail());
        assertEquals(request.getPhoneNumber(), capturedUser.getPhoneNumber());
        assertEquals("encodedPassword", capturedUser.getPassword());

        verify(roleRepository).findByName(RoleConstants.ROLE_USER);

        verify(userRoleRepository,never()).save(any(UserRole.class));

        verifyNoMoreInteractions(
                userRepository,
                roleRepository,
                userRoleRepository,
                passwordEncoder
        );
    }


}
