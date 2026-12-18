package com.uber.doma.domain_mobility.routing_engine_service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Service;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link RoutingEngineService}.
 *
 * <p>The service is intentionally stateless: {@code processDomainWork()} is a
 * boundary entry point into the Gurafu street-graph bounded context. These
 * tests assert the contract (no exceptions, bounded execution time, correct
 * Spring stereotype, repeatable invocations) without booting a Spring context.</p>
 */
class RoutingEngineServiceTest {

    private RoutingEngineService service;

    @BeforeEach
    void setUp() {
        service = new RoutingEngineService();
    }

    @Test
    @DisplayName("processDomainWork executes without throwing")
    void processDomainWorkDoesNotThrow() {
        assertDoesNotThrow(service::processDomainWork);
    }

    @Test
    @DisplayName("processDomainWork completes well within the routing budget")
    void processDomainWorkCompletesWithinBudget() {
        assertTimeoutPreemptively(Duration.ofSeconds(2), service::processDomainWork);
    }

    @Test
    @DisplayName("processDomainWork is repeatable and stateless across invocations")
    void processDomainWorkIsRepeatable() {
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 100; i++) {
                service.processDomainWork();
            }
        });
    }

    @Test
    @DisplayName("RoutingEngineService is registered as a Spring service")
    void serviceHasSpringStereotype() {
        assertTrue(RoutingEngineService.class.isAnnotationPresent(Service.class),
            "RoutingEngineService must remain a Spring-managed @Service");
    }

    @Test
    @DisplayName("RoutingEngineService can be instantiated without dependencies")
    void serviceHasUsableNoArgConstruction() {
        assertNotNull(new RoutingEngineService());
    }
}
