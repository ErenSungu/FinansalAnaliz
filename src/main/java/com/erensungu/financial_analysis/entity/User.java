package com.erensungu.financial_analysis.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbKullanicilar")
@Data

public class User {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "e_posta", nullable = false, unique = true)
    private String email;

    @Column(name = "sifre", nullable = false)
    private String password;

    @Column(name = "ad", nullable = false)
    private String firstName;

    @Column(name = "soyad", nullable = false)
    private String lastName;

    @Column(name = "kayit_tarihi")
    private  LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "aktif_mi")
    private boolean isActive = true;

}
