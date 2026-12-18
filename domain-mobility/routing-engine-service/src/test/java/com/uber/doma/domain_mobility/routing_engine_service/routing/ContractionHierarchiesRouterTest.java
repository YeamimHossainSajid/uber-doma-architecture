package com.uber.doma.domain_mobility.routing_engine_service.routing;

import com.uber.doma.domain_mobility.routing_engine_service.routing.ContractionHierarchiesRouter.RouteResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link ContractionHierarchiesRouter} and its
 * {@link RouteResult} value object.
 *
 * <p>Every test is deterministic: no Spring context, Docker, or network access
 * is required.</p>
 */
class ContractionHierarchiesRouterTest {

    private ContractionHierarchiesRouter router;

    @BeforeEach
    void setUp() {
        router = new ContractionHierarchiesRouter();
    }

    @Test
    @DisplayName("calculateRoute echoes origin and destination node ids")
    void routeResultCarriesRequestedNodes() {
        RouteResult result = router.calculateRoute(100L, 200L);

        assertEquals(100L, result.originId());
        assertEquals(200L, result.destinationId());
    }

    @Test
    @DisplayName("calculateRoute returns a positive road distance and ETA")
    void routeResultHasPositiveDistanceAndEta() {
        RouteResult result = router.calculateRoute(1L, 2L);

        assertTrue(result.distanceMeters() > 0.0, "distance must be positive");
        assertTrue(result.etaSeconds() > 0, "ETA must be positive");
    }

    @Test
    @DisplayName("calculateRoute produces stable metrics for the same inputs")
    void routeMetricsAreStableForSameInputs() {
        RouteResult first = router.calculateRoute(42L, 43L);
        RouteResult second = router.calculateRoute(42L, 43L);

        assertEquals(first.distanceMeters(), second.distanceMeters());
        assertEquals(first.etaSeconds(), second.etaSeconds());
        assertEquals(first, second, "equal inputs must yield equal records");
        assertNotSame(first, second, "each call must return a fresh result instance");
    }

    @Test
    @DisplayName("Zero node ids are accepted")
    void zeroNodeIdsAreAccepted() {
        RouteResult result = router.calculateRoute(0L, 0L);

        assertEquals(0L, result.originId());
        assertEquals(0L, result.destinationId());
    }

    @Test
    @DisplayName("Negative node ids are handled without failure")
    void negativeNodeIdsAreHandled() {
        RouteResult result = router.calculateRoute(-1L, -2L);

        assertEquals(-1L, result.originId());
        assertEquals(-2L, result.destinationId());
    }

    @Test
    @DisplayName("Large node ids do not overflow the result contract")
    void largeNodeIdsArePreserved() {
        long origin = Long.MAX_VALUE - 1;
        long destination = Long.MAX_VALUE;

        RouteResult result = router.calculateRoute(origin, destination);

        assertEquals(origin, result.originId());
        assertEquals(destination, result.destinationId());
    }

    @Test
    @DisplayName("calculateRoute completes within the interactive routing budget")
    void calculateRouteCompletesQuickly() {
        assertTimeoutPreemptively(
            java.time.Duration.ofSeconds(2),
            () -> router.calculateRoute(10L, 20L));
    }

    @Test
    @DisplayName("Concurrent route calculations do not interfere with each other")
    void concurrentRouteCalculationsAreIsolated() throws Exception {
        int workers = 32;
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Callable<RouteResult>> tasks = new ArrayList<>();
            for (int i = 0; i < workers; i++) {
                long origin = i;
                long destination = i + 1000L;
                tasks.add(() -> router.calculateRoute(origin, destination));
            }

            List<Future<RouteResult>> futures = pool.invokeAll(tasks, 5, TimeUnit.SECONDS);
            for (int i = 0; i < workers; i++) {
                RouteResult result = futures.get(i).get();
                assertEquals(i, result.originId());
                assertEquals(i + 1000L, result.destinationId());
                assertTrue(result.distanceMeters() > 0.0);
                assertTrue(result.etaSeconds() > 0);
            }
        } finally {
            pool.shutdownNow();
            assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS),
                "routing test executor must terminate");
        }
    }

    @Test
    @DisplayName("Router is registered as a Spring service")
    void routerHasSpringStereotype() {
        assertTrue(ContractionHierarchiesRouter.class.isAnnotationPresent(Service.class));
    }

    @Test
    @DisplayName("RouteResult implements value semantics")
    void routeResultHasValueSemantics() {
        RouteResult a = new RouteResult(5L, 6L, 123.5, 60);
        RouteResult b = new RouteResult(5L, 6L, 123.5, 60);
        RouteResult c = new RouteResult(5L, 6L, 124.5, 60);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        org.junit.jupiter.api.Assertions.assertNotEquals(a, c);
        assertTrue(a.toString().contains("originId=5"));
        assertTrue(a.toString().contains("destinationId=6"));
    }
}
