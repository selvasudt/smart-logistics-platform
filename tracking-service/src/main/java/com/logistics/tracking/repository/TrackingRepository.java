package com.logistics.tracking.repository;

import com.logistics.tracking.domain.TrackingDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface TrackingRepository extends MongoRepository<TrackingDocument, String> {
    List<TrackingDocument> findByTrackingIdOrderByTimestampAsc(String trackingId);
}
