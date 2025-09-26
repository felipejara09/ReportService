package co.com.bancolombia.usecase.getreportusecase;

import co.com.bancolombia.model.report.gateways.ReportRepository;
import co.com.bancolombia.usecase.getreportusecase.GetReportUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetReportUseCaseTest {

    @Mock
    ReportRepository repo;

    @Test
    void returnsSnapshotMergingCountAndAmount() {
        var count  = 7L;
        var amount = new BigDecimal("12345678.90");

        when(repo.getApprovedTotal()).thenReturn(Mono.just(count));
        when(repo.getApprovedAmountTotal()).thenReturn(Mono.just(amount));

        var uc = new GetReportUseCase(repo);

        StepVerifier.create(uc.execute())
                .expectNext(new ReportRepository.Snapshot(count, amount))
                .verifyComplete();

        verify(repo, times(1)).getApprovedTotal();
        verify(repo, times(1)).getApprovedAmountTotal();
        verifyNoMoreInteractions(repo);
    }

    @Test
    void propagatesErrorWhenCountFails() {
        var ex = new IllegalStateException("count error");

        when(repo.getApprovedTotal()).thenReturn(Mono.error(ex));
        // amount no debería pedirse, pero si se pidiera, lo devolvemos por si acaso
        when(repo.getApprovedAmountTotal()).thenReturn(Mono.just(BigDecimal.ONE));

        var uc = new GetReportUseCase(repo);

        StepVerifier.create(uc.execute())
                .expectErrorMatches(e -> e == ex)
                .verify();

        verify(repo).getApprovedTotal();
        // dependiendo del scheduler de zip, puede que no llegue a pedirse amount; no lo verificamos estrictamente
        verifyNoMoreInteractions(repo);
    }

    @Test
    void propagatesErrorWhenAmountFails() {
        var ex = new IllegalArgumentException("amount error");

        when(repo.getApprovedTotal()).thenReturn(Mono.just(10L));
        when(repo.getApprovedAmountTotal()).thenReturn(Mono.error(ex));

        var uc = new GetReportUseCase(repo);

        StepVerifier.create(uc.execute())
                .expectErrorMatches(e -> e == ex)
                .verify();

        verify(repo).getApprovedTotal();
        verify(repo).getApprovedAmountTotal();
        verifyNoMoreInteractions(repo);
    }
}
