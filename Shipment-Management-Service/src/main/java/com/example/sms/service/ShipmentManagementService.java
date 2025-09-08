package com.example.sms.service;

import com.example.sms.dto.ResponseDTO;
import com.example.sms.dto.ShipmentDTO;
import com.example.sms.dto.ShipmentRequestDTO;

import java.util.UUID;

public interface ShipmentManagementService {
    public ResponseDTO addShipmentDetails(ShipmentRequestDTO requestDTO);
    public ResponseDTO getShipmentDetailsById(UUID id);
    public ResponseDTO updateShipmentStatusById(UUID id,String shipmentStatus);
    public ResponseDTO deleteShipmentById(UUID id);
    public ResponseDTO cancelShipmentByOrderId(UUID id);
    public ResponseDTO fetchShipmentDetailsByOrderId(UUID id);
    public ResponseDTO getAllShipmentDetails();


}
