package com.careercompass.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CareerCompassApplication {

    public static void main(String[] args) {
        SpringApplication.run(CareerCompassApplication.class, args);
        System.out.println("===================================");
        System.out.println("CareerCompass Backend is running!");
        System.out.println("API Base URL: http://localhost:8080/api");
        System.out.println("===================================");
    }
}