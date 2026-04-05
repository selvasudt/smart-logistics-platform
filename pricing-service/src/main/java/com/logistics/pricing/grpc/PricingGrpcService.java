package com.logistics.pricing.grpc;

import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.LoggerFactory;
import org.slf4j.Logger;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class PricingGrpcService extends PricingServiceGrpc.PricingServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(PricingGrpcService.class);
    
    private static final double BASE_RATE_PER_KM = 0.50;
    private static final double BASE_RATE_PER_KG = 2.0;
    private static final double SURGE_MULTIPLIER = 1.3;

    @Override
    public void calculatePrice(PriceRequest request, StreamObserver<PriceResponse> responseObserver) {
        log.info("Calculating price for Distance: {}, Weight: {}", request.getDistanceKm(), request.getWeightKg());

        double distanceCost = request.getDistanceKm() * BASE_RATE_PER_KM;
        double weightCost = request.getWeightKg() * BASE_RATE_PER_KG;
        
        // Simple mock surge pricing logic (e.g., if distance > 1000km)
        boolean isSurge = request.getDistanceKm() > 1000.0;
        double totalCost = distanceCost + weightCost;
        if (isSurge) {
            totalCost *= SURGE_MULTIPLIER;
        }

        PriceResponse response = PriceResponse.newBuilder()
                .setCalculatedPrice(Math.round(totalCost * 100.0) / 100.0)
                .setCurrency("USD")
                .setSurgeActive(isSurge)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
