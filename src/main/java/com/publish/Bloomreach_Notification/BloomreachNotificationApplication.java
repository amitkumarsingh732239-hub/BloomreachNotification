package com.publish.Bloomreach_Notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BloomreachNotificationApplication {

	public static void main(String[] args) {
		SpringApplication.run(BloomreachNotificationApplication.class, args);
	}
}
