
package de.medizininformatik_initiative.process.feasibility.spring.config;

import de.medizininformatik_initiative.process.feasibility.listener.SetCorrelationKeyListener;
import de.medizininformatik_initiative.process.feasibility.message.SendCohortDistributionRequest;
import de.medizininformatik_initiative.process.feasibility.message.SendCohortDistributionResponse;
import de.medizininformatik_initiative.process.feasibility.service.*;

import dev.dsf.bpe.v1.ProcessPluginApi;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import de.medizininformatik_initiative.process.feasibility.CohortDistributionRateLimiter;

import java.time.Duration;

/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
@Configuration
public class CohortDistributionConfig {

    @Autowired
    private ProcessPluginApi api;

    @Value("${de.netzwerk_universitaetsmedizin.cohort_distribution.request_task_timeout:PT5M}")
    private String requestTaskTimeout;
    
    @Value("${de.netzwerk_universitaetsmedizin.cohort_distribution.rate_limit_count:20}")
    private int rateLimitCount;

    @Value("${de.netzwerk_universitaetsmedizin.cohort_distribution.rate_limit_interval:PT1M}")
    private String rateLimitInterval;

    public CohortDistributionConfig() {
    }
    
    @Bean
    public CohortDistributionRateLimiter cohortDistributionRateLimiter() {

        return new CohortDistributionRateLimiter(
                rateLimitCount,
                Duration.parse(rateLimitInterval));
    }
    
    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public EvaluateCohortDistributionRequestRate
            evaluateCohortDistributionRequestRate(
                    CohortDistributionRateLimiter rateLimiter) {

        return new EvaluateCohortDistributionRequestRate(
                api,
                rateLimiter);
    }
    


    // ========================================
    // Request Process
    // ========================================

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public SelectCohortDistributionRequestTargets
            selectCohortDistributionRequestTargets() {

        return new SelectCohortDistributionRequestTargets(
                api,
                Duration.parse(requestTaskTimeout));
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public SendCohortDistributionRequest
            sendCohortDistributionRequest() {

        return new SendCohortDistributionRequest(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public HandleSendError handleSendError() {

        return new HandleSendError(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public StoreReceptionStatus storeReceptionStatus() {

        return new StoreReceptionStatus(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public FinalizeReceptionStatus finalizeReceptionStatus() {

        return new FinalizeReceptionStatus(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public LogReceiveTimeout logReceiveTimeout() {

        return new LogReceiveTimeout(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public SetCorrelationKeyListener setCorrelationKeyListener() {

        return new SetCorrelationKeyListener(api);
    }

    // ========================================
    // Execute Process
    // ========================================

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public DownloadCohortDefinition downloadCohortDefinition() {

        return new DownloadCohortDefinition(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public StoreCohortDefinition storeCohortDefinition() {

        return new StoreCohortDefinition(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public SetNegativeReceptionStatus setNegativeReceptionStatus() {

        return new SetNegativeReceptionStatus(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public SelectResponseTarget selectResponseTarget() {

        return new SelectResponseTarget(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public SendCohortDistributionResponse
            sendCohortDistributionResponse() {

        return new SendCohortDistributionResponse(api);
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public RateLimitExceededTaskRejecter
            rateLimitExceededTaskRejecter() {

        return new RateLimitExceededTaskRejecter(api);
    }
}
