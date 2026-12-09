package com.clinicamedicalduarte.sociospro.users.entity;

import com.clinicamedicalduarte.sociospro.auth.entity.RefreshToken;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Setter
@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "refresh_tokens",
            referencedColumnName = "user_id"
    )
    private List<RefreshToken> refreshTokens = new ArrayList<>();

    public User(String email, boolean isActive, String password, Set<Role> roles, String username) {
        this.email = email;
        this.isActive = isActive;
        this.password = password;
        this.roles = roles;
        this.username = username;
    }

}

