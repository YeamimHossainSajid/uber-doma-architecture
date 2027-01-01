package com.uber.doma.domain_mobility.routing_engine_service.routing;

/**
 * A vertex in the Gurafu contraction-hierarchy street graph.
 * Mirrors the {@code uber.mobility.StreetNode} Protocol Buffer contract.
 *
 * <p>All components are primitive values and therefore never {@code null}.
 *
 * @param nodeId        opaque graph-vertex identifier (unitless); must not be parsed or assumed stable across graph builds
 * @param latitude      WGS-84 latitude in decimal degrees, inclusive range {@code [-90.0, 90.0]}
 * @param longitude     WGS-84 longitude in decimal degrees, inclusive range {@code [-180.0, 180.0]}
 * @param hierarchyRank dimensionless contraction-hierarchy rank; higher values sit nearer the shortcut overlay ({@code 0} is a valid rank, not an unset sentinel)
 */


public record StreetNode(
    long nodeId,
    double latitude,
    double longitude,
    int hierarchyRank
) {}
