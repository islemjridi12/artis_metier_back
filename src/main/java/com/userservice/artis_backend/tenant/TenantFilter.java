package com.userservice.artis_backend.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class TenantFilter extends OncePerRequestFilter {

    @Value("${app.tenant.schema-prefix:tenant_}")
    private String schemaPrefix;

    @Value("${app.tenant.active-profile:prod}")
    private String activeProfile;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        log.info("[TENANT] >>> Filter invoked for {} {}",
                request.getMethod(), request.getRequestURI());

        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();

            log.info("[TENANT] auth class = {}",
                    auth != null ? auth.getClass().getSimpleName() : "NULL");

            if (auth instanceof JwtAuthenticationToken jwtAuth) {

                String domain = jwtAuth.getToken().getClaimAsString("tenantDomain");

                log.info("[TENANT] JWT claim tenantDomain = {}", domain);

                if (domain != null && !domain.isBlank()) {

                    // ── Calcul local du schema (sans appel HTTP) ──
                    String schema = schemaPrefix + domain;
                    String database = activeProfile.equals("demo")
                            ? "artisdb_demo"
                            : "artisdb";

                    TenantContext.setDomain(domain);
                    TenantContext.setSchema(schema);
                    TenantContext.setDatabase(database);

                    log.info("[TENANT] >>> CONTEXT SET → domain={} schema={} database={} profile={}",
                            domain, schema, database, activeProfile);

                } else {
                    log.warn("[TENANT] !!! tenantDomain claim is NULL");
                }

            } else {
                log.warn("[TENANT] !!! auth is NOT JwtAuthenticationToken");
            }

            chain.doFilter(request, response);

        } finally {
            TenantContext.clear();
        }
    }
}