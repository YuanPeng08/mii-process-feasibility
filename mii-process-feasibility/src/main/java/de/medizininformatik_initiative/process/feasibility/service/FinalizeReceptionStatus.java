
package de.medizininformatik_initiative.process.feasibility.service;

import dev.dsf.bpe.v1.ProcessPluginApi;
import dev.dsf.bpe.v1.activity.AbstractServiceDelegate;
import dev.dsf.bpe.v1.variables.Variables;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Task;
import org.hl7.fhir.r4.model.Task.TaskOutputComponent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.*;


/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class FinalizeReceptionStatus
        extends AbstractServiceDelegate {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    FinalizeReceptionStatus.class);

    public FinalizeReceptionStatus(ProcessPluginApi api) {
        super(api);
    }

    @Override
    protected void doExecute(
            DelegateExecution execution,
            Variables variables) {

        logger.info("Finalizing cohort distribution status");

        Task startTask = variables.getStartTask();

        int successful = 0;
        int failed = 0;
        int unknown = 0;

        for (var target : variables.getTargets().getEntries()) {

            String organizationIdentifier =
                    target.getOrganizationIdentifierValue();

            String correlationKey =
                    target.getCorrelationKey();

            String variableName =
                    VARIABLE_RECEPTION_STATUS + "_"
                            + correlationKey;

            Boolean receptionStatus =
                    (Boolean) execution.getVariable(variableName);

            if (receptionStatus == null) {

                unknown++;

                logger.warn(
                        "No reception status received from {}",
                        organizationIdentifier);

                continue;
            }

            TaskOutputComponent output =
                    createReceptionStatusOutput(
                            organizationIdentifier,
                            receptionStatus);

            startTask.addOutput(output);

            if (receptionStatus) {
                successful++;
            } else {
                failed++;
            }
        }

        logger.info(
                "Cohort distribution finalized: "
                + "successful={}, failed={}, unknown={}",
                successful, failed, unknown);
    }

    private TaskOutputComponent createReceptionStatusOutput(
            String organizationIdentifier,
            boolean receptionStatus) {

        TaskOutputComponent output =
                api.getTaskHelper().createOutput(
                        new BooleanType(receptionStatus),
                        CODESYSTEM_COHORT_DISTRIBUTION,
                        CODESYSTEM_COHORT_DISTRIBUTION_VALUE_RECEPTION_STATUS);

        Identifier identifier = new Identifier()
                .setSystem(ORGANIZATION_IDENTIFIER_SYSTEM)
                .setValue(organizationIdentifier);

        Reference organizationReference = new Reference()
                .setIdentifier(identifier)
                .setType("Organization");

        output.addExtension(
                EXTENSION_COHORT_DISTRIBUTION_DIC,
                organizationReference);

        return output;
    }
}
