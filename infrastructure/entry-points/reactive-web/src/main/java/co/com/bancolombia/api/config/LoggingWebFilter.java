package co.com.bancolombia.api.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;


@Component
@Slf4j
public class LoggingWebFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange ex, WebFilterChain chain) {
        var req = ex.getRequest();
        long t0 = System.currentTimeMillis();
        log.info("[IN] {} {} UA={}", req.getMethod(), req.getURI(), req.getHeaders().getFirst("User-Agent"));
        return chain.filter(ex).doOnTerminate(() -> {
            long ms = System.currentTimeMillis() - t0;
            log.info("[OUT] {} {} status={} time={}ms", req.getMethod(), req.getURI(),
                    ex.getResponse().getStatusCode(), ms);
        });
    }
}

