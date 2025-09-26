package co.com.bancolombia.model.report;
import lombok.*;


@Value
@Builder(toBuilder = true)
public class ReportMetric {
    String metric;
    long value;
}
