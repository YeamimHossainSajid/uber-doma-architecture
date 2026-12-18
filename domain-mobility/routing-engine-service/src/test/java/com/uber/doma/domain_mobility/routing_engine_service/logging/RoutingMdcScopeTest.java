package com.uber.doma.domain_mobility.routing_engine_service.logging;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.slf4j.MDC;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;

/**
 * Unit tests for {@link RoutingMdcScope}.
 *
 * <p>The first group exercises the real SLF4J MDC (behavioural assertions);
 * the second uses Mockito static mocking to verify the exact put/remove
 * interaction counts.</p>
 */
class RoutingMdcScopeTest {

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    @DisplayName("Constructing a scope publishes the route query id to MDC")
    void constructorPublishesQueryId() {
        try (RoutingMdcScope ignored = new RoutingMdcScope("query-123")) {
            assertEquals("query-123", MDC.get(RoutingMdcScope.ROUTE_QUERY_KEY));
        }
    }

    @Test
    @DisplayName("Closing a scope removes the route query id from MDC")
    void closeRemovesQueryId() {
        RoutingMdcScope scope = new RoutingMdcScope("query-456");
        scope.close();

        assertNull(MDC.get(RoutingMdcScope.ROUTE_QUERY_KEY));
    }

    @Test
    @DisplayName("Closing twice is safe and leaves the MDC clean")
    void closeIsIdempotent() {
        RoutingMdcScope scope = new RoutingMdcScope("query-789");

        scope.close();
        scope.close();

        assertNull(MDC.get(RoutingMdcScope.ROUTE_QUERY_KEY));
    }

    @Test
    @DisplayName("Nested scopes: inner close removes the key and outer close is safe")
    void nestedScopesRemoveOnInnerClose() {
        RoutingMdcScope outer = new RoutingMdcScope("outer");
        try (RoutingMdcScope inner = new RoutingMdcScope("inner")) {
            assertEquals("inner", MDC.get(RoutingMdcScope.ROUTE_QUERY_KEY));
        }

        // RoutingMdcScope removes the key on close rather than restoring a
        // previous value, so the key is absent while the outer scope is open.
        assertNull(MDC.get(RoutingMdcScope.ROUTE_QUERY_KEY));

        outer.close();
        assertNull(MDC.get(RoutingMdcScope.ROUTE_QUERY_KEY));
    }

    @Test
    @DisplayName("Scope publishes exactly one MDC entry and removes exactly one")
    void mdcInteractionsOccurExactlyOnce() {
        try (MockedStatic<MDC> mdc = mockStatic(MDC.class)) {
            RoutingMdcScope scope = new RoutingMdcScope("query-mock");

            mdc.verify(() -> MDC.put(RoutingMdcScope.ROUTE_QUERY_KEY, "query-mock"), times(1));

            scope.close();

            mdc.verify(() -> MDC.remove(RoutingMdcScope.ROUTE_QUERY_KEY), times(1));
        }
    }

    @Test
    @DisplayName("Route query MDC key is stable")
    void mdcKeyConstantIsStable() {
        assertEquals("routeQueryId", RoutingMdcScope.ROUTE_QUERY_KEY);
    }
}
