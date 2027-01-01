package com.uber.doma.domain_mobility.routing_engine_service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * Route-computation request payload for a single WGS-84 origin/destination pair.
 * Mirrors the {@code uber.mobility.ComputeRouteRequest} Protocol Buffer contract.
 *
 * <p>All coordinates are expressed in WGS-84 decimal degrees and are non-null
 * ({@code @NotNull}); out-of-range, {@code null}, {@code NaN}, or infinite values
 * are rejected at the validation boundary. {@code 0.0} is a valid coordinate
 * (equator / prime meridian), not an unset sentinel.
 *
 * @param originLat required origin latitude in decimal degrees, inclusive range {@code [-90.0, 90.0]}; never {@code null}
 * @param originLng required origin longitude in decimal degrees, inclusive range {@code [-180.0, 180.0]}; never {@code null}
 * @param destLat   required destination latitude in decimal degrees, inclusive range {@code [-90.0, 90.0]}; never {@code null}
 * @param destLng   required destination longitude in decimal degrees, inclusive range {@code [-180.0, 180.0]}; never {@code null}
 */

public record ComputeRouteRequestDto(
    @NotNull(message = "originLat is required")
    @DecimalMin("-90.0") @DecimalMax("90.0")
    Double originLat,

    @NotNull(message = "originLng is required")
    @DecimalMin("-180.0") @DecimalMax("180.0")
    Double originLng,

    @NotNull(message = "destLat is required")
    @DecimalMin("-90.0") @DecimalMax("90.0")
    Double destLat,

    @NotNull(message = "destLng is required")
    @DecimalMin("-180.0") @DecimalMax("180.0")
    Double destLng
) {}
