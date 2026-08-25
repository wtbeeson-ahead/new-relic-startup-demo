package com.ahead.newrelictest.complex;

import com.ahead.newrelictest.complex.config.LoggingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableConfigurationProperties(LoggingProperties.class)
public class BootComplexApplication {

	public static void main(String[] args) {
		SpringApplication.run(BootComplexApplication.class, args);
	}

}
