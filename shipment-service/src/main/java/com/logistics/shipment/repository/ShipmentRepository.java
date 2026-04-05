package com.logistics.shipment.repository;

import com.logistics.shipment.domain.Shipment;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface ShipmentRepository extends MongoRepository<Shipment, String> {
    Optional<Shipment> findByTrackingId(String trackingId);
}
