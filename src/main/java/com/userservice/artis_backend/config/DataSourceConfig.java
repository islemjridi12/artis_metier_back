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

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${app.tenant.active-profile:prod}")
    private String activeProfile;

    private HikariDataSource pool;

    @Bean
    @Primary
    public DataSource dataSource() {

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName("org.postgresql.Driver");
        config.setPoolName(activeProfile + "-pool");
        config.setMaximumPoolSize(10);

        this.pool = new HikariDataSource(config);

        log.info("[DS] Pool initialisé → url={} profil={}", url, activeProfile);

        // Proxy léger — uniquement pour SET search_path
        return new DataSource() {

            @Override
            public Connection getConnection() throws SQLException {
                String schema = TenantContext.getSchema();

                log.info("[DS] >>> getConnection — schema={} profil={}", schema, activeProfile);

                Connection conn = pool.getConnection();

                if (schema != null && !schema.isBlank()) {
                    conn.createStatement()
                            .execute("SET search_path TO " + schema + ", public");
                    log.info("[DS] >>> SET search_path TO {}", schema);
                } else {
                    log.warn("[DS] !!! schema NULL → search_path non défini !");
                }

                return conn;
            }

            @Override
            public Connection getConnection(String u, String p) throws SQLException {
                return getConnection();
            }

            @Override public java.io.PrintWriter getLogWriter() throws SQLException { return pool.getLogWriter(); }
            @Override public void setLogWriter(java.io.PrintWriter pw) throws SQLException { pool.setLogWriter(pw); }
            @Override public void setLoginTimeout(int s) throws SQLException { pool.setLoginTimeout(s); }
            @Override public int getLoginTimeout() throws SQLException { return pool.getLoginTimeout(); }
            @Override public java.util.logging.Logger getParentLogger() { return null; }
            @Override public <T> T unwrap(Class<T> c) throws SQLException { return pool.unwrap(c); }
            @Override public boolean isWrapperFor(Class<?> c) throws SQLException { return pool.isWrapperFor(c); }
        };
    }
}