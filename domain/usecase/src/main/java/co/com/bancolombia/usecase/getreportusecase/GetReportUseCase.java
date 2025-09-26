package co.com.bancolombia.usecase.getreportusecase;

import co.com.bancolombia.model.report.gateways.ReportRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class GetReportUseCase {
    private final ReportRepository repo;

    public Mono<ReportRepository.Snapshot> execute() {
        return Mono.zip(repo.getApprovedTotal(), repo.getApprovedAmountTotal())
                .map(t -> new ReportRepository.Snapshot(t.getT1(), t.getT2()));
    }
}
