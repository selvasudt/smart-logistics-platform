package com.logistics.gateway.controller;

import com.logistics.pricing.grpc.PriceRequest;
import com.logistics.pricing.grpc.PricingServiceGrpc;
import com.logistics.tracking.grpc.TrackingRequest;
import com.logistics.tracking.grpc.TrackingServiceGrpc;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.client.RestTemplate;
import reactor.core.publisher.Flux;

import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import java.time.Duration;

@Controller
@RequiredArgsConstructor
public class GatewayGraphqlController {

    @GrpcClient("pricing-service")
    private PricingServiceGrpc.PricingServiceBlockingStub pricingStub;

    @GrpcClient("tracking-service")
    private TrackingServiceGrpc.TrackingServiceBlockingStub trackingStub;

    private final RestTemplate restTemplate = new RestTemplate();

    @QueryMapping
    public Object getShipment(@Argument String trackingId) {
        String url = "http://localhost:8081/api/v1/shipments/" + trackingId;
        return restTemplate.getForObject(url, Map.class); // Simply proxy map for snippet
    }

    @QueryMapping
    public Object calculateShippingCost(@Argument Double distanceKm, @Argument Double weightKg, 
                                        @Argument String originZip, @Argument String targetZip) {
        var request = PriceRequest.newBuilder()
                .setDistanceKm(distanceKm)
                .setWeightKg(weightKg)
                .setOriginZip(originZip != null ? originZip : "")
                .setTargetZip(targetZip != null ? targetZip : "")
                .build();
        var response = pricingStub.calculatePrice(request);
        
        return Map.of(
                "calculatedPrice", response.getCalculatedPrice(),
                "currency", response.getCurrency(),
                "surgeActive", response.getSurgeActive()
        );
    }
    
    @QueryMapping
    public Object getTrackingHistory(@Argument String trackingId) {
        var request = TrackingRequest.newBuilder().setTrackingId(trackingId).build();
        var response = trackingStub.getTrackingHistory(request);
        return response.getPathList().stream()
            .map(p -> Map.of(
                "trackingId", p.getTrackingId(),
                "latitude", p.getLatitude(),
                "longitude", p.getLongitude(),
                "timestamp", p.getTimestamp()
            )).collect(Collectors.toList());
    }

    @MutationMapping
    public Object createShipment(@Argument Map<String, Object> input) {
        String url = "http://localhost:8081/api/v1/shipments";
        return restTemplate.postForObject(url, input, Map.class);
    }

    // Mocking subscription. Usually connected to a Reactive Kafka Receiver.
    @SubscriptionMapping
    public Flux<Map<String, Object>> trackingUpdates(@Argument String trackingId) {
        return Flux.interval(Duration.ofSeconds(2))
            .map(i -> Map.of(
                "trackingId", trackingId,
                "latitude", 34.0522 + (i * 0.001),
                "longitude", -118.2437 + (i * 0.001),
                "timestamp", System.currentTimeMillis()
            ));
    }
}
