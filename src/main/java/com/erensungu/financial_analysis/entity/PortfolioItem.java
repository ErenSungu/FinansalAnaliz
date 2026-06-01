package com.erensungu.financial_analysis.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "tbPortfoyVarliklari")
@Data
public class PortfolioItem {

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

    @Column(name = "toplam_adet", nullable = false)
    private BigDecimal totalQuantity;

    @Column(name = "ortalama_maliyet", nullable = false)
    private BigDecimal averageCost;
}