package com.shopsphere.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Getter
@Setter
@Builder
@Entity
@Table(name = "roles")
@NoArgsConstructor
@AllArgsConstructor
public class Role extends BaseEntity{


    @Column(nullable = false, unique = true, length = 50)
    private String name;
    @Column(nullable = false)
    private String description;
}
