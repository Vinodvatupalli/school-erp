package com.schoolerp.transport.repository;

import com.schoolerp.transport.domain.TripLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface TripLocationRepository extends JpaRepository<TripLocation, UUID> {
    Optional<TripLocation> findTopByVehicleIdOrderByRecordedAtDesc(UUID vehicleId);
}
