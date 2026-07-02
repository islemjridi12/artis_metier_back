package com.userservice.artis_backend.authentication.controller;

import com.userservice.artis_backend.authentication.dto.ChangePasswordRequest;
import com.userservice.artis_backend.authentication.dto.LoginRequest;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import org.springframework.http.HttpHeaders;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    @Value("${app.keycloak.url}")
    private String keycloakUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    @Operation(summary = "Login utilisateur",
            description = "Authentifie via Keycloak ROPC et retourne un JWT avec claims tenantDomain et accountType")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {

        //  Vérifier requiredActions AVANT d'appeler /token
        boolean requiresPasswordChange = checkRequiresPasswordChange(
                req.getRealm(), req.getEmail()
        );

        //  Si UPDATE_PASSWORD requis → retirer temporairement pour permettre le login
        if (requiresPasswordChange) {
            removeUpdatePasswordAction(req.getRealm(), req.getEmail());
        }

        //  Appeler /token
        String tokenUrl = keycloakUrl
                + "/realms/" + req.getRealm()
                + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", "artis-frontend");
        body.add("username", req.getEmail());
        body.add("password", req.getPassword());
        body.add("scope", "openid");

        HttpEntity<MultiValueMap<String, String>> request =
                new HttpEntity<>(body, headers);


        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    tokenUrl,
                    HttpMethod.POST,
                    request,
                    Map.class
            );

            Map<String, Object> tokenData = response.getBody();
            tokenData.put("requiresPasswordChange", requiresPasswordChange);

            return ResponseEntity.ok(tokenData);

        } catch (HttpClientErrorException e) {
            log.warn("[AUTH] Login 4xx → realm={} email={} status={} body={}",
                    req.getRealm(), req.getEmail(), e.getStatusCode(), e.getResponseBodyAsString());
            return ResponseEntity.status(401).body(Map.of(
                    "error", "Identifiants invalides"
            ));
        } catch (org.springframework.web.client.HttpServerErrorException e) {
            log.error("[AUTH] Login 5xx Keycloak → realm={} status={} body={}",
                    req.getRealm(), e.getStatusCode(), e.getResponseBodyAsString());
            return ResponseEntity.status(502).body(Map.of(
                    "error", "Erreur Keycloak: " + e.getStatusCode(),
                    "details", e.getResponseBodyAsString()
            ));
        } catch (Exception e) {
            log.error("[AUTH] Login error → realm={} error={}",
                    req.getRealm(), e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Erreur de connexion: " + e.getMessage()
            ));
        }
    }

    //  NOUVEAU — retirer UPDATE_PASSWORD pour permettre le login
    private void removeUpdatePasswordAction(String realm, String email) {
        try {
            String adminToken = getAdminToken(realm);
            String userId     = findUserId(realm, email, adminToken);

            String userUrl = keycloakUrl + "/admin/realms/" + realm + "/users/" + userId;

            Map<String, Object> updateBody = Map.of("requiredActions", List.of());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(adminToken);

            restTemplate.exchange(
                    userUrl,
                    HttpMethod.PUT,
                    new HttpEntity<>(updateBody, headers),
                    Void.class
            );
        } catch (Exception e) {
            log.warn("[AUTH] Failed to remove UPDATE_PASSWORD action: {}", e.getMessage());
        }
    }

    private boolean checkRequiresPasswordChange(String realm, String email) {
        try {
            String adminToken = getAdminToken(realm);
            log.info("[AUTH] adminToken OK");

            String userId = findUserId(realm, email, adminToken);
            log.info("[AUTH] findUserId OK → userId={}", userId);

            String url = keycloakUrl + "/admin/realms/" + realm + "/users/" + userId;

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setBearerAuth(adminToken);

            ResponseEntity<Map> res = restTemplate.exchange(
                    url, HttpMethod.GET,
                    new HttpEntity<>(headers), Map.class
            );

            List<String> actions = (List<String>) res.getBody().get("requiredActions");
            log.info("[AUTH] requiredActions={}", actions);
            return actions != null && actions.contains("UPDATE_PASSWORD");

        } catch (Exception e) {
            log.error("[AUTH] checkRequiresPasswordChange FAILED → {}", e.getMessage(), e);
            return false;
        }
    }
    @Operation(summary = "Changer le mot de passe",
            description = "Met a jour le mot de passe dans Keycloak et retire l'action UPDATE_PASSWORD")
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest req) {

        String adminToken = getAdminToken(req.getRealm());
        String userId     = findUserId(req.getRealm(), req.getEmail(), adminToken);

        //  Changer le mot de passe
        String resetUrl = keycloakUrl + "/admin/realms/" + req.getRealm()
                + "/users/" + userId + "/reset-password";

        Map<String, Object> credBody = Map.of(
                "type",      "password",
                "value",     req.getNewPassword(),
                "temporary", false
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);

        restTemplate.exchange(
                resetUrl,
                HttpMethod.PUT,
                new HttpEntity<>(credBody, headers),
                Void.class
        );

        //  Retirer UPDATE_PASSWORD des requiredActions
        String userUrl = keycloakUrl + "/admin/realms/" + req.getRealm()
                + "/users/" + userId;

        Map<String, Object> updateBody = Map.of("requiredActions", List.of());

        HttpHeaders updateHeaders = new HttpHeaders();
        updateHeaders.setContentType(MediaType.APPLICATION_JSON);
        updateHeaders.setBearerAuth(adminToken);

        restTemplate.exchange(
                userUrl,
                HttpMethod.PUT,
                new HttpEntity<>(updateBody, updateHeaders),
                Void.class
        );

        return ResponseEntity.ok(Map.of("status", "OK"));
    }

    // ========== HELPERS ==========

    @Value("${keycloak.admin.username}")
    private String adminUsername;

    @Value("${keycloak.admin.password}")
    private String adminPassword;

    private String getAdminToken(String realm) {

        //  Utiliser le realm master — pas le realm du tenant
        String url = keycloakUrl + "/realms/master/protocol/openid-connect/token";

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id",  "admin-cli");
        body.add("username",   adminUsername);
        body.add("password",   adminPassword);

        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        ResponseEntity<Map> res = restTemplate.postForEntity(
                url, new HttpEntity<>(body, headers), Map.class);

        return res.getBody().get("access_token").toString();
    }

    private String findUserId(String realm, String email, String adminToken) {
        // Utiliser UriComponentsBuilder pour éviter les problèmes d'encodage
        String url = keycloakUrl + "/admin/realms/" + realm + "/users";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);

        // Passer les params séparément — RestTemplate les encode correctement
        org.springframework.web.util.UriComponentsBuilder builder =
                org.springframework.web.util.UriComponentsBuilder.fromHttpUrl(url)
                        .queryParam("username", email.trim().toLowerCase())
                        .queryParam("exact", "true");

        ResponseEntity<List> res = restTemplate.exchange(
                builder.toUriString(),
                HttpMethod.GET,
                new HttpEntity<>(headers),
                List.class);

        List<Map> users = res.getBody();
        log.info("[AUTH] findUserId users count = {}", users != null ? users.size() : "null");

        if (users == null || users.isEmpty()) {
            throw new RuntimeException("User not found: " + email);
        }
        return users.get(0).get("id").toString();
    }
}
