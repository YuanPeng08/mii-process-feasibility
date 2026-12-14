
package de.medizininformatik_initiative.process.feasibility.service;

import dev.dsf.bpe.v1.ProcessPluginApi;
import dev.dsf.bpe.v1.activity.AbstractServiceDelegate;
import dev.dsf.bpe.v1.variables.Variables;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.*;

/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class StoreReceptionStatus extends AbstractServiceDelegate {

    private static final Logger logger =
            LoggerFactory.getLogger(StoreReceptionStatus.class);

    public StoreReceptionStatus(ProcessPluginApi api) {
        super(api);
    }

    @Override
    protected void doExecute(
            DelegateExecution execution,
            Variables variables) {

        Task responseTask = variables.getLatestTask();

        BooleanType receptionStatus = api.getTaskHelper()
                .getFirstInputParameterValue(
                        responseTask,
                        CODESYSTEM_COHORT_DISTRIBUTION,
                        CODESYSTEM_COHORT_DISTRIBUTION_VALUE_RECEPTION_STATUS,
                        BooleanType.class)
                .orElseThrow(() -> new IllegalStateException(
                        "Missing reception status"));

        if (!receptionStatus.hasValue()) {
            throw new IllegalStateException(
                    "Reception status has no value");
        }

        var target = variables.getTarget();

        String organizationIdentifier =
                target.getOrganizationIdentifierValue();

        String correlationKey =
                target.getCorrelationKey();

        String variableName =
                VARIABLE_RECEPTION_STATUS + "_" + correlationKey;

        // Store status in the root process instance
        execution.getProcessEngineServices()
                .getRuntimeService()
                .setVariableLocal(
                        execution.getProcessInstanceId(),
                        variableName,
                        receptionStatus.getValue());

        logger.info(
                "Reception status from {}: {}",
                organizationIdentifier,
                receptionStatus.getValue());
    }
}
