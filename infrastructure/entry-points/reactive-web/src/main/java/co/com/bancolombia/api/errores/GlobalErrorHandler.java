package co.com.bancolombia.api.errores;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@ControllerAdvice
public class GlobalErrorHandler {
    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ServerResponse> handleBadRequest(Exception ex) {
        record Error(String message) {}
        return ServerResponse.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new Error(ex.getMessage()));
    }
}