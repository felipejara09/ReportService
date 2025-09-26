package co.com.bancolombia.api;

import co.com.bancolombia.usecase.getreportusecase.GetReportUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class Handler {
    private final GetReportUseCase getUC;

    public Mono<ServerResponse> getReport(ServerRequest request) {
        return getUC.execute()
                .flatMap(s -> ServerResponse.ok().contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(Map.of(
                                "approvedTotalCount",  s.totalCount(),
                                "approvedTotalAmount", s.totalAmount()
                        )))
                .onErrorResume(ex -> {
                    log.error("Error en /reportes", ex);
                    return ServerResponse.status(500)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(Map.of("message", "Error interno procesando el reporte"));
                });
    }
}

