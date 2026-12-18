package com.uber.doma.domain_mobility.routing_engine_service.routing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StreetNodeTest {

    @Test
    @DisplayName("StreetNode exposes all accessor values")
    void accessorsReturnConstructedValues() {
        StreetNode node = new StreetNode(9_001L, 37.7749, -122.4194, 3);

        assertEquals(9_001L, node.nodeId());
        assertEquals(37.7749, node.latitude());
        assertEquals(-122.4194, node.longitude());
        assertEquals(3, node.hierarchyRank());
    }

    @Test
    @DisplayName("StreetNode implements value equality")
    void valueEquality() {
        StreetNode a = new StreetNode(1L, 10.0, 20.0, 0);
        StreetNode b = new StreetNode(1L, 10.0, 20.0, 0);
        StreetNode c = new StreetNode(2L, 10.0, 20.0, 0);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    @DisplayName("StreetNode preserves boundary coordinates")
    void boundaryCoordinates() {
        StreetNode node = new StreetNode(0L, -90.0, -180.0, Integer.MAX_VALUE);

        assertEquals(-90.0, node.latitude());
        assertEquals(-180.0, node.longitude());
        assertEquals(Integer.MAX_VALUE, node.hierarchyRank());
    }

    @Test
    @DisplayName("StreetNode toString includes component values")
    void toStringIncludesValues() {
        String rendered = new StreetNode(7L, 1.5, 2.5, 4).toString();

        assertTrue(rendered.contains("nodeId=7"));
        assertTrue(rendered.contains("latitude=1.5"));
        assertTrue(rendered.contains("longitude=2.5"));
        assertTrue(rendered.contains("hierarchyRank=4"));
    }
}
