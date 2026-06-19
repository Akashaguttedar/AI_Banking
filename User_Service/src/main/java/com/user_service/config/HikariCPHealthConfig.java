package com.user_service.config;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import com.zaxxer.hikari.HikariDataSource;

import lombok.extern.slf4j.Slf4j;

/**
 * Custom Health Indicator for HikariCP Connection Pool Monitoring
 */
@Component("hikari")
@Slf4j
public class HikariCPHealthConfig implements HealthIndicator {

    @Autowired(required = false)
    private HikariDataSource hikariDataSource;

    @Override
    public Health health() {
        try {
            if (hikariDataSource == null || hikariDataSource.isClosed()) {
                log.error("HikariCP pool is closed or not initialized");
                return Health.down()
                        .withDetail("status", "HikariCP pool is closed")
                        .build();
            }

            var poolMXBean = hikariDataSource.getHikariPoolMXBean();
            
            int activeConnections = poolMXBean.getActiveConnections();
            int idleConnections = poolMXBean.getIdleConnections();
            int totalConnections = activeConnections + idleConnections;
            int maxPoolSize = hikariDataSource.getMaximumPoolSize();
            int minIdleConnections = hikariDataSource.getMinimumIdle();
            long connectionTimeout = hikariDataSource.getConnectionTimeout();

            double utilizationPercentage = (double) activeConnections / maxPoolSize * 100;
            Health.Builder healthBuilder;

            if (activeConnections >= maxPoolSize) {
                log.warn("CRITICAL: Connection pool exhausted! Active={}, Max={}", activeConnections, maxPoolSize);
                healthBuilder = Health.down();
            } else if (utilizationPercentage > 80) {
                log.warn("WARNING: Connection pool nearing exhaustion! Utilization={} %", String.format("%.1f", utilizationPercentage));
                healthBuilder = Health.outOfService();
            } else {
                healthBuilder = Health.up();
            }

            return healthBuilder
                    .withDetail("hikariCP.active", activeConnections)
                    .withDetail("hikariCP.idle", idleConnections)
                    .withDetail("hikariCP.total", totalConnections)
                    .withDetail("hikariCP.max", maxPoolSize)
                    .withDetail("hikariCP.minIdle", minIdleConnections)
                    .withDetail("hikariCP.utilization%", String.format("%.2f", utilizationPercentage))
                    .withDetail("hikariCP.connectionTimeout", connectionTimeout + " ms")
                    .withDetail("hikariCP.availableConnections", (maxPoolSize - activeConnections))
                    .build();

        } catch (Exception ex) {
            log.error("Error retrieving HikariCP pool metrics", ex);
            return Health.down()
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }
}
