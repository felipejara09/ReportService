package co.com.bancolombia.usecase.addapproval;

import co.com.bancolombia.model.report.gateways.ReportRepository;
import co.com.bancolombia.usecase.addapproval.AddApprovalUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddApprovalUseCaseTest {

    @Mock
    ReportRepository repo;

    @Captor
    ArgumentCaptor<BigDecimal> amountCaptor;

    @Test
    void executesWithProvidedAmount() {
        var appId   = "app-123";
        var amount  = new BigDecimal("10000000");
        var snap    = new ReportRepository.Snapshot(5L, new BigDecimal("25000000"));

        when(repo.incrementApprovedTotalIfNotProcessed(appId, amount)).thenReturn(Mono.just(snap));

        var uc = new AddApprovalUseCase(repo);

        StepVerifier.create(uc.execute(appId, amount))
                .expectNext(snap)
                .verifyComplete();

        verify(repo, times(1)).incrementApprovedTotalIfNotProcessed(eq(appId), eq(amount));
        verifyNoMoreInteractions(repo);
    }

    @Test
    void replacesNullAmountWithZero() {
        var appId   = "app-xyz";
        var expectedSafe = BigDecimal.ZERO;
        var snap    = new ReportRepository.Snapshot(6L, new BigDecimal("27000000"));

        when(repo.incrementApprovedTotalIfNotProcessed(eq(appId), eq(expectedSafe)))
                .thenReturn(Mono.just(snap));

        var uc = new AddApprovalUseCase(repo);

        StepVerifier.create(uc.execute(appId, null))
                .expectNext(snap)
                .verifyComplete();

        verify(repo).incrementApprovedTotalIfNotProcessed(eq(appId), eq(expectedSafe));
        verifyNoMoreInteractions(repo);
    }

    @Test
    void propagatesRepositoryError() {
        var appId  = "boom";
        var amount = new BigDecimal("1");
        var ex = new RuntimeException("db down");

        when(repo.incrementApprovedTotalIfNotProcessed(appId, amount)).thenReturn(Mono.error(ex));

        var uc = new AddApprovalUseCase(repo);

        StepVerifier.create(uc.execute(appId, amount))
                .expectErrorMatches(e -> e == ex)
                .verify();

        verify(repo).incrementApprovedTotalIfNotProcessed(eq(appId), eq(amount));
        verifyNoMoreInteractions(repo);
    }
}
