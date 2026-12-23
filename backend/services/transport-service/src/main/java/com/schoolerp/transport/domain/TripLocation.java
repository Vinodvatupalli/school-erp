package com.schoolerp.transport.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "trips")
public class TripLocation {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(name = "vehicle_id", nullable = false)
    private UUID vehicleId;
    @Column(nullable = false)
    private double lat;
    @Column(nullable = false)
    private double lng;
    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt = Instant.now();

    protected TripLocation() {}

    public TripLocation(UUID id, UUID tenantId, UUID schoolId, UUID vehicleId, double lat, double lng) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.vehicleId = vehicleId;
        this.lat = lat;
        this.lng = lng;
    }

    public UUID getVehicleId() { return vehicleId; }
    public double getLat() { return lat; }
    public double getLng() { return lng; }
    public Instant getRecordedAt() { return recordedAt; }
}
