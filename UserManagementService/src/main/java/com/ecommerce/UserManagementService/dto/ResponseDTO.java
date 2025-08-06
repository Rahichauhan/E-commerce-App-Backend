package com.ecommerce.UserManagementService.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Getter
@Setter
public class ResponseDTO {
    private String message;
    private Object data;
    private HttpStatus status;
    private LocalDateTime timestamp;
}
