package de.medizininformatik_initiative.process.feasibility.variables;

/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public final class ConstantsCohortDistribution {

    private ConstantsCohortDistribution() {
    }

    public static final String CODESYSTEM_COHORT_DISTRIBUTION =
            "http://studiennetzwerk.netzwerk-universitaetsmedizin.de/fhir/CodeSystem/cohort-distribution";

    public static final String CODESYSTEM_COHORT_DISTRIBUTION_VALUE_COHORT_DEFINITION_REFERENCE =
            "cohort-definition-reference";

    public static final String CODESYSTEM_COHORT_DISTRIBUTION_VALUE_RECEPTION_STATUS =
            "reception-status";

    public static final String VARIABLE_COHORT_DEFINITION =
            "cohortDefinition";

    public static final String VARIABLE_RECEPTION_STATUS =
            "receptionStatus";
    public static final String VARIABLE_COHORT_DEFINITION_ID =
	        "cohortDefinitionId";

    public static final String PROFILE_COHORT_DEFINITION =
	        "http://studiennetzwerk.netzwerk-universitaetsmedizin.de/fhir/StructureDefinition/library-cohort-definition";
    public static final String ERROR_COHORT_RECEPTION_FAILED =
	        "COHORT_RECEPTION_FAILED";
    public static final String VARIABLE_COHORT_DEFINITION_REFERENCE =
	        "cohortDefinitionReference";
    public static final String PARENT_ORGANIZATION_IDENTIFIER_SYSTEM =
	        "http://dsf.dev/sid/organization-identifier";

    public static final String PARENT_ORGANIZATION_IDENTIFIER_VALUE =
	        "studiennetzwerk-test";
    public static final String EXTENSION_COHORT_DISTRIBUTION_DIC =
	        "http://studiennetzwerk.netzwerk-universitaetsmedizin.de/fhir/StructureDefinition/cohort-distribution-extension-dic";

    public static final String ORGANIZATION_IDENTIFIER_SYSTEM =
	        "http://dsf.dev/sid/organization-identifier";
    public static final String VARIABLE_REQUEST_RATE_BELOW_LIMIT =
	        "requestRateBelowLimit";
    public static final String COHORT_DISTRIBUTION_REQUEST_PROCESS_ID =
	        "studiennetzwerknetzwerk-universitaetsmedizinde_cohortDistributionRequest";

    public static final String COHORT_DISTRIBUTION_EXECUTE_PROCESS_ID =
	        "studiennetzwerknetzwerk-universitaetsmedizinde_cohortDistributionExecute";
}