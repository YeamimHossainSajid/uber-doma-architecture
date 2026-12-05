package com.uber.doma.domain_platform.experimentation_flipr_service.grpc;

import com.google.protobuf.Any;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.rpc.ErrorInfo;
import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusException;
import io.grpc.StatusRuntimeException;
import io.grpc.protobuf.StatusProto;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link GrpcExceptionTranslator}: each handler is invoked
 * directly and the resulting status code, description and rich
 * {@link ErrorInfo} details are verified.
 */
class GrpcExceptionTranslatorTest {

    private final GrpcExceptionTranslator translator = new GrpcExceptionTranslator();

    @Test
    void entityNotFoundMapsToNotFound() throws Exception {
        final StatusRuntimeException result =
                translator.handleEntityNotFound(new EntityNotFoundException("flag surge-pricing-v2 not found"));

        assertEquals(Status.Code.NOT_FOUND, result.getStatus().getCode());
        assertEquals("flag surge-pricing-v2 not found", result.getStatus().getDescription());
        assertErrorInfo(result, Status.Code.NOT_FOUND,
                GrpcExceptionTranslator.REASON_ENTITY_NOT_FOUND, "EntityNotFoundException");
    }

    @Test
    void illegalArgumentMapsToInvalidArgument() throws Exception {
        final StatusRuntimeException result =
                translator.handleIllegalArgument(new IllegalArgumentException("flagKey must not be blank"));

        assertEquals(Status.Code.INVALID_ARGUMENT, result.getStatus().getCode());
        assertEquals("flagKey must not be blank", result.getStatus().getDescription());
        assertErrorInfo(result, Status.Code.INVALID_ARGUMENT,
                GrpcExceptionTranslator.REASON_INVALID_ARGUMENT, "IllegalArgumentException");
    }

    @Test
    void illegalArgumentSubclassKeepsItsOwnNameInMetadata() throws Exception {
        final StatusRuntimeException result =
                translator.handleIllegalArgument(new NumberFormatException("not a number"));

        assertEquals(Status.Code.INVALID_ARGUMENT, result.getStatus().getCode());
        assertErrorInfo(result, Status.Code.INVALID_ARGUMENT,
                GrpcExceptionTranslator.REASON_INVALID_ARGUMENT, "NumberFormatException");
    }

    @Test
    void constraintViolationMapsToInvalidArgument() throws Exception {
        final StatusRuntimeException result = translator.handleConstraintViolation(
                new ConstraintViolationException("subjectId: must not be blank", Set.of()));

        assertEquals(Status.Code.INVALID_ARGUMENT, result.getStatus().getCode());
        assertEquals("subjectId: must not be blank", result.getStatus().getDescription());
        assertErrorInfo(result, Status.Code.INVALID_ARGUMENT,
                GrpcExceptionTranslator.REASON_CONSTRAINT_VIOLATION, "ConstraintViolationException");
    }

    @Test
    void missingMessageFallsBackToDefaultDescription() {
        final StatusRuntimeException result =
                translator.handleEntityNotFound(new EntityNotFoundException());

        assertEquals("Requested entity was not found", result.getStatus().getDescription());
    }

    @Test
    void unexpectedExceptionMapsToInternalWithoutLeakingMessage() throws Exception {
        final StatusRuntimeException result = translator.handleUnexpected(
                new IllegalStateException("No safe default configured for flag surge-pricing-v2"));

        assertEquals(Status.Code.INTERNAL, result.getStatus().getCode());
        assertEquals(GrpcExceptionTranslator.INTERNAL_DESCRIPTION, result.getStatus().getDescription());
        assertErrorInfo(result, Status.Code.INTERNAL,
                GrpcExceptionTranslator.REASON_INTERNAL, "IllegalStateException");
    }

    @Test
    void statusRuntimeExceptionPassesThroughUnchanged() {
        final StatusRuntimeException original =
                Status.PERMISSION_DENIED.withDescription("experiment is locked").asRuntimeException();

        assertSame(original, translator.handleStatusRuntimeException(original));
    }

    @Test
    void statusExceptionPassesThroughUnchanged() {
        final StatusException original = Status.ALREADY_EXISTS.asException(new Metadata());

        assertSame(original, translator.handleStatusException(original));
    }

    private static void assertErrorInfo(final StatusRuntimeException result,
                                        final Status.Code expectedCode,
                                        final String expectedReason,
                                        final String expectedExceptionName)
            throws InvalidProtocolBufferException {
        final com.google.rpc.Status rpcStatus = StatusProto.fromThrowable(result);
        assertNotNull(rpcStatus, "rich error details must be attached to the trailers");
        assertEquals(expectedCode.value(), rpcStatus.getCode());
        assertEquals(1, rpcStatus.getDetailsCount());

        final Any detail = rpcStatus.getDetails(0);
        assertTrue(detail.is(ErrorInfo.class));
        final ErrorInfo errorInfo = detail.unpack(ErrorInfo.class);
        assertEquals(expectedReason, errorInfo.getReason());
        assertEquals(GrpcExceptionTranslator.ERROR_DOMAIN, errorInfo.getDomain());
        assertEquals(expectedExceptionName,
                errorInfo.getMetadataOrThrow(GrpcExceptionTranslator.METADATA_EXCEPTION));
    }
}
