package com.schoolerp.transport.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "routes")
public class Route {
    @Id
    private UUID id;
    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
    @Column(name = "school_id", nullable = false)
    private UUID schoolId;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(name = "vehicle_no", nullable = false, length = 40)
    private String vehicleNo;
    @Column(name = "driver_id")
    private UUID driverId;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Route() {}

    public Route(UUID id, UUID tenantId, UUID schoolId, String name, String vehicleNo, UUID driverId) {
        this.id = id;
        this.tenantId = tenantId;
        this.schoolId = schoolId;
        this.name = name;
        this.vehicleNo = vehicleNo;
        this.driverId = driverId;
    }

    public UUID getId() { return id; }
    public UUID getSchoolId() { return schoolId; }
    public String getName() { return name; }
    public String getVehicleNo() { return vehicleNo; }
    public UUID getDriverId() { return driverId; }
}
