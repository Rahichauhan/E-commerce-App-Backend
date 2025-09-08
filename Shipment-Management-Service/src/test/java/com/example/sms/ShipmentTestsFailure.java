package com.example.sms;

import com.example.sms.dto.ResponseDTO;
import com.example.sms.entity.Shipment;
import com.example.sms.enums.ShipmentStatus;
import com.example.sms.repository.ShipmentRepository;
import com.example.sms.service.ShipmentManagementServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShipmentTestsFailure {

    @Mock
    private ShipmentRepository shipmentRepository;

    @InjectMocks
    private ShipmentManagementServiceImpl shipmentService;

    // 1. Failure test for getShipmentDetailsById when shipment is not found
    @Test
    public void getShipmentDetailsById_whenNotFound_returnsNotFound() {
        UUID shipmentId = UUID.randomUUID();
        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.empty());

        ResponseDTO response = shipmentService.getShipmentDetailsById(shipmentId);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatus());
        assertEquals("Shipment with ID " + shipmentId+ " not found", response.getMessage());

        verify(shipmentRepository).findById(shipmentId);
    }

    // 2. Failure test for updateShipmentStatusById when shipment is not found
    @Test
    public void updateShipmentStatusById_whenShipmentNotFound_returnsNotFound() {
        UUID shipmentId = UUID.randomUUID();
        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.empty());

        ResponseDTO response = shipmentService.updateShipmentStatusById(shipmentId, "SHIPPED");

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatus());
        assertEquals("Shipment with ID " + shipmentId + " not found", response.getMessage());

        verify(shipmentRepository).findById(shipmentId);
        verify(shipmentRepository, never()).save(any());
    }

    // 3. Failure test for cancelShipmentByOrderId when shipment not found
    @Test
    public void cancelShipmentByOrderId_whenNotFound_returnsNotFound() {
        UUID orderId = UUID.randomUUID();
        when(shipmentRepository.findByOrderId(orderId)).thenReturn(Optional.empty());

        ResponseDTO response = shipmentService.cancelShipmentByOrderId(orderId);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatus());
        assertEquals("Shipment not found for Order ID: " + orderId, response.getMessage());

        verify(shipmentRepository).findByOrderId(orderId);
        verify(shipmentRepository, never()).save(any());
    }

    // 4. Failure test for deleteShipmentById when repository throws unexpected exception
    @Test
    public void deleteShipmentById_whenExceptionThrown_returnsInternalServerError() {
        UUID shipmentId = UUID.randomUUID();
        Shipment shipment = new Shipment();
        shipment.setShipmentId(shipmentId);

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(shipment));
        doThrow(new RuntimeException("DB error")).when(shipmentRepository).delete(shipment);

        ResponseDTO response = shipmentService.deleteShipmentById(shipmentId);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatus());
        assertEquals("An error occurred while deleting the shipment", response.getMessage());

        verify(shipmentRepository).findById(shipmentId);
        verify(shipmentRepository).delete(shipment);
    }

    // 5. Failure test for updateShipmentStatusById when invalid status is provided
    @Test
    public void updateShipmentStatusById_whenInvalidStatus_returnsInternalServerError() {
        UUID shipmentId = UUID.randomUUID();
        Shipment shipment = new Shipment();
        shipment.setShipmentId(shipmentId);

        when(shipmentRepository.findById(shipmentId)).thenReturn(Optional.of(shipment));

        // Pass an invalid status that doesn't match enum
        ResponseDTO response = shipmentService.updateShipmentStatusById(shipmentId, "INVALID_STATUS");

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatus());
        assertEquals("Invalid shipment status: INVALID_STATUS",response.getMessage());

        verify(shipmentRepository).findById(shipmentId);
        verify(shipmentRepository, never()).save(any());
    }
}
