package com.logistics.tracking.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.TimeSeries;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "tracking_history")
@TimeSeries(timeField = "timestamp", metaField = "trackingId")
public class TrackingDocument {
    @Id
    private String id;
    private String trackingId;
    private Double latitude;
    private Double longitude;
    private Instant timestamp;
}
