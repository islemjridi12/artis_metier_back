package com.userservice.artis_backend.config;

import com.userservice.artis_backend.tenant.TenantContext;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Slf4j
@Configuration
public class DataSourceConfig {

    // ── Datasource PROD -> artisdb ──────────────────────────────
    @Value("${app.datasource.prod.url}")
    private String prodUrl;

    @Value("${app.datasource.prod.username}")
    private String prodUsername;

    @Value("${app.datasource.prod.password}")
    private String prodPassword;

    // ── Datasource DEMO -> artisdb_demo ────────────────────────
    @Value("${app.datasource.demo.url}")
    private String demoUrl;

    @Value("${app.datasource.demo.username}")
    private String demoUsername;

    @Value("${app.datasource.demo.password}")
    private String demoPassword;

    // Pools initialises au demarrage — un par base
    private HikariDataSource prodPool;
    private HikariDataSource demoPool;


    //À chaque requête, le backend lit le token JWT Keycloak pour récupérer le domaine du tenant et le type de compte.
    // Si le compte est DEMO, il utilise la base artisdb_demo et un schéma demo_nomTenant.
    // Sinon, il utilise la base artisdb et un schéma tenant_nomTenant.
    // Ces informations sont stockées temporairement dans TenantContext, puis DataSourceConfig choisit le bon pool de connexion et applique SET search_path.
    // Ainsi, toutes les requêtes SQL sont automatiquement dirigées vers le schéma du tenant concerné.
    @Bean
    @Primary
    public DataSource dataSource() {

        // Pool PROD
        HikariConfig prodConfig = new HikariConfig();
        prodConfig.setJdbcUrl(prodUrl);
        prodConfig.setUsername(prodUsername);
        prodConfig.setPassword(prodPassword);
        prodConfig.setDriverClassName("org.postgresql.Driver");
        prodConfig.setPoolName("prod-pool");
        prodConfig.setMaximumPoolSize(10);
        this.prodPool = new HikariDataSource(prodConfig);

        // Pool DEMO
        HikariConfig demoConfig = new HikariConfig();
        demoConfig.setJdbcUrl(demoUrl);
        demoConfig.setUsername(demoUsername);
        demoConfig.setPassword(demoPassword);
        demoConfig.setDriverClassName("org.postgresql.Driver");
        demoConfig.setPoolName("demo-pool");
        demoConfig.setMaximumPoolSize(10);
        this.demoPool = new HikariDataSource(demoConfig);

        log.info("[DS] Pools initialises -> prod={} demo={}", prodUrl, demoUrl);

        // Proxy : choisit le bon pool + applique le search_path
        return new DataSource() {

            @Override
            public Connection getConnection() throws SQLException {

                String database = TenantContext.getDatabase();
                String schema   = TenantContext.getSchema();

                log.info("[DS] getConnection -> database={} schema={}", database, schema);

                // Choix du pool selon la base determinee par TenantFilter via accountType JWT
                HikariDataSource pool = "artisdb_demo".equals(database) ? demoPool : prodPool;

                Connection conn = pool.getConnection();

                if (schema != null && !schema.isBlank()) {
                    conn.createStatement()
                            .execute("SET search_path TO " + schema + ", public");
                    log.info("[DS] SET search_path TO {}, public", schema);
                } else {
                    log.warn("[DS] !!! schema NULL -> search_path non defini");
                }

                return conn;
            }

            @Override
            public Connection getConnection(String u, String p) throws SQLException {
                return getConnection();
            }

            @Override public java.io.PrintWriter getLogWriter() throws SQLException { return prodPool.getLogWriter(); }
            @Override public void setLogWriter(java.io.PrintWriter pw) throws SQLException { prodPool.setLogWriter(pw); }
            @Override public void setLoginTimeout(int s) throws SQLException { prodPool.setLoginTimeout(s); }
            @Override public int getLoginTimeout() throws SQLException { return prodPool.getLoginTimeout(); }
            @Override public java.util.logging.Logger getParentLogger() { return null; }
            @Override public <T> T unwrap(Class<T> c) throws SQLException { return prodPool.unwrap(c); }
            @Override public boolean isWrapperFor(Class<?> c) throws SQLException { return prodPool.isWrapperFor(c); }
        };
    }

    //JWT:
    //tenantDomain = demo123
    //accountType = DEMO
    //
    //TenantFilter:
    //database = artisdb_demo
    //schema = demo_demo123
    //
    //DataSourceConfig:
    //utilise demo-pool
    //exécute SET search_path TO demo_demo123, public
    //
    //Résultat:
    //les requêtes utilisent les tables du schéma demo_demo123
}