package com.ahead.newrelictest.medium;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BootMediumApplication {

	public static void main(String[] args) {
		SpringApplication.run(BootMediumApplication.class, args);
	}

}
