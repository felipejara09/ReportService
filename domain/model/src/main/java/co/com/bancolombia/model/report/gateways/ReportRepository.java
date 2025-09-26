package co.com.bancolombia.model.report.gateways;

import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface ReportRepository {
    Mono<Long> getApprovedTotal();
    Mono<BigDecimal> getApprovedAmountTotal();
    Mono<Snapshot> incrementApprovedTotalIfNotProcessed(String applicationId, BigDecimal amount);
    record Snapshot(Long totalCount, BigDecimal totalAmount) {}
}
