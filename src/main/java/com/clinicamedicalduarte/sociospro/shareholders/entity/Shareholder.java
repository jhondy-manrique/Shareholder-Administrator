package com.clinicamedicalduarte.sociospro.shareholders.entity;

import com.clinicamedicalduarte.sociospro.companies.entity.Company;
import com.clinicamedicalduarte.sociospro.users.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "shareholders")
public class Shareholder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JoinColumn(name = "user_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @JoinColumn(name = "company_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private Company company;

    @Column(nullable = false)
    private Long shares;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name= "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name= "updated_at", nullable = false)
    private Instant updatedAt;

    public Shareholder(User user, Company company, Long shares){
        this.user = user;
        this.company = company;
        this.shares = shares;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
