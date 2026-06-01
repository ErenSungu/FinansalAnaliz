package com.erensungu.financial_analysis.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tbVarliklar")
@Data
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "sembol", nullable = false, unique = true)
    private String symbol;

    @Column(name = "ad", nullable = false)
    private String name;

    @Column(name = "tur", nullable = false)
    private String type;

    @Column(name = "market")
    private String market;

    @Column(name = "para_birimi")
    private String currency;

    @Column(name = "guncel_fiyat")
    private BigDecimal currentPrice;

    @Column(name = "son_guncelleme")
    private LocalDateTime lastUpdated;

}
