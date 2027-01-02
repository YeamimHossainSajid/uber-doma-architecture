package com.uber.doma.domain_platform.experimentation_flipr_service.resilience;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/** Verifies how the evaluator interacts with its upstream flag store. */
@ExtendWith(MockitoExtension.class)
class ResilientFlagEvaluatorMockitoTest {

    private static final String FLAG = "booking-flow";
    private static final String RIDER = "rider-1";

    @Mock
    private FlagUpstream upstream;

    private ResilientFlagEvaluator evaluator;

    @BeforeEach
    void setUp() {
        evaluator = new ResilientFlagEvaluator(upstream, Map.of(FLAG, "control", "blank-default", " "));
    }

    @Test
    void returnsUpstreamVariantAfterSingleCall() {
        when(upstream.evaluate(FLAG, RIDER)).thenReturn("treatment");

        assertDecision("treatment", FlagDecision.Source.UPSTREAM, evaluator.evaluate(FLAG, RIDER));

        verify(upstream).evaluate(FLAG, RIDER);
        verifyNoMoreInteractions(upstream);
    }

    @Test
    void consultsUpstreamEveryTimeEvenWhenValueIsCached() {
        when(upstream.evaluate(FLAG, RIDER)).thenReturn("treatment-a", "treatment-b");

        assertDecision("treatment-a", FlagDecision.Source.UPSTREAM, evaluator.evaluate(FLAG, RIDER));
        assertDecision("treatment-b", FlagDecision.Source.UPSTREAM, evaluator.evaluate(FLAG, RIDER));

        verify(upstream, times(2)).evaluate(FLAG, RIDER);
    }

    @Test
    void servesMostRecentKnownVariantWhenUpstreamFails() {
        when(upstream.evaluate(FLAG, RIDER))
                .thenReturn("treatment-a", "treatment-b")
                .thenThrow(new IllegalStateException("network partition"));
        evaluator.evaluate(FLAG, RIDER);
        evaluator.evaluate(FLAG, RIDER);

        assertDecision("treatment-b", FlagDecision.Source.LAST_KNOWN, evaluator.evaluate(FLAG, RIDER));

        verify(upstream, times(3)).evaluate(FLAG, RIDER);
    }

    @Test
    void doesNotRetryBeforeServingDefault() {
        when(upstream.evaluate(FLAG, RIDER)).thenThrow(new IllegalStateException("connection reset"));

        assertDecision("control", FlagDecision.Source.DEFAULT, evaluator.evaluate(FLAG, RIDER));

        verify(upstream).evaluate(FLAG, RIDER);
        verifyNoMoreInteractions(upstream);
    }

    @Test
    void doesNotShareLastKnownVariantBetweenSubjects() {
        when(upstream.evaluate(FLAG, RIDER)).thenReturn("treatment");
        when(upstream.evaluate(FLAG, "rider-2")).thenThrow(new IllegalStateException("timeout"));
        evaluator.evaluate(FLAG, RIDER);

        assertDecision("control", FlagDecision.Source.DEFAULT, evaluator.evaluate(FLAG, "rider-2"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void blankUpstreamVariantDoesNotReplaceLastKnownVariant(final String blankVariant) {
        when(upstream.evaluate(FLAG, RIDER)).thenReturn("treatment", blankVariant);
        evaluator.evaluate(FLAG, RIDER);

        assertDecision("treatment", FlagDecision.Source.LAST_KNOWN, evaluator.evaluate(FLAG, RIDER));
    }

    @ParameterizedTest
    @ValueSource(strings = {"unconfigured", "blank-default"})
    void throwsWithUpstreamCauseWhenNoUsableDefaultExists(final String flagKey) {
        final RuntimeException failure = new IllegalStateException("connection reset");
        when(upstream.evaluate(flagKey, RIDER)).thenThrow(failure);

        final IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> evaluator.evaluate(flagKey, RIDER));

        assertEquals("No safe default configured for flag " + flagKey, thrown.getMessage());
        assertSame(failure, thrown.getCause());
        verify(upstream).evaluate(flagKey, RIDER);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void rejectsBlankArgumentsWithoutCallingUpstream(final String blank) {
        assertThrows(IllegalArgumentException.class, () -> evaluator.evaluate(blank, RIDER));
        assertThrows(IllegalArgumentException.class, () -> evaluator.evaluate(FLAG, blank));

        verifyNoInteractions(upstream);
    }

    private static void assertDecision(final String variant, final FlagDecision.Source source,
                                       final FlagDecision actual) {
        assertEquals(new FlagDecision(variant, source), actual);
    }
}
