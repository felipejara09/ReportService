package co.com.bancolombia.model.report.gateways;

import java.util.UUID;

public record StatusChangedEvent(
        UUID applicationId,
        Integer newStatusId) {}