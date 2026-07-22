package com.shopsphere.auth.entity;

import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Builder
@Entity
@Table(name = "user_roles")
public class UserRole extends BaseEntity{
//    @Column(nullable = false)
// N + 1 Problem
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false)
    private User user;
//    @Column(nullable = false)
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "role_id", nullable = false)
    private Role role;

    /**
     * Issue 1 (Very Important)
     *
     * You wrote:
     *
     * @Column(nullable = false)
     * private User user;
     *
     * ❌ This is incorrect.
     *
     * @Column is only for primitive/simple fields like:
     *
     * String
     * Integer
     * Boolean
     * LocalDateTime
     * UUID
     *
     * User is another entity, not a database column.
     */
}
