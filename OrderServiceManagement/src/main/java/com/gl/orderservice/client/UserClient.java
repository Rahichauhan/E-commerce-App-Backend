package com.gl.orderservice.client;



import com.gl.orderservice.dto.ResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "userService",url = "http://localhost:8090")
public interface UserClient {

    @GetMapping("/verify/{userEmail}/{role}")
    public ResponseEntity<ResponseDTO> verifyUser(@PathVariable String userEmail, @PathVariable String role);
}
