package com.gl.orderservice.client;

import com.gl.orderservice.config.FeignClientConfig;
import com.gl.orderservice.dto.ResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import java.util.UUID;

@FeignClient(
        name = "cart",
        url = "http://localhost:8081",
        configuration = FeignClientConfig.class
)
public interface CartClient {

    @PutMapping("/cart/empty-cart/{uid}")
    ResponseEntity<ResponseDTO> emptyCart(@PathVariable UUID uid);
}
