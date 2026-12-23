package com.schoolerp.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class TenantFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
                String tenantClaim = jwt.getClaimAsString("tenant_id");
                if (tenantClaim != null && !tenantClaim.isBlank()) {
                    UUID tenantId = UUID.fromString(tenantClaim);
                    Set<UUID> schoolIds = extractSchoolIds(jwt);
                    TenantContext.set(tenantId, schoolIds, jwt.getSubject());
                }
            }
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private Set<UUID> extractSchoolIds(Jwt jwt) {
        Object claim = jwt.getClaim("school_ids");
        Set<UUID> result = new HashSet<>();
        if (claim instanceof Collection<?> col) {
            for (Object item : col) {
                if (item != null && !item.toString().isBlank()) {
                    result.add(UUID.fromString(item.toString()));
                }
            }
        }
        return result;
    }
}
