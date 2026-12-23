package com.schoolerp.transport.controller;

import com.schoolerp.common.security.SchoolAccess;
import com.schoolerp.common.security.TenantContext;
import com.schoolerp.transport.domain.Route;
import com.schoolerp.transport.domain.TripLocation;
import com.schoolerp.transport.repository.RouteRepository;
import com.schoolerp.transport.repository.TripLocationRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class TransportController {

    public record CreateRouteRequest(@NotNull UUID schoolId, @NotBlank String name, @NotBlank String vehicleNo, UUID driverId) {}
    public record UpdateLocationRequest(@NotNull UUID schoolId, double lat, double lng) {}

    private final RouteRepository routes;
    private final TripLocationRepository trips;
    private final StringRedisTemplate redis;
    private final SchoolAccess access;

    public TransportController(RouteRepository routes, TripLocationRepository trips, StringRedisTemplate redis, SchoolAccess access) {
        this.routes = routes;
        this.trips = trips;
        this.redis = redis;
        this.access = access;
    }

    @GetMapping("/routes")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','DRIVER','PARENT','STUDENT','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public List<Route> listRoutes() {
        return routes.findByTenantIdOrderByNameAsc(TenantContext.require());
    }

    @PostMapping("/routes")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PLATFORM_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Route createRoute(@Valid @RequestBody CreateRouteRequest req) {
        access.require(req.schoolId());
        return routes.save(new Route(UUID.randomUUID(), TenantContext.require(), req.schoolId(), req.name(), req.vehicleNo(), req.driverId()));
    }

    @PostMapping("/vehicles/{id}/location")
    @PreAuthorize("hasAnyRole('DRIVER','SCHOOL_ADMIN','PLATFORM_ADMIN')")
    @Transactional
    public Map<String, Object> updateLocation(@PathVariable UUID id, @Valid @RequestBody UpdateLocationRequest req) {
        access.require(req.schoolId());
        trips.save(new TripLocation(UUID.randomUUID(), TenantContext.require(), req.schoolId(), id, req.lat(), req.lng()));
        String value = req.lat() + "," + req.lng();
        redis.opsForValue().set("vehicle:loc:" + id, value, Duration.ofMinutes(15));
        return Map.of("vehicleId", id, "lat", req.lat(), "lng", req.lng());
    }

    @GetMapping("/vehicles/{id}/location")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PRINCIPAL','DRIVER','PARENT','STUDENT','PLATFORM_ADMIN')")
    @Transactional(readOnly = true)
    public Map<String, Object> getLocation(@PathVariable UUID id) {
        String cached = redis.opsForValue().get("vehicle:loc:" + id);
        if (cached != null) {
            String[] parts = cached.split(",");
            return Map.of("vehicleId", id, "lat", Double.parseDouble(parts[0]), "lng", Double.parseDouble(parts[1]), "source", "redis");
        }
        return trips.findTopByVehicleIdOrderByRecordedAtDesc(id)
                .<Map<String, Object>>map(t -> Map.of("vehicleId", id, "lat", t.getLat(), "lng", t.getLng(), "source", "postgres"))
                .orElse(Map.of("vehicleId", id, "status", "UNKNOWN"));
    }
}
