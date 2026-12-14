package de.medizininformatik_initiative.process.feasibility.service;

import de.medizininformatik_initiative.process.feasibility.util.StaleTaskException;
import dev.dsf.bpe.v1.ProcessPluginApi;
import dev.dsf.bpe.v1.activity.AbstractServiceDelegate;
import dev.dsf.bpe.v1.variables.Variables;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.hl7.fhir.r4.model.Endpoint;
import org.hl7.fhir.r4.model.Organization;
import org.hl7.fhir.r4.model.Reference;
import org.hl7.fhir.r4.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.stream.Collectors;

import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.*;
import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsFeasibility.DIC;
import org.hl7.fhir.r4.model.Identifier;


/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class SelectCohortDistributionRequestTargets extends AbstractServiceDelegate {

    private static final Logger logger = LoggerFactory.getLogger(SelectCohortDistributionRequestTargets.class);

    private final Duration taskRequestTimeout;

    public SelectCohortDistributionRequestTargets(ProcessPluginApi api, Duration taskRequestTimeout) {

	super(api);
	this.taskRequestTimeout = taskRequestTimeout;
    }

    @Override
    protected void doExecute(DelegateExecution execution, Variables variables) {

	logger.info("Selecting cohort distribution targets");

	var startTask = checkRequestDate(variables.getStartTask());

	var organizationProvider = api.getOrganizationProvider();

	var client = api.getFhirWebserviceClientProvider().getLocalWebserviceClient();
	
	var parentOrganizationIdentifier = new Identifier()
	            .setSystem(PARENT_ORGANIZATION_IDENTIFIER_SYSTEM)
	            .setValue(PARENT_ORGANIZATION_IDENTIFIER_VALUE);


	var targets = organizationProvider.getOrganizations(parentOrganizationIdentifier, DIC).stream()
		.filter(Organization::hasEndpoint).filter(Organization::hasIdentifier).map(organization -> {

		    var organizationIdentifier = organization.getIdentifierFirstRep();

		    var path = URI.create(organization.getEndpointFirstRep().getReference()).getPath();

		    var endpoint = client.read(Endpoint.class, path.substring(path.lastIndexOf("/") + 1));

		    return variables.createTarget(organizationIdentifier.getValue(),
			    endpoint.getIdentifierFirstRep().getValue(), endpoint.getAddress(),
			    UUID.randomUUID().toString());
		}).collect(Collectors.toList());

	if (targets.isEmpty()) {
	    throw new IllegalStateException("No cohort distribution targets found.");
	}

	targets.forEach(t -> logger.debug("Distribution target: {}", t.getOrganizationIdentifierValue()));

	String cohortDefinitionReference = getCohortDefinitionReference(startTask);

	variables.setTargets(variables.createTargets(targets));

	variables.setString(VARIABLE_COHORT_DEFINITION_REFERENCE, cohortDefinitionReference);

	logger.info("Selected {} cohort distribution targets", targets.size());
    }

    private String getCohortDefinitionReference(Task task) {

	var libraryRef = api.getTaskHelper().getFirstInputParameterValue(task, CODESYSTEM_COHORT_DISTRIBUTION,
		CODESYSTEM_COHORT_DISTRIBUTION_VALUE_COHORT_DEFINITION_REFERENCE, Reference.class);

	if (libraryRef.isEmpty() || !libraryRef.get().hasReference()) {

	    logger.error("Task is missing the cohort definition reference");

	    throw new IllegalStateException("Missing cohort definition reference");
	}

	String reference = libraryRef.get().getReference();

	URI referenceUri = URI.create(reference);

	if (referenceUri.isAbsolute()) {
	    return reference;
	}

	String baseUrl = api.getFhirWebserviceClientProvider().getLocalWebserviceClient().getBaseUrl();

	return baseUrl.replaceAll("/+$", "") + "/" + reference.replaceFirst("^/+", "");
    }

    private Task checkRequestDate(Task task) {
	var historyBundle = api.getFhirWebserviceClientProvider().getLocalWebserviceClient().history(Task.class,
		task.getIdElement().getIdPart());
	var requestDate = historyBundle.getEntry().stream().filter(entry -> entry.getResource() instanceof Task)
		.map(entry -> (Task) entry.getResource()).filter(t -> t.getStatus() == Task.TaskStatus.REQUESTED)
		.findFirst()
		.orElseThrow(() -> new RuntimeException("No requested task found in history for task: %s"
			.formatted(task.getIdElement().toVersionless().getValue())))
		.getMeta().getLastUpdated().toInstant();
	var currentDate = Instant.now();
	if (requestDate.isBefore(currentDate.minus(taskRequestTimeout))) {
	    var taskId = api.getTaskHelper().getLocalVersionlessAbsoluteUrl(task);
	    logger.error(
		    "Task was requested too long ago [task: {}, request date: {}, current date: {}, request timeout: {}]",
		    taskId, DateTimeFormatter.ISO_INSTANT.format(requestDate),
		    DateTimeFormatter.ISO_INSTANT.format(currentDate), taskRequestTimeout);
	    throw new StaleTaskException(taskId, requestDate, currentDate, taskRequestTimeout);
	} else {
	    return task;
	}
    }

}