package com.example.sms.controller;

import com.example.sms.dto.ResponseDTO;
import com.example.sms.dto.ShipmentDTO;
import com.example.sms.dto.ShipmentRequestDTO;
import com.example.sms.exception.ShipmentManagementServiceException;
import com.example.sms.service.ShipmentManagementService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/shipment")
@Validated
@CrossOrigin(origins = "*")
public class ShipmentManagementServiceController {

    @Autowired
    private ShipmentManagementService shipmentManagementService;

//    @PostMapping("/addShipmentDetails")
//    public ResponseEntity<ResponseDTO> addShipmentDetails(@RequestBody @Valid ShipmentRequestDTO shipmentRequestDTO)
//            throws ShipmentManagementServiceException {
//        return ResponseEntity.ok(shipmentManagementService.addShipmentDetails(shipmentRequestDTO));
//    }

    @GetMapping("/fetchShipmentDetails/{id}")
    public ResponseEntity<ResponseDTO> getShipmentDetails(@PathVariable @NotNull(message = "ID must not be null") UUID id)
            throws ShipmentManagementServiceException {
        return ResponseEntity.ok(shipmentManagementService.getShipmentDetailsById(id));
    }

    @GetMapping("/fetchShipmentDetails/order/{orderId}")
    public ResponseEntity<ResponseDTO> fetchShipmentDetailsByOrderId(@PathVariable @NotNull UUID orderId)
            throws ShipmentManagementServiceException {
        return ResponseEntity.ok(shipmentManagementService.fetchShipmentDetailsByOrderId(orderId));
    }

    @PutMapping("/updateShippingStatus/{id}")
    public ResponseEntity<ResponseDTO> updateShippingStatus(
            @PathVariable @NotNull(message = "ID must not be null") UUID id,
            @RequestParam @NotBlank(message = "Shipment status must not be blank") String shipmentStatus)
            throws ShipmentManagementServiceException {
        return ResponseEntity.ok(shipmentManagementService.updateShipmentStatusById(id, shipmentStatus));
    }

    @DeleteMapping("/deleteShipping/{id}")
    public ResponseEntity<ResponseDTO> deleteShipping(@PathVariable @NotNull(message = "ID must not be null") UUID id)
            throws ShipmentManagementServiceException {
        return ResponseEntity.ok(shipmentManagementService.deleteShipmentById(id));
    }

//    @PutMapping("/cancelShipment/{orderId}")
//    public ResponseEntity<ResponseDTO> cancelShipment(@PathVariable UUID orderId) {
//        return ResponseEntity.ok(shipmentManagementService.cancelShipmentByOrderId(orderId));
//    }
    @GetMapping("/fetchAllShipment")public ResponseEntity<ResponseDTO>fetchAllShipments(){
        return ResponseEntity.ok(shipmentManagementService.getAllShipmentDetails());
    }
}
