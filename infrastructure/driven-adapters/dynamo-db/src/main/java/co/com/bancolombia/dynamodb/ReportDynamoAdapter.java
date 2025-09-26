package co.com.bancolombia.dynamodb;

import co.com.bancolombia.model.report.gateways.ReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import software.amazon.awssdk.services.dynamodb.model.TransactionCanceledException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;


@Slf4j
@Repository
@RequiredArgsConstructor
public class ReportDynamoAdapter implements ReportRepository {

    private final DynamoDbAsyncClient dynamo;

    @Value("${aws.app.dynamodb.table}")
    private String table;

    private static final String METRIC_KEY = "approved_total";
    private static final long SEEN_TTL_SECONDS = 7 * 24 * 3600;

    @Override
    public Mono<Long> getApprovedTotal() {
        var req = GetItemRequest.builder()
                .tableName(table)
                .key(Map.of("metric", AttributeValue.builder().s(METRIC_KEY).build()))
                .consistentRead(true)
                .build();

        return Mono.fromFuture(dynamo.getItem(req))
                .map(r -> {
                    var item = r.item();
                    if (item == null || item.isEmpty()) return 0L;
                    return Long.parseLong(item.getOrDefault("value", AttributeValue.builder().n("0").build()).n());
                });
    }

    @Override
    public Mono<BigDecimal> getApprovedAmountTotal() {
        var req = GetItemRequest.builder()
                .tableName(table)
                .key(Map.of("metric", AttributeValue.builder().s(METRIC_KEY).build()))
                .consistentRead(true)
                .build();

        return Mono.fromFuture(dynamo.getItem(req))
                .map(r -> {
                    var item = r.item();
                    if (item == null || item.isEmpty()) return BigDecimal.ZERO;
                    return new BigDecimal(item.getOrDefault("amount", AttributeValue.builder().n("0").build()).n());
                });
    }

    @Override
    public Mono<Snapshot> incrementApprovedTotalIfNotProcessed(String appId, BigDecimal amount) {
        long expireAt = Instant.now().getEpochSecond() + SEEN_TTL_SECONDS;
        if (amount == null) amount = BigDecimal.ZERO;

        var putSeen = TransactWriteItem.builder()
                .put(Put.builder()
                        .tableName(table)
                        .item(Map.of(
                                "metric",  AttributeValue.builder().s("seen#" + appId).build(),
                                "expireAt", AttributeValue.builder().n(Long.toString(expireAt)).build()
                        ))
                        .conditionExpression("attribute_not_exists(metric)")
                        .build())
                .build();


        var updateMetric = TransactWriteItem.builder()
                .update(Update.builder()
                        .tableName(table)
                        .key(Map.of("metric", AttributeValue.builder().s(METRIC_KEY).build()))
                        .updateExpression("ADD #c :one, #a :amt")
                        .expressionAttributeNames(Map.of(
                                "#c", "value",   // conteo (ya existente)
                                "#a", "amount"   // monto total (nuevo)
                        ))
                        .expressionAttributeValues(Map.of(
                                ":one", AttributeValue.builder().n("1").build(),
                                ":amt", AttributeValue.builder().n(amount.toPlainString()).build()
                        ))
                        .build())
                .build();

        var tx = TransactWriteItemsRequest.builder()
                .transactItems(List.of(putSeen, updateMetric))
                .build();

        return Mono.fromFuture(dynamo.transactWriteItems(tx))
                .then(getSnapshot())
                .onErrorResume(TransactionCanceledException.class, e -> {
                    log.warn("TX cancelada (duplicado?) appId={}, reason={}", appId, e.getMessage());
                    return getSnapshot();
                });
    }

    private Mono<Snapshot> getSnapshot() {
        var req = GetItemRequest.builder()
                .tableName(table)
                .key(Map.of("metric", AttributeValue.builder().s(METRIC_KEY).build()))
                .consistentRead(true)
                .build();

        return Mono.fromFuture(dynamo.getItem(req))
                .map(r -> {
                    var item = r.item();
                    long count = 0L;
                    BigDecimal amount = BigDecimal.ZERO;
                    if (item != null && !item.isEmpty()) {
                        count = Long.parseLong(item.getOrDefault("value", AttributeValue.builder().n("0").build()).n());
                        amount = new BigDecimal(item.getOrDefault("amount", AttributeValue.builder().n("0").build()).n());
                    }
                    return new Snapshot(count, amount);
                });
    }
}