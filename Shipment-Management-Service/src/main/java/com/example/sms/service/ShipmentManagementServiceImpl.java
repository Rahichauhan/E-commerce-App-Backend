package com.example.sms.service;

import com.example.sms.client.OrderClient;
import com.example.sms.dto.ResponseDTO;
import com.example.sms.dto.ShipmentDTO;
import com.example.sms.dto.ShipmentRequestDTO;
import com.example.sms.entity.Shipment;
import com.example.sms.enums.ShipmentStatus;
import com.example.sms.exception.ShipmentManagementServiceException;
import com.example.sms.repository.ShipmentRepository;
import com.example.sms.service.kafka.KafkaProducer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
//creates a bean of StudentServiceImpl
public class ShipmentManagementServiceImpl implements ShipmentManagementService {

    @Autowired
    private ShipmentRepository shipmentRepository;
@Autowired
private KafkaProducer kafkaProducer;
    @Autowired
    private OrderClient orderClient;

    @Override
    public ResponseDTO addShipmentDetails(ShipmentRequestDTO shipmentRequestDTO) {
        try {
            Shipment shipment = new Shipment();
            shipment.setOrderId(shipmentRequestDTO.getOrderId());
            shipment.setShippedToAddress(shipmentRequestDTO.getAddress());
            UUID shipmentId = UUID.randomUUID();
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime estimatedArrival = now.plusDays(5);

            shipment.setShipmentId(shipmentId);
            shipment.setShipmentDate(now);
            shipment.setEstimatedArrival(estimatedArrival);
            shipment.setShipmentStatus(ShipmentStatus.PENDING);
            shipment.setCreatedAt(now);
            shipment.setUpdatedAt(now);

            Shipment savedShipment = shipmentRepository.save(shipment);

            return buildResponse("Shipment saved successfully", savedShipment, HttpStatus.CREATED);

        } catch (Exception e) {
            return buildResponse("Failed to save shipment: " + e.getMessage(), null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public ResponseDTO getShipmentDetailsById(UUID id) {
        try {
            Shipment shipment = shipmentRepository.findById(id)
                    .orElseThrow(() -> new ShipmentManagementServiceException("Shipment with ID " + id + " not found"));

            ShipmentDTO dto = new ShipmentDTO();
            dto.setShipmentId(shipment.getShipmentId());
            dto.setOrderId(shipment.getOrderId());
            dto.setShipmentDate(shipment.getShipmentDate());
            dto.setEstimatedArrival(shipment.getEstimatedArrival());
            dto.setShippedToAddress(shipment.getShippedToAddress());
            dto.setShipmentStatus(shipment.getShipmentStatus());
            dto.setCreatedAt(shipment.getCreatedAt());
            dto.setUpdatedAt(shipment.getUpdatedAt());

            return buildResponse("Shipment details fetched successfully", dto, HttpStatus.OK);
        } catch (ShipmentManagementServiceException e) {
            return buildResponse(e.getMessage(), null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return buildResponse("An unexpected error occurred while fetching shipment details", null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public ResponseDTO updateShipmentStatusById(UUID id, String shipmentStatus) {
        try {
            Shipment shipment = shipmentRepository.findById(id)
                    .orElseThrow(() -> new ShipmentManagementServiceException("Shipment with ID " + id + " not found"));

            ShipmentStatus statusEnum;
            try {
                statusEnum = ShipmentStatus.valueOf(shipmentStatus.toUpperCase());
            } catch (IllegalArgumentException ex) {

                System.out.println("-------------------- Invalid Status found ---------------------");
                return buildResponse("Invalid shipment status: " + shipmentStatus, null, HttpStatus.BAD_REQUEST);
            }

            shipment.setShipmentStatus(statusEnum);
            shipment.setUpdatedAt(LocalDateTime.now());

            shipmentRepository.save(shipment);


            if (statusEnum == ShipmentStatus.SHIPPED || statusEnum==ShipmentStatus.PROCESSING|| statusEnum == ShipmentStatus.DELIVERED || statusEnum == ShipmentStatus.CANCELLED) {
//                orderClient.setOrderStatus(shipment.getOrderId(), statusEnum);
               kafkaProducer.sendStatus(shipment.getOrderId(),statusEnum);
            }

            return buildResponse("Shipment status updated successfully", shipment, HttpStatus.OK);
        } catch (ShipmentManagementServiceException e) {
            return buildResponse(e.getMessage(), null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return buildResponse("An error occurred while updating shipment status"+e.getMessage(), null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public ResponseDTO deleteShipmentById(UUID id) {
        try {
            Shipment shipment = shipmentRepository.findById(id)
                    .orElseThrow(() -> new ShipmentManagementServiceException("Shipment with ID " + id + " not found"));

            shipmentRepository.delete(shipment);

            return buildResponse("Shipment deleted successfully", null, HttpStatus.OK);
        } catch (ShipmentManagementServiceException e) {
            return buildResponse(e.getMessage(), null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return buildResponse("An error occurred while deleting the shipment", null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @Override
    public ResponseDTO cancelShipmentByOrderId(UUID orderId) {
        try {
            Shipment shipment = shipmentRepository.findByOrderId(orderId)
                    .orElseThrow(() -> new ShipmentManagementServiceException("Shipment not found for Order ID: " + orderId));

            shipment.setShipmentStatus(ShipmentStatus.CANCELLED);
            shipment.setUpdatedAt(LocalDateTime.now());

            Shipment updatedShipment = shipmentRepository.save(shipment);

            return buildResponse("Shipment cancelled successfully", updatedShipment, HttpStatus.OK);
        } catch (ShipmentManagementServiceException e) {
            return buildResponse(e.getMessage(), null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return buildResponse("An error occurred while cancelling the shipment", null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public ResponseDTO fetchShipmentDetailsByOrderId(UUID orderId) {
        try {
            System.out.println("Fetching shipment for orderId: " + orderId);
            Shipment shipment = shipmentRepository.findByOrderId(orderId)
                    .orElseThrow(() -> new ShipmentManagementServiceException("Shipment for Order ID " + orderId + " not found"));
            System.out.println("Shipment found: " + shipment.getShipmentId());

            ShipmentDTO dto = new ShipmentDTO();
            dto.setShipmentId(shipment.getShipmentId());
            dto.setShipmentDate(shipment.getShipmentDate());
            dto.setEstimatedArrival(shipment.getEstimatedArrival());
            dto.setShippedToAddress(shipment.getShippedToAddress());
            dto.setShipmentStatus(shipment.getShipmentStatus());
            dto.setCreatedAt(shipment.getCreatedAt());
            dto.setUpdatedAt(shipment.getUpdatedAt());

            return buildResponse("Shipment details fetched successfully", dto, HttpStatus.OK);

        } catch (ShipmentManagementServiceException e) {
            System.err.println("ShipmentManagementServiceException: " + e.getMessage());
            return buildResponse(e.getMessage(), null, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            e.printStackTrace();
            return buildResponse("An unexpected error occurred while fetching shipment details", null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public ResponseDTO getAllShipmentDetails() {
        try {
            List<Shipment> shipmentList = shipmentRepository.findAll();

            List<ShipmentDTO> responseList = shipmentList.stream()
                    .map(shipment -> {
                        ShipmentDTO dto = new ShipmentDTO();
                        dto.setShipmentId(shipment.getShipmentId());
                        dto.setOrderId(shipment.getOrderId());
                        dto.setShipmentDate(shipment.getShipmentDate());
                        dto.setShipmentStatus(shipment.getShipmentStatus());
                        dto.setEstimatedArrival(shipment.getEstimatedArrival());
                        dto.setShippedToAddress(shipment.getShippedToAddress());
                        dto.setCreatedAt(shipment.getCreatedAt());
                        dto.setUpdatedAt(shipment.getUpdatedAt());
                        return dto;
                    })
                    .collect(Collectors.toList());

            return buildResponse("All shipment details fetched successfully", responseList, HttpStatus.OK);

        } catch (Exception e) {
            return buildResponse("Failed to fetch shipment details", null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private ResponseDTO buildResponse(String message, Object data, HttpStatus status) {
        ResponseDTO response = new ResponseDTO();
        response.setMessage(message);
        response.setData(data);
        response.setStatus(status);
        response.setTimestamp(LocalDateTime.now());
        return response;
    }
}
