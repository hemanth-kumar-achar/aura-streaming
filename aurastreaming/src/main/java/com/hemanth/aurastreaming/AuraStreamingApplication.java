package com.hemanth.aurastreaming;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AuraStreamingApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuraStreamingApplication.class, args);
	}

}
