package com.customer.ticket_support;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class TicketSupportApplication {

	public static void main(String[] args) {
		SpringApplication.run(TicketSupportApplication.class, args);
	}

}
