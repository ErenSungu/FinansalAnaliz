package com.erensungu.financial_analysis.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbIslemler")
@Data
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "portfoy_id", nullable = false)
    private Portfolio portfolio;

    @ManyToOne
    @JoinColumn(name = "varlik_id", nullable = false)
    private Asset asset;

    @Column(name = "islem_turu", nullable = false)
    private String type;

    @Column(name = "miktar", nullable = false)
    private BigDecimal quantity;

    @Column(name = "birim_fiyat", nullable = false)
    private BigDecimal price;

    @Column(name = "islem_tarihi")
    private LocalDateTime transactionDate = LocalDateTime.now();
}