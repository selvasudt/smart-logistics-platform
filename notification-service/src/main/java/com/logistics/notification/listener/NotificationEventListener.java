package com.logistics.notification.listener;

import lombok.extern.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    @KafkaListener(topics = "shipment.created", groupId = "notification-group")
    public void handleShipmentCreated(Map<String, Object> shipmentEvent) {
        // In a real scenario, this would use JavaMailSender or Twilio SMS client
        log.info("📧 [EMAIL NOTIFICATION] -> Shipment Created! Tracking ID: {}", shipmentEvent.get("trackingId"));
    }

    @KafkaListener(topics = "shipment.updated", groupId = "notification-group")
    public void handleShipmentUpdated(Map<String, Object> shipmentEvent) {
        log.info("📱 [SMS NOTIFICATION] -> Shipment Status Updated: {} for Tracking ID: {}", 
                 shipmentEvent.get("status"), shipmentEvent.get("trackingId"));
    }
}
