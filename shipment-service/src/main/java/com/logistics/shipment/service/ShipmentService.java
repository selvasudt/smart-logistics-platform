package com.logistics.shipment.service;

import com.logistics.shipment.domain.Shipment;
import com.logistics.shipment.repository.ShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipmentService {
    private static final Logger log = LoggerFactory.getLogger(ShipmentService.class);
    
    private final ShipmentRepository shipmentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public Shipment createShipment(Shipment shipment) {
        shipment.setTrackingId("TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        shipment.setStatus(Shipment.ShipmentStatus.CREATED);
        shipment.setCreatedAt(Instant.now());
        shipment.setUpdatedAt(Instant.now());

        Shipment saved = shipmentRepository.save(shipment);
        
        // Emitting domain event
        kafkaTemplate.send("shipment.created", saved.getTrackingId(), saved);
        log.info("Shipment created with tracking ID: {}", saved.getTrackingId());
        
        return saved;
    }

    public Optional<Shipment> getShipment(String trackingId) {
        return shipmentRepository.findByTrackingId(trackingId);
    }

    public Shipment updateStatus(String trackingId, Shipment.ShipmentStatus newStatus) {
        Shipment shipment = shipmentRepository.findByTrackingId(trackingId)
            .orElseThrow(() -> new RuntimeException("Shipment not found"));
            
        shipment.setStatus(newStatus);
        shipment.setUpdatedAt(Instant.now());
        
        Shipment updated = shipmentRepository.save(shipment);
        
        // Emitting domain event
        kafkaTemplate.send("shipment.updated", updated.getTrackingId(), updated);
        log.info("Shipment {} updated to status {}", trackingId, newStatus);
        
        return updated;
    }
}
