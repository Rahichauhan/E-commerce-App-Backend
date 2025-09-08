package com.gl.ChatServer;

import com.gl.ChatServer.util.AuthenticationExceptionHandler;
import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
@EnableFeignClients
public class ChatServerApplication {

	@Bean
	public AuthenticationExceptionHandler getauthenticationExceptionHandler(){
		return new AuthenticationExceptionHandler();
	}

	@Bean
	public ModelMapper getModelMapper(){
		return new ModelMapper();
	}

	public static void main(String[] args) {
		SpringApplication.run(ChatServerApplication.class, args);
	}

}
