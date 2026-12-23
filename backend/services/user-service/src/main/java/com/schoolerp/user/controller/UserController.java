package com.schoolerp.user.controller;

import com.schoolerp.user.dto.CreateUserRequest;
import com.schoolerp.user.dto.UpdateRolesRequest;
import com.schoolerp.user.dto.UserResponse;
import com.schoolerp.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SCHOOL_ADMIN','PRINCIPAL')")
    public List<UserResponse> list(@RequestParam UUID schoolId) {
        return service.list(schoolId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SCHOOL_ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse invite(@Valid @RequestBody CreateUserRequest req) {
        return service.invite(req);
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','SCHOOL_ADMIN')")
    public UserResponse updateRoles(@PathVariable UUID id, @Valid @RequestBody UpdateRolesRequest req) {
        return service.updateRoles(id, req);
    }
}
