package com.userservice.artis_backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI artisOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ARTIS ERP - API Metier")
                        .description("API REST multi-tenant pour la gestion ERP ARTIS. " +
                                "Chaque requete est isolee par tenant via JWT claim tenantDomain.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Islem Jridi")
                                .email("islemjridi19@gmail.com")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Token JWT Keycloak du tenant")));
    }
}