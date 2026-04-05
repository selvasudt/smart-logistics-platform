package com.logistics.shipment.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "shipments")
public class Shipment {
    @Id
    private String id;
    private String trackingId;
    private String senderId;
    private String recipientId;
    private String originAddress;
    private String destinationAddress;
    private Double weightKg;
    private Double cost;
    private ShipmentStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    public enum ShipmentStatus {
        CREATED, PENDING_PICKUP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, EXCEPTION
    }
}
