package com.logistics.tracking.grpc;

import com.logistics.tracking.domain.TrackingDocument;
import com.logistics.tracking.repository.TrackingRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.kafka.core.KafkaTemplate;
import net.devh.boot.grpc.server.service.GrpcService;

import java.time.Instant;
import java.util.List;

@GrpcService
@RequiredArgsConstructor
public class TrackingGrpcService extends TrackingServiceGrpc.TrackingServiceImplBase {
    
    private static final Logger log = LoggerFactory.getLogger(TrackingGrpcService.class);
    
    private final TrackingRepository trackingRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public StreamObserver<LocationUpdate> streamTrackingUpdates(StreamObserver<TrackingAck> responseObserver) {
        return new StreamObserver<LocationUpdate>() {
            @Override
            public void onNext(LocationUpdate locationUpdate) {
                log.info("Received update for {}: {}, {}", 
                    locationUpdate.getTrackingId(), locationUpdate.getLatitude(), locationUpdate.getLongitude());
                
                // Save to MongoDB TimeSeries
                TrackingDocument doc = TrackingDocument.builder()
                        .trackingId(locationUpdate.getTrackingId())
                        .latitude(locationUpdate.getLatitude())
                        .longitude(locationUpdate.getLongitude())
                        .timestamp(Instant.ofEpochMilli(locationUpdate.getTimestamp()))
                        .build();
                        
                trackingRepository.save(doc);
                
                // Emit Kafka Event for real-time frontend updates (via Gateway subscriptions)
                kafkaTemplate.send("tracking.events", locationUpdate.getTrackingId(), locationUpdate.toByteArray());

                TrackingAck ack = TrackingAck.newBuilder()
                        .setTrackingId(locationUpdate.getTrackingId())
                        .setSuccess(true)
                        .build();
                responseObserver.onNext(ack);
            }

            @Override
            public void onError(Throwable t) {
                log.error("Error in tracking stream: {}", t.getMessage());
            }

            @Override
            public void onCompleted() {
                log.info("Tracking stream completed by client.");
                responseObserver.onCompleted();
            }
        };
    }

    @Override
    public void getTrackingHistory(TrackingRequest request, StreamObserver<TrackingResponse> responseObserver) {
        List<TrackingDocument> history = trackingRepository.findByTrackingIdOrderByTimestampAsc(request.getTrackingId());
        
        TrackingResponse.Builder responseBuilder = TrackingResponse.newBuilder()
                .setTrackingId(request.getTrackingId());
                
        for (TrackingDocument doc : history) {
            responseBuilder.addPath(LocationUpdate.newBuilder()
                    .setTrackingId(doc.getTrackingId())
                    .setLatitude(doc.getLatitude())
                    .setLongitude(doc.getLongitude())
                    .setTimestamp(doc.getTimestamp().toEpochMilli())
                    .build());
        }
        
        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }
}
