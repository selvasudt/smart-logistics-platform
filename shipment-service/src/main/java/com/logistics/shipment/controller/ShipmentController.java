package com.logistics.shipment.controller;

import com.logistics.shipment.domain.Shipment;
import com.logistics.shipment.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    @PostMapping
    public ResponseEntity<Shipment> createShipment(@RequestBody Shipment shipment) {
        return new ResponseEntity<>(shipmentService.createShipment(shipment), HttpStatus.CREATED);
    }

    @GetMapping("/{trackingId}")
    public ResponseEntity<Shipment> getShipment(@PathVariable String trackingId) {
        return shipmentService.getShipment(trackingId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{trackingId}/status")
    public ResponseEntity<Shipment> updateStatus(@PathVariable String trackingId,
                                                 @RequestParam Shipment.ShipmentStatus status) {
        try {
            return ResponseEntity.ok(shipmentService.updateStatus(trackingId, status));
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
