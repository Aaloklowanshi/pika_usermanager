package com.pikauser.pika_user_manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class PikaUserManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(PikaUserManagerApplication.class, args);
	}

}
