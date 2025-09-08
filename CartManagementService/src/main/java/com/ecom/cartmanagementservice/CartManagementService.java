package com.ecom.cartmanagementservice;

import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.ui.ModelMap;

@SpringBootApplication
@EnableFeignClients
public class CartManagementService {

	@Bean
	public ModelMapper getMapper(){
		return new ModelMapper();
	}

	public static void main(String[] args) {
		SpringApplication.run(CartManagementService.class, args);
	}

}
