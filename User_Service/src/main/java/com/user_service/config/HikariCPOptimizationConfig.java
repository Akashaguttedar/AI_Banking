package com.user_service.config;

import org.springframework.context.annotation.Configuration;

import lombok.extern.slf4j.Slf4j;

/**
 * HikariCP Configuration Properties and Documentation
 * 
 * This configuration is now loaded from application.properties with the following settings:
 * 
 * POOL SIZE CONFIGURATION:
 * - maximum-pool-size: 30 (increased from default 10)
 *   Allows handling of concurrent requests without connection exhaustion
 * - minimum-idle: 5
 *   Maintains ready connections for faster request handling
 * 
 * TIMEOUT CONFIGURATION:
 * - connection-timeout: 60000 ms (1 minute)
 *   Time to wait for a connection before throwing an exception
 * - idle-timeout: 600000 ms (10 minutes)
 *   Time a connection can remain idle before being closed
 * - max-lifetime: 1800000 ms (30 minutes)
 *   Maximum lifetime of a connection in the pool
 * 
 * CONNECTION MANAGEMENT:
 * - auto-commit: true
 *   Enables automatic commit of database operations
 * - connection-test-query: SELECT 1
 *   Query to validate connection health
 * - allow-pool-suspension: false
 *   Prevents accidental pool suspension
 * 
 * PERFORMANCE OPTIMIZATION:
 * - hibernate.jdbc.batch_size: 20
 *   Batches database operations for better throughput
 * - hibernate.order_inserts: true
 *   Orders insert statements for better database optimization
 * - hibernate.order_updates: true
 *   Orders update statements for better database optimization
 */
@Configuration
@Slf4j
public class HikariCPOptimizationConfig {
    
    public HikariCPOptimizationConfig() {
        log.info("========================================");
        log.info("HikariCP Connection Pool Configuration");
        log.info("========================================");
        log.info("Maximum Pool Size: 30 connections");
        log.info("Minimum Idle: 5 connections");
        log.info("Connection Timeout: 60 seconds");
        log.info("Idle Timeout: 10 minutes");
        log.info("Max Lifetime: 30 minutes");
        log.info("Batch Size: 20 operations");
        log.info("========================================");
    }
}
