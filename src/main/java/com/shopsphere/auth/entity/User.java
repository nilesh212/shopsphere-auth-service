package com.shopsphere.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User extends BaseEntity{

    @Column(length = 50, nullable = false)
    private String firstName;

    @Column( length = 50)
    private String lastName;

    @Column( nullable = false, unique = true)
    private String email;

    @Column( nullable = false, unique = true, length = 20)
    private String phoneNumber;

    @Column( nullable = false)
    private String password;
// Below are server-managed fields
    @Builder.Default
    @Column( nullable = false)
    private Boolean isEnabled = true;

    @Builder.Default
    @Column( nullable = false)
    private Boolean isAccountNonLocked = true;

    @Builder.Default
    @Column( nullable = false)
    private Boolean isEmailVerified = false;

    private LocalDateTime lastLogin;

    // Kakashi said this field will be implemented later
//    @Column()
//    private String version;
}
