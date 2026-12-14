
package de.medizininformatik_initiative.process.feasibility.message;

import dev.dsf.bpe.v1.ProcessPluginApi;
import dev.dsf.bpe.v1.activity.AbstractTaskMessageSend;
import dev.dsf.bpe.v1.variables.Variables;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.hl7.fhir.r4.model.BooleanType;
import org.hl7.fhir.r4.model.Task;

import java.util.stream.Stream;

import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.*;

public class SendCohortDistributionResponse
        extends AbstractTaskMessageSend {

    public SendCohortDistributionResponse(ProcessPluginApi api) {
        super(api);
    }

    @Override
    protected Stream<Task.ParameterComponent> getAdditionalInputParameters(
            DelegateExecution execution,
            Variables variables) {

        Boolean receptionStatus =
                variables.getBoolean(VARIABLE_RECEPTION_STATUS);

        if (receptionStatus == null) {
            throw new IllegalStateException(
                    "Reception status has not been set.");
        }

        return Stream.of(api.getTaskHelper()
                .createInput(
                        new BooleanType(receptionStatus),
                        CODESYSTEM_COHORT_DISTRIBUTION,
                        CODESYSTEM_COHORT_DISTRIBUTION_VALUE_RECEPTION_STATUS));
    }
}
