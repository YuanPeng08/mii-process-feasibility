
package de.medizininformatik_initiative.process.feasibility.service;

import dev.dsf.bpe.v1.ProcessPluginApi;

import dev.dsf.bpe.v1.activity.AbstractServiceDelegate;
import dev.dsf.bpe.v1.variables.Variables;
import dev.dsf.fhir.client.FhirWebserviceClient;
import org.camunda.bpm.engine.delegate.BpmnError;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Library;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;

import java.util.Collections;
import java.util.Map;

import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.*;


/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class DownloadCohortDefinition extends AbstractServiceDelegate
        implements InitializingBean {

    private static final Logger logger =
            LoggerFactory.getLogger(DownloadCohortDefinition.class);

    public DownloadCohortDefinition(ProcessPluginApi api) {
        super(api);
    }

    @Override
    protected void doExecute(
            DelegateExecution execution, Variables variables) {

        logger.info("Downloading cohort definition");

        try {var task = variables.getStartTask();
        var libraryId = getLibraryId(task);

        var client = api.getFhirWebserviceClientProvider()
                .getWebserviceClient(libraryId.getBaseUrl());

        var library = getLibrary(libraryId, client, task);

        variables.setResource(
                VARIABLE_COHORT_DEFINITION, library);
        } catch (BpmnError e) {

            throw e;

        } catch (Exception e) {

            logger.error(
                    "Failed to download cohort definition", e);

            throw new BpmnError(
                    ERROR_COHORT_RECEPTION_FAILED,
                    "Failed to download cohort definition");
        }
    }

    private IdType getLibraryId(Task task) {

        var libraryRef = api.getTaskHelper()
                .getFirstInputParameterValue(
                        task,
                        CODESYSTEM_COHORT_DISTRIBUTION,
                        CODESYSTEM_COHORT_DISTRIBUTION_VALUE_COHORT_DEFINITION_REFERENCE,
                        Reference.class);

        if (libraryRef.isEmpty()) {
            throw new RuntimeException(
                    "Missing cohort definition reference.");
        }

        var libraryId =
                new IdType(libraryRef.get().getReference());

        if (!libraryId.hasBaseUrl()
                || !libraryId.hasIdPart()
                || !"Library".equals(libraryId.getResourceType())
                || libraryId.hasVersionIdPart()) {

            throw new RuntimeException(
                    "Expected an absolute, versionless Library reference.");
        }

        return libraryId;
    }

    private Library getLibrary(
            IdType libraryId,
            FhirWebserviceClient client,
            Task task) {

        try {
            var bundle = client.searchWithStrictHandling(
                    Library.class,
                    Map.of(
                            "_id",
                            Collections.singletonList(
                                    libraryId.getIdPart())
                    )
            );

            if (bundle.getEntry().size() != 1
                    || !(bundle.getEntry().get(0)
                            .getResource() instanceof Library)) {

                throw new RuntimeException(
                        "Expected exactly one Library resource.");
            }

            return (Library) bundle.getEntry().get(0)
                    .getResource();

        } catch (Exception e) {

            logger.warn(
                    "Error while reading Library with id {} "
                            + "from {}: {} [task: {}]",
                    libraryId.getIdPart(),
                    client.getBaseUrl(),
                    e.getMessage(),
                    api.getTaskHelper()
                            .getLocalVersionlessAbsoluteUrl(task));

            throw e;
        }
    }
}
