package com.utsem.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DispensadorAguaApplication {

	public static void main(String[] args) {
		SpringApplication.run(DispensadorAguaApplication.class, args);
	}

}
