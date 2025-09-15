package com.ecom.cartmanagementservice;

import com.ecom.cartmanagementservice.util.AuthenticationExceptionHandler;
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

	@Bean
	public AuthenticationExceptionHandler getauthenticationExceptionHandler(){
		return new AuthenticationExceptionHandler();
	}

	public static void main(String[] args) {
		SpringApplication.run(CartManagementService.class, args);
	}

}
