package com.ecom.cartmanagementservice.client;

import com.ecom.cartmanagementservice.dto.ResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "order",url = "http://localhost:8081")
public interface OrderClient {

    @GetMapping("/order")
    public ResponseEntity<ResponseDTO> Order();
}
