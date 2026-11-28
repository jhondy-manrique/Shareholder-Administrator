package com.clinicamedicalduarte.sociospro.companies.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name= "tax_id", nullable = false, unique = true)
    private String taxId;

    @Column(name= "total_shares", nullable = false)
    private Long totalShares;

    @Column()
    private String address;

    @Column()
    private String phone;

    @Column()
    private String email;

    @Column(name= "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name= "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name= "updated_at", nullable = false)
    private Instant updatedAt;


    public Company(String name, String taxId, Long totalShares, String address, String phone, String email){
        this.name = name;
        this.taxId = taxId;
        this.totalShares = totalShares;
        this.address = address;
        this.phone = phone;
        this.email = email;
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
