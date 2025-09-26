package co.com.bancolombia.config;

import co.com.bancolombia.model.report.gateways.ReportRepository;
import co.com.bancolombia.usecase.addapproval.AddApprovalUseCase;
import co.com.bancolombia.usecase.getreportusecase.GetReportUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;


@Configuration
@ComponentScan(basePackages = "co.com.bancolombia.usecase",
        includeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^.+UseCase$")
        },
        useDefaultFilters = false)
public class UseCasesConfig {
    @Bean
    public AddApprovalUseCase addApprovalUseCase(ReportRepository repo) {
        return new AddApprovalUseCase(repo);
    }

    @Bean
    public GetReportUseCase getReportUseCase(ReportRepository repo) {
        return new GetReportUseCase(repo);
    }
}
