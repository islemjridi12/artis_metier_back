package com.userservice.artis_backend.tenant;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TenantResolverService {

    @Value("${app.platform.url}")
    private String platformUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    // Cache : domain → TenantInfo (tout en un coup)
    private final Map<String, TenantInfo> cache = new ConcurrentHashMap<>();

    public TenantInfo resolveTenant(String domain) {
        return cache.computeIfAbsent(domain, d -> {
            String url = platformUrl + "/api/tenant/resolve?domain=" + d;
            Map res = restTemplate.getForObject(url, Map.class);

            if (res == null || res.get("realm") == null) {
                throw new RuntimeException("Domain introuvable: " + d);
            }

            TenantInfo info = new TenantInfo();
            info.setRealm(res.get("realm").toString());
            info.setDomain(res.get("domain").toString());
            info.setSchema(res.get("schema") != null
                    ? res.get("schema").toString()
                    : computeSchema(d, res.get("accountType")));
            info.setDatabase(res.get("database") != null
                    ? res.get("database").toString()
                    : "artisdb");  // fallback PROD
            info.setAccountType(res.get("accountType") != null
                    ? res.get("accountType").toString()
                    : "PROD");

            return info;
        });
    }

    private String computeSchema(String domain, Object accountType) {
        boolean isDemo = "DEMO".equals(String.valueOf(accountType));
        return (isDemo ? "demo_" : "tenant_") + domain.trim().toLowerCase();
    }

    @Data
    public static class TenantInfo {
        private String realm;
        private String domain;
        private String schema;
        private String database;
        private String accountType;
    }
}