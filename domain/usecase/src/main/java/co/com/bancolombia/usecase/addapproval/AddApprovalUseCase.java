package co.com.bancolombia.usecase.addapproval;

import co.com.bancolombia.model.report.gateways.ReportRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class AddApprovalUseCase {
    private final ReportRepository repo;

    public Mono<ReportRepository.Snapshot> execute(String appId, BigDecimal amount) {
        var safe = (amount == null) ? BigDecimal.ZERO : amount;
        return repo.incrementApprovedTotalIfNotProcessed(appId, safe);
    }
}
