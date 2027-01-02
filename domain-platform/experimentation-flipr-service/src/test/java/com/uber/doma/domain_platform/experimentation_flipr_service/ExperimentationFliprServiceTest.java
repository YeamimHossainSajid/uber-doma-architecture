package com.uber.doma.domain_platform.experimentation_flipr_service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class ExperimentationFliprServiceTest {

    // The service has no collaborators or return value yet; its log line is the only observable outcome.
    @Test
    void processDomainWorkLogsExecution(final CapturedOutput output) {
        new ExperimentationFliprService().processDomainWork();

        assertThat(output).containsOnlyOnce("[ExperimentationFlipr] Executing bounded context domain logic");
    }
}
