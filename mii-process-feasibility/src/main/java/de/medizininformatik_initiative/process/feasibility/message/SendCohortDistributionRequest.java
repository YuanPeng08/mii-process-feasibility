
package de.medizininformatik_initiative.process.feasibility.message;

import dev.dsf.bpe.v1.ProcessPluginApi;
import dev.dsf.bpe.v1.activity.AbstractTaskMessageSend;
import dev.dsf.bpe.v1.variables.Variables;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Task;
import org.hl7.fhir.r4.model.Task.ParameterComponent;

import java.util.stream.Stream;

import static com.google.common.base.Preconditions.checkNotNull;
import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.*;

public class SendCohortDistributionRequest
        extends AbstractTaskMessageSend {

    public SendCohortDistributionRequest(ProcessPluginApi api) {
        super(api);
    }

    @Override
    protected Stream<ParameterComponent> getAdditionalInputParameters(
            DelegateExecution execution,
            Variables variables) {

        String cohortDefinitionReference = checkNotNull(
                variables.getString(
                        VARIABLE_COHORT_DEFINITION_REFERENCE),
                "Cohort definition reference not set");

        return Stream.of(api.getTaskHelper().createInput(
                new Reference(cohortDefinitionReference),
                CODESYSTEM_COHORT_DISTRIBUTION,
                CODESYSTEM_COHORT_DISTRIBUTION_VALUE_COHORT_DEFINITION_REFERENCE));
    }

    @Override
    protected void handleIntermediateThrowEventError(
            DelegateExecution execution,
            Variables variables,
            Exception exception,
            String errorMessage) {

        execution.setVariableLocal("sendError", true);
    }

    @Override
    protected void addErrorMessage(
            Task task,
            String errorMessage) {
    }
}
