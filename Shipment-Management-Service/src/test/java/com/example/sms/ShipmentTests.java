package com.example.sms;


import com.example.sms.dto.ResponseDTO;
import com.example.sms.dto.ShipmentDTO;
import com.example.sms.dto.ShipmentRequestDTO;
import com.example.sms.entity.Shipment;
import com.example.sms.enums.ShipmentStatus;
import com.example.sms.exception.ShipmentManagementServiceException;
import com.example.sms.repository.ShipmentRepository;
import com.example.sms.service.ShipmentManagementServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class ShipmentTests {

    @Mock
    private ShipmentRepository shipmentRepository;

    @InjectMocks
    private ShipmentManagementServiceImpl shipmentService;

    @Test
    public void testStartShipment() {
        UUID orderId = UUID.randomUUID();
        String address = "123 Main Street";

        ShipmentRequestDTO shipmentRequestDTO = new ShipmentRequestDTO(orderId, address);

        Shipment mockShipment = new Shipment();
        mockShipment.setOrderId(orderId);
        mockShipment.setShippedToAddress(address);
        mockShipment.setShipmentStatus(ShipmentStatus.OUT_FOR_DELIVERY);

        when(shipmentRepository.save(any(Shipment.class))).thenReturn(mockShipment);

        ResponseDTO response = shipmentService.addShipmentDetails(shipmentRequestDTO);

        Shipment returnedShipment = (Shipment) response.getData();
        Assertions.assertEquals(orderId, returnedShipment.getOrderId());
        Assertions.assertEquals(ShipmentStatus.OUT_FOR_DELIVERY, returnedShipment.getShipmentStatus());
    }

    @Test
    public void testGetShipmentByOrderId() {
        UUID orderId = UUID.randomUUID();

        Shipment shipment = new Shipment();
        shipment.setOrderId(orderId);
        shipment.setShippedToAddress("456 Park Avenue");
        shipment.setShipmentStatus(ShipmentStatus.OUT_FOR_DELIVERY);

        when(shipmentRepository.findById(orderId)).thenReturn(Optional.of(shipment));

        ResponseDTO response = shipmentService.getShipmentDetailsById(orderId);

        ShipmentDTO returned = (ShipmentDTO) response.getData();
        Assertions.assertEquals(orderId, returned.getOrderId());
        Assertions.assertEquals(ShipmentStatus.OUT_FOR_DELIVERY, returned.getShipmentStatus());
    }


}
