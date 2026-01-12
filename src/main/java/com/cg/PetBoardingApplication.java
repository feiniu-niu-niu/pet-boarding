package com.cg;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@MapperScan("com.cg.mapper")
@ComponentScan(basePackages = {"com.cg", "com.cg.config"})
@SpringBootApplication
@EnableScheduling
public class PetBoardingApplication {

	public static void main(String[] args) {
		SpringApplication.run(PetBoardingApplication.class, args);
	}

}
