package com.uber.doma.domain_mobility.routing_engine_service.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the {@link ComputeRouteRequestDto} Bean Validation contract.
 *
 * <p>These tests use the Jakarta Bean Validation reference implementation
 * (Hibernate Validator) in isolation — no Spring context is started.</p>
 */
class ComputeRouteRequestDtoTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    @DisplayName("A fully populated, in-range request has no violations")
    void validRequestHasNoViolations() {
        ComputeRouteRequestDto dto = new ComputeRouteRequestDto(37.7749, -122.4194, 34.0522, -118.2437);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    @DisplayName("Boundary coordinates are accepted")
    void boundaryCoordinatesAreValid() {
        ComputeRouteRequestDto dto = new ComputeRouteRequestDto(-90.0, -180.0, 90.0, 180.0);

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    @DisplayName("Null coordinates are rejected with the documented messages")
    void nullCoordinatesAreRejected() {
        ComputeRouteRequestDto dto = new ComputeRouteRequestDto(null, null, null, null);

        Set<ConstraintViolation<ComputeRouteRequestDto>> violations = validator.validate(dto);

        assertEquals(4, violations.size());
        Set<String> messages = violations.stream()
            .map(ConstraintViolation::getMessage)
            .collect(Collectors.toSet());
        assertTrue(messages.contains("originLat is required"));
        assertTrue(messages.contains("originLng is required"));
        assertTrue(messages.contains("destLat is required"));
        assertTrue(messages.contains("destLng is required"));
    }

    @Test
    @DisplayName("Latitudes outside [-90, 90] are rejected")
    void latitudeOutOfRangeIsRejected() {
        ComputeRouteRequestDto dto = new ComputeRouteRequestDto(90.1, 0.0, -90.1, 0.0);

        Set<String> fields = validatedFields(dto);

        assertEquals(Set.of("originLat", "destLat"), fields);
    }

    @Test
    @DisplayName("Longitudes outside [-180, 180] are rejected")
    void longitudeOutOfRangeIsRejected() {
        ComputeRouteRequestDto dto = new ComputeRouteRequestDto(0.0, -180.1, 0.0, 180.1);

        Set<String> fields = validatedFields(dto);

        assertEquals(Set.of("originLng", "destLng"), fields);
    }

    @Test
    @DisplayName("A partial null with otherwise valid values is rejected")
    void partialNullIsRejected() {
        ComputeRouteRequestDto dto = new ComputeRouteRequestDto(10.0, 20.0, null, 30.0);

        Set<String> fields = validatedFields(dto);

        assertEquals(Set.of("destLat"), fields);
    }

    @Test
    @DisplayName("DTO implements value equality")
    void valueEquality() {
        ComputeRouteRequestDto a = new ComputeRouteRequestDto(1.0, 2.0, 3.0, 4.0);
        ComputeRouteRequestDto b = new ComputeRouteRequestDto(1.0, 2.0, 3.0, 4.0);
        ComputeRouteRequestDto c = new ComputeRouteRequestDto(1.0, 2.0, 3.0, 4.1);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertTrue(a.toString().contains("originLat=1.0"));
    }

    private static Set<String> validatedFields(ComputeRouteRequestDto dto) {
        return validator.validate(dto).stream()
            .map(v -> v.getPropertyPath().toString())
            .collect(Collectors.toSet());
    }
}
