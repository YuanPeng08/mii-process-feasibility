
package de.medizininformatik_initiative.process.feasibility.service;

import dev.dsf.bpe.v1.ProcessPluginApi;
import dev.dsf.bpe.v1.activity.AbstractServiceDelegate;
import dev.dsf.bpe.v1.variables.Variables;
import dev.dsf.fhir.client.FhirWebserviceClient;
import org.camunda.bpm.engine.delegate.BpmnError;
import ca.uhn.fhir.rest.server.exceptions.BaseServerResponseException;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.Library;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;

import java.util.UUID;

import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.*;

/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class StoreCohortDefinition extends AbstractServiceDelegate
        implements InitializingBean {

    private static final Logger logger =
            LoggerFactory.getLogger(StoreCohortDefinition.class);

    private final FhirWebserviceClient localWebserviceClient;

    public StoreCohortDefinition(ProcessPluginApi api) {
        super(api);

        this.localWebserviceClient =
                api.getFhirWebserviceClientProvider()
                        .getLocalWebserviceClient();
    }

    @Override
    protected void doExecute(
            DelegateExecution execution, Variables variables) {

        logger.info("Storing cohort definition locally");

        Library receivedLibrary =
                variables.getResource(VARIABLE_COHORT_DEFINITION);

        if (receivedLibrary == null) {
            throw new BpmnError(
                    ERROR_COHORT_RECEPTION_FAILED,
                    "No cohort definition available.");
        }

        Library library = receivedLibrary.copy();

        library.setId((String) null);
        library.getMeta().setVersionId(null);
        library.getMeta().setLastUpdated(null);

        if (!library.getMeta().hasProfile(PROFILE_COHORT_DEFINITION)) {
            library.getMeta().addProfile(PROFILE_COHORT_DEFINITION);
        }

        Bundle transactionResponse;

        try {

            transactionResponse = storeLibrary(library);

        } catch (BaseServerResponseException e) {

            logger.error(
                    "FHIR server rejected cohort definition", e);

            int statusCode = e.getStatusCode();

            if (statusCode == 400
                    || statusCode == 401
                    || statusCode == 403
                    || statusCode == 422) {

                throw new BpmnError(
                        ERROR_COHORT_RECEPTION_FAILED,
                        "FHIR server rejected cohort definition");
            }

            throw e;
        }

        String libraryId = extractLibraryId(transactionResponse);

        variables.setString(
                VARIABLE_COHORT_DEFINITION_ID, libraryId);

        variables.setBoolean(VARIABLE_RECEPTION_STATUS, true);
        logger.info(
                "Cohort definition successfully stored: {}",
                libraryId);
    }

    private Bundle storeLibrary(Library library) {

        Bundle bundle = new Bundle();
        bundle.setType(Bundle.BundleType.TRANSACTION);

        bundle.addEntry()
                .setFullUrl("urn:uuid:" + UUID.randomUUID())
                .setResource(library)
                .getRequest()
                .setMethod(Bundle.HTTPVerb.POST)
                .setUrl("Library");

        return localWebserviceClient.postBundle(bundle);
    }

    private String extractLibraryId(Bundle response) {

        if (response == null
                || response.getType() != Bundle.BundleType.TRANSACTIONRESPONSE
                || response.getEntry().size() != 1) {

            throw new IllegalStateException(
                    "Invalid transaction response.");
        }

        var entry = response.getEntryFirstRep();

        if (!entry.hasResponse()
                || !entry.getResponse().hasStatus()
                || !entry.getResponse().getStatus().startsWith("201")
                || !entry.getResponse().hasLocation()) {

            throw new IllegalStateException(
                    "Library could not be stored successfully.");
        }

        IdType id = new IdType(
                entry.getResponse().getLocation());

        if (!"Library".equals(id.getResourceType())
                || !id.hasIdPart()) {

            throw new IllegalStateException(
                    "Invalid stored Library ID.");
        }

        return id.toUnqualifiedVersionless().getValue();
    }
}
