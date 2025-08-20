package com.example.sms;


import com.example.sms.client.OrderClient;
import com.example.sms.dto.ResponseDTO;
import com.example.sms.dto.ShipmentDTO;
import com.example.sms.dto.ShipmentRequestDTO;
import com.example.sms.entity.Shipment;
import com.example.sms.enums.ShipmentStatus;
import com.example.sms.repository.ShipmentRepository;
import com.example.sms.service.ShipmentManagementServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.example.sms.enums.ShipmentStatus.SHIPPED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class ShipmentTestsSuccess {

    @Mock
    private OrderClient orderClient;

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
        assertEquals(orderId, returnedShipment.getOrderId());
        assertEquals(ShipmentStatus.OUT_FOR_DELIVERY, returnedShipment.getShipmentStatus());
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
        assertEquals(orderId, returned.getOrderId());
        assertEquals(ShipmentStatus.OUT_FOR_DELIVERY, returned.getShipmentStatus());
    }
   @Test
    public void getShipmentDetailsById(){
        UUID shipmentId=UUID.randomUUID();
        Shipment shipment=new Shipment();
        shipment.setShipmentId(shipmentId);
        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(shipment));
        ResponseDTO responseDTO=shipmentService.getShipmentDetailsById(shipmentId);
        ShipmentDTO returned =(ShipmentDTO) responseDTO.getData();
        assertEquals(shipmentId,returned.getShipmentId());
   }
    @Test
    public void updateShipmentStatusById() {
        UUID shipmentId = UUID.randomUUID();
        String shipmentStatus = "SHIPPED";

        Shipment shipment = new Shipment();
        shipment.setShipmentId(shipmentId);
        shipment.setShipmentStatus(ShipmentStatus.DELIVERED);

        //when(shipmentRepository.findById(UUID.randomUUID())).thenReturn(Optional.of(shipment));
        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(shipment));
        //when(shipmentRepository.save(any(Shipment.class))).thenReturn(shipment);
        ResponseDTO responseDTO = shipmentService.updateShipmentStatusById(shipmentId, shipmentStatus);
        System.out.println(responseDTO.getMessage());
        assertNotNull(responseDTO);
        assertEquals(HttpStatus.OK, responseDTO.getStatus());

        //verify(shipmentRepository).findAll();
        verify(shipmentRepository,times(1)).findById(shipmentId);
        verify(shipmentRepository).save(shipment);
    }

    @Test
    public void deleteShipmentById_whenShipmentNotFound_returnsNotFoundResponse() {
        // Arrange
        UUID shipmentId = UUID.randomUUID();

        // Simulate shipment not found
        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.empty());

        // Act
        ResponseDTO response = shipmentService.deleteShipmentById(shipmentId);

        // Assert
        assertNotNull(response);
        assertEquals("Shipment with ID " + shipmentId + " not found", response.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatus());

        // Ensure delete was NOT called
        verify(shipmentRepository, never()).delete(any());
    }

    @Test
    public void cancelShipmentByOrderId_shouldCancelShipmentSuccessfully() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        Shipment shipment = new Shipment();
        shipment.setOrderId(orderId);
        shipment.setShipmentStatus(ShipmentStatus.SHIPPED); // Original status

        when(shipmentRepository.findByOrderId(orderId)).thenReturn(Optional.of(shipment));
        when(shipmentRepository.save(any(Shipment.class))).thenReturn(shipment);


        ResponseDTO response = shipmentService.cancelShipmentByOrderId(orderId);


        assertNotNull(response);
        assertEquals("Shipment cancelled successfully", response.getMessage());
        assertEquals(HttpStatus.OK, response.getStatus());

        // Assert that the returned data is the same shipment with CANCELLED status
        Shipment returnedShipment = (Shipment) response.getData();
        assertNotNull(returnedShipment);
        assertEquals(orderId, returnedShipment.getOrderId());
        assertEquals(ShipmentStatus.CANCELLED, returnedShipment.getShipmentStatus());

        // Verify repository interactions
        verify(shipmentRepository).findByOrderId(orderId);
        verify(shipmentRepository).save(any(Shipment.class));
    }

    @Test
    public void getAllShipmentDetails() {

        Shipment shipment = new Shipment();
        shipment.setShipmentId(UUID.randomUUID());
        shipment.setOrderId(UUID.randomUUID());
        shipment.setShipmentDate(LocalDateTime.now());
        shipment.setShipmentStatus(ShipmentStatus.SHIPPED);
        shipment.setEstimatedArrival(LocalDateTime.now().plusDays(3));
        shipment.setShippedToAddress("123 Test St");
        shipment.setCreatedAt(LocalDateTime.now());
        shipment.setUpdatedAt(LocalDateTime.now());

        List<Shipment> shipmentList = Collections.singletonList(shipment);


        when(shipmentRepository.findAll()).thenReturn(shipmentList);
        ResponseDTO response = shipmentService.getAllShipmentDetails();

        // Assert
        assertNotNull(response);
        assertEquals("All shipment details fetched successfully", response.getMessage());
        assertEquals(HttpStatus.OK, response.getStatus());

        // Check the returned data is a list of ShipmentDTO
        List<?> data = (List<?>) response.getData();
        assertNotNull(data);
        assertEquals(1, data.size());

        ShipmentDTO dto = (ShipmentDTO) data.get(0);
        assertEquals(shipment.getShipmentId(), dto.getShipmentId());
        assertEquals(shipment.getOrderId(), dto.getOrderId());
        assertEquals(shipment.getShipmentStatus(), dto.getShipmentStatus());

        // Verify repository interaction
        verify(shipmentRepository).findAll();
    }


}
