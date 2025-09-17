package com.ecommerce.UserManagementService;

import com.ecommerce.UserManagementService.util.AuthenticationExceptionHandler;
import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
@EnableFeignClients
@EnableDiscoveryClient
public class UserManagementServiceApplication {

	@Bean
	public AuthenticationExceptionHandler getauthenticationExceptionHandler(){
		return new AuthenticationExceptionHandler();
	}

	@Bean
	public ModelMapper getmodelMapper(){
		return new ModelMapper();
	}

	@Bean
	public BCryptPasswordEncoder getPasswordEncoder(){
		return new BCryptPasswordEncoder(12);
	}

	public static void main(String[] args) {
		SpringApplication.run(UserManagementServiceApplication.class, args);
	}

}
