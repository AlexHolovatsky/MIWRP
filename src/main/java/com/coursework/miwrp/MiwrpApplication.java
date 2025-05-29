package com.coursework.miwrp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = "com.coursework.miwrp.models")
public class MiwrpApplication {

	public static void main(String[] args) {
		SpringApplication.run(MiwrpApplication.class, args);
	}

}
