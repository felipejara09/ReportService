package co.com.bancolombia.sqs;

import co.com.bancolombia.model.report.gateways.StatusChangedEvent;
import co.com.bancolombia.usecase.addapproval.AddApprovalUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class SqsStatusChangedListener {

    private final SqsAsyncClient sqs;
    private final AddApprovalUseCase addUC;
    private final ObjectMapper om;

    @Value("${aws.app.sqs.status-queue-url}") private String queueUrl;

    // esquema del mensaje entrante
    record Incoming(UUID applicationId, Integer newStatusId, BigDecimal amount) {}

    @PostConstruct
    public void start() {
        Flux.interval(Duration.ofSeconds(1))
                .flatMap(tick -> receiveBatch().onErrorResume(e -> {
                    log.error("SQS receive error", e); return Mono.empty();
                }))
                .subscribe();
    }

    private Mono<Void> receiveBatch() {
        var req = ReceiveMessageRequest.builder()
                .queueUrl(queueUrl).waitTimeSeconds(10).maxNumberOfMessages(5).build();

        return Mono.fromFuture(sqs.receiveMessage(req))
                .flatMapMany(resp -> Flux.fromIterable(resp.messages()))
                .flatMap(this::processOne, 1)
                .then();
    }

    private static boolean isApproved(Integer id) { return id != null && id == 2; }

    private Mono<Void> processOne(Message m) {
        try {
            var in = om.readValue(m.body(), Incoming.class);
            if (in.applicationId() != null && isApproved(in.newStatusId())) {
                var amount = in.amount() == null ? BigDecimal.ZERO : in.amount();
                return addUC.execute(in.applicationId().toString(), amount)
                        .doOnSuccess(s -> log.info("Metrics updated appId={}, totalCount={}, totalAmount={}",
                                in.applicationId(), s.totalCount(), s.totalAmount()))
                        .then(delete(m.receiptHandle()));
            }
            return delete(m.receiptHandle());
        } catch (Exception ex) {
            log.error("Invalid message, deleting. body={}", m.body(), ex);
            return delete(m.receiptHandle());
        }
    }

    private Mono<Void> delete(String receiptHandle) {
        var del = DeleteMessageRequest.builder()
                .queueUrl(queueUrl).receiptHandle(receiptHandle).build();
        return Mono.fromFuture(sqs.deleteMessage(del)).then();
    }
}