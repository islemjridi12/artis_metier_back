package com.userservice.artis_backend.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
public class TenantFilter extends OncePerRequestFilter {

    // Plus de @Value Spring profile ni schema-prefix
    // Tout est lu depuis les claims JWT : tenantDomain + accountType
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/actuator") ||
                uri.startsWith("/api/auth") ||
                uri.startsWith("/auth") ||
                uri.startsWith("/api/public") ||
                uri.startsWith("/images") ||
                uri.startsWith("/swagger-ui") ||
                uri.startsWith("/v3/api-docs");
    }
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

                // Claim 1 : domaine du tenant (ex: client1, demov1)
                String domain = jwtAuth.getToken().getClaimAsString("tenantDomain");

                // Claim 2 : type de compte injecte par Keycloak lors du provisioning
                // DEMO  -> artisdb_demo + schema demo_<domain>
                // PROD  -> artisdb      + schema tenant_<domain>
                String accountType = jwtAuth.getToken().getClaimAsString("accountType");

                log.info("[TENANT] JWT claims -> tenantDomain={} accountType={}", domain, accountType);

                if (domain != null && !domain.isBlank()) {

                    String database;
                    String schema;

                    if ("DEMO".equals(accountType)) {
                        database = "artisdb_demo";
                        schema   = "demo_" + domain;
                    } else {
                        // PROD par defaut si claim absent ou inconnu
                        database = "artisdb";
                        schema   = "tenant_" + domain;
                    }

                    TenantContext.setDomain(domain);
                    TenantContext.setSchema(schema);
                    TenantContext.setDatabase(database);

                    log.info("[TENANT] CONTEXT SET -> domain={} schema={} database={}",
                            domain, schema, database);

                } else {
                    log.warn("[TENANT] !!! tenantDomain claim is NULL or blank");
                }

            } else {
                log.warn("[TENANT] !!! auth is NOT JwtAuthenticationToken -> class={}",
                        auth != null ? auth.getClass().getSimpleName() : "NULL");
            }

            chain.doFilter(request, response);

        } finally {
            TenantContext.clear();
        }
    }
}