package com.github.saphyra.apphub.service.feature.skyxplore.game.domain;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.processes.Processes;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.Process;
import com.github.saphyra.apphub.test.common.ExceptionValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
public class ProcessesTest {
    private static final UUID PROCESS_ID = UUID.randomUUID();
    private static final UUID EXTERNAL_REFERENCE = UUID.randomUUID();

    @InjectMocks
    private Processes underTest;

    @Mock
    private Process process;

    @Mock
    private Process root;

    @Test
    public void findByIdValidated_notFound() {
        Throwable ex = catchThrowable(() -> underTest.findByIdValidated(PROCESS_ID));

        ExceptionValidator.validateLoggedException(ex, HttpStatus.NOT_FOUND, ErrorCode.DATA_NOT_FOUND);
    }

    @Test
    public void findByIdValidated() {
        underTest.add(process);
        given(process.getProcessId()).willReturn(PROCESS_ID);

        Process result = underTest.findByIdValidated(PROCESS_ID);

        assertThat(result).isEqualTo(process);
    }

    @Test
    public void findByExternalReferenceAndTypeValidated_notFound() {
        Throwable ex = catchThrowable(() -> underTest.findByExternalReferenceAndTypeValidated(EXTERNAL_REFERENCE, ProcessType.WORK));

        ExceptionValidator.validateLoggedException(ex, HttpStatus.NOT_FOUND, ErrorCode.DATA_NOT_FOUND);
    }


    @Test
    public void findByExternalReferenceAndTypeValidated() {
        underTest.add(process);
        given(process.getExternalReference()).willReturn(EXTERNAL_REFERENCE);
        given(process.getType()).willReturn(ProcessType.PRODUCTION_ORDER);

        Process result = underTest.findByExternalReferenceAndTypeValidated(EXTERNAL_REFERENCE, ProcessType.PRODUCTION_ORDER);

        assertThat(result).isEqualTo(process);
    }

    @Test
    public void getByExternalReferenceAndType() {
        underTest.add(process);
        given(process.getExternalReference()).willReturn(EXTERNAL_REFERENCE);
        given(process.getType()).willReturn(ProcessType.PRODUCTION_ORDER);

        List<Process> result = underTest.getByExternalReferenceAndType(EXTERNAL_REFERENCE, ProcessType.PRODUCTION_ORDER);

        assertThat(result).containsExactly(process);
    }

    @Test
    public void getByExternalReference() {
        underTest.add(process);
        given(process.getExternalReference()).willReturn(EXTERNAL_REFERENCE);

        List<Process> result = underTest.getByExternalReference(EXTERNAL_REFERENCE);

        assertThat(result).containsExactly(process);
    }

    @Test
    void getRootOf() {
        underTest.add(process);
        underTest.add(root);

        given(process.getExternalReference()).willReturn(EXTERNAL_REFERENCE);
        given(process.getProcessId()).willReturn(UUID.randomUUID());
        given(root.getProcessId()).willReturn(EXTERNAL_REFERENCE);
        given(root.getExternalReference()).willReturn(PROCESS_ID);

        assertThat(underTest.getRootOf(process)).isEqualTo(root);
    }

    @Test
    void setExisting() {
        underTest.add(process);

        underTest.setExisting();

        then(process).should().setExisting(true);
    }
}