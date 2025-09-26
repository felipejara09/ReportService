package co.com.bancolombia.api.errores;

import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;


import java.util.Map;

public final class ErrorMapper {
    private ErrorMapper() {}
    public static Mono<ServerResponse> forbidden() {
        return ServerResponse.status(403).contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("code","FORBIDDEN"));
    }
    public static Mono<ServerResponse> internal(Throwable e) {
        return ServerResponse.status(500).contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("code","INTERNAL_ERROR"));
    }
}
