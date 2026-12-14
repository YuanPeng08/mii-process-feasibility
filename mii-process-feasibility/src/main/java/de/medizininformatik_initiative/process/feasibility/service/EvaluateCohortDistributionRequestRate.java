
package de.medizininformatik_initiative.process.feasibility.service;

import de.medizininformatik_initiative.process.feasibility.CohortDistributionRateLimiter;

import dev.dsf.bpe.v1.ProcessPluginApi;
import dev.dsf.bpe.v1.activity.AbstractServiceDelegate;
import dev.dsf.bpe.v1.variables.Variables;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.VARIABLE_REQUEST_RATE_BELOW_LIMIT;

/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class EvaluateCohortDistributionRequestRate
        extends AbstractServiceDelegate {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    EvaluateCohortDistributionRequestRate.class);

    private final CohortDistributionRateLimiter rateLimiter;

    public EvaluateCohortDistributionRequestRate(
            ProcessPluginApi api,
            CohortDistributionRateLimiter rateLimiter) {

        super(api);
        this.rateLimiter = rateLimiter;
    }

    @Override
    protected void doExecute(
            DelegateExecution execution,
            Variables variables) {

        boolean belowLimit =
                rateLimiter.countRequestAndCheckLimit();

        variables.setBoolean(
                VARIABLE_REQUEST_RATE_BELOW_LIMIT,
                belowLimit);

        logger.info(
                "Cohort distribution request rate below limit: {}",
                belowLimit);
    }
}
