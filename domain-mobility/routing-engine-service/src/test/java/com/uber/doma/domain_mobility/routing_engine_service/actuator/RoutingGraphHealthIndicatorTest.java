package com.uber.doma.domain_mobility.routing_engine_service.actuator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoutingGraphHealthIndicatorTest {

    private RoutingGraphHealthIndicator indicator;

    @BeforeEach
    void setUp() {
        indicator = new RoutingGraphHealthIndicator();
    }

    @Test
    @DisplayName("Health status is UP while the street graph is loaded")
    void reportsUpStatus() {
        assertEquals(Status.UP, indicator.health().getStatus());
    }

    @Test
    @DisplayName("Health details expose the street graph status and node count")
    void reportsGraphDetails() {
        Health health = indicator.health();

        assertEquals("LOADED", health.getDetails().get("streetGraphStatus"));
        assertEquals(2_450_000, health.getDetails().get("activeRoadNodes"));
    }

    @Test
    @DisplayName("Repeated health checks remain stable")
    void repeatedHealthChecksAreStable() {
        Health first = indicator.health();
        Health second = indicator.health();

        assertEquals(first.getStatus(), second.getStatus());
        assertEquals(first.getDetails(), second.getDetails());
    }
}
