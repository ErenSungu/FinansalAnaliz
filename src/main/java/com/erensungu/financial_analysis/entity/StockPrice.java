package com.erensungu.financial_analysis.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_prices")
@Data
public class StockPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String symbol;
    private Double price;
    private String currency;
    private String companyName;
    private LocalDateTime recordDate; // Verinin kaydedildiği tarih/saat
}