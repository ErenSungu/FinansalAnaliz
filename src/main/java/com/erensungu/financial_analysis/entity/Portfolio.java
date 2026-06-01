package com.erensungu.financial_analysis.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbPortfoy")
@Data

public class Portfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "baslik", nullable = false)
    private String name;

    @Column(name = "olusturma_tarihi")
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "kullanici_id", nullable = false)
    private User user;

}
