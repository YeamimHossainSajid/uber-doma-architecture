package com.uber.doma.domain_mobility.routing_engine_service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guards the DOMA bounded-context boundaries for the routing engine and
 * verifies the application bootstrap contract.
 */
class RoutingEngineArchitectureRulesTest {

    @Test
    @DisplayName("Routing engine stays inside the mobility bounded context")
    void staysInsideMobilityContext() {
        String currentPkg = RoutingEngineApplication.class.getPackageName();

        assertTrue(currentPkg.startsWith("com.uber.doma.domain_mobility."));
        assertFalse(currentPkg.contains("driver"));
        assertFalse(currentPkg.contains("billing"));
        assertFalse(currentPkg.contains("trip"));
    }

    @Test
    @DisplayName("Application is a Spring Boot entry point")
    void applicationIsSpringBootEntryPoint() {
        assertTrue(RoutingEngineApplication.class.isAnnotationPresent(SpringBootApplication.class));
    }

    @Test
    @DisplayName("Application exposes a public static main method")
    void applicationExposesMainMethod() throws NoSuchMethodException {
        Method main = RoutingEngineApplication.class.getMethod("main", String[].class);

        assertTrue(Modifier.isPublic(main.getModifiers()));
        assertTrue(Modifier.isStatic(main.getModifiers()));
        assertEquals(void.class, main.getReturnType());
    }
}
