package com.erensungu.financial_analysis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // Zamanlayıcıyı
public class FinancialAnalysisApplication {

	public static void main(String[] args) {
		SpringApplication.run(FinancialAnalysisApplication.class, args);
	}
}