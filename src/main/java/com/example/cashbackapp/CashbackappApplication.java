package com.example.cashbackapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CashbackappApplication {

	public static void main(String[] args) {
		SpringApplication.run(CashbackappApplication.class, args);
		System.out.println("Go to the http://localhost:8080");
	}

}
