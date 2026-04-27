package com.devanshu.crimeops_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CrimeopsBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(CrimeopsBackendApplication.class, args);
	}
}