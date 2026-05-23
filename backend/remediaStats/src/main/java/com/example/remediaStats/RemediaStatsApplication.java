package com.example.remediaStats;

import com.example.remediaStats.service.MedicamentFilterService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RemediaStatsApplication {

	public static void main(String[] args) {
		SpringApplication.run(RemediaStatsApplication.class, args);
	}

	@Bean
	public CommandLineRunner run(MedicamentFilterService medicamentFilterService) {
		return args -> medicamentFilterService.afiseazaDoarMedicamenteleCuCodValid();
	}
}