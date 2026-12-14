
package de.medizininformatik_initiative.process.feasibility;

import de.medizininformatik_initiative.process.feasibility.spring.config.CohortDistributionConfig;

import dev.dsf.bpe.v1.ProcessPluginDefinition;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static com.google.common.base.Preconditions.checkNotNull;
import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.*;

/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class CohortDistributionProcessPluginDefinition
        implements ProcessPluginDefinition {

    public final String version;
    private final LocalDate releaseDate;

    public CohortDistributionProcessPluginDefinition() {

        try (var input =
                CohortDistributionProcessPluginDefinition.class
                        .getClassLoader()
                        .getResourceAsStream("app.properties")) {

            checkNotNull(input);

            var props = new Properties();
            props.load(input);

            this.version = props.getProperty("build.version")
                    .replaceFirst("-.*$", "");

            this.releaseDate = LocalDate.parse(
                    props.getProperty("build.date"));

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Could not load application properties.", e);
        }
    }

    @Override
    public String getName() {
        return "studiennetzwerk-process-cohort-distribution";
    }

    @Override
    public String getVersion() {
        return version;
    }

    @Override
    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    @Override
    public List<String> getProcessModels() {

        return List.of(
                "bpe/cohortDistributionRequest.bpmn",
                "bpe/cohortDistributionExecute.bpmn");
    }
    
    @Override
    public List<Class<?>> getSpringConfigurations() {

        return List.of(CohortDistributionConfig.class);
    }

    @Override
    public Map<String, List<String>> getFhirResourcesByProcessId() {

        // ActivityDefinitions
        var aReq =
                "fhir/ActivityDefinition/cohortDistributionRequest.xml";

        var aExe =
                "fhir/ActivityDefinition/cohortDistributionExecute.xml";

        // CodeSystems
        var cCd =
                "fhir/CodeSystem/cohort-distribution.xml";

        var cFormat =
                "fhir/CodeSystem/cohort-definition-format.xml";

        // ValueSets
        var vCd =
                "fhir/ValueSet/cohort-distribution.xml";

        var vFormat =
                "fhir/ValueSet/cohort-definition-format.xml";

        // Extensions
        var sExtDic =
                "fhir/StructureDefinition/cohort-distribution-extension-dic.xml";

        var sExtFormat =
                "fhir/StructureDefinition/extension-cohort-definition-format.xml";

        // Library profile
        var sLibrary =
                "fhir/StructureDefinition/library-cohort-definition.xml";

        // Task profiles
        var sTReq =
                "fhir/StructureDefinition/cohort-distribution-task-request.xml";

        var sTExe =
                "fhir/StructureDefinition/cohort-distribution-task-execute.xml";

        var sTRes =
                "fhir/StructureDefinition/cohort-distribution-task-response.xml";

        // Initial Task template
        var tTReq =
                "fhir/Task/task-cohort-distribution-request.xml";

        return Map.of(

                COHORT_DISTRIBUTION_EXECUTE_PROCESS_ID,
                List.of(
                        aExe,
                        cCd,
                        cFormat,
                        vCd,
                        vFormat,
                        sExtFormat,
                        sLibrary,
                        sTExe,
                        sTRes),

                COHORT_DISTRIBUTION_REQUEST_PROCESS_ID,
                List.of(
                        aReq,
                        cCd,
                        cFormat,
                        vCd,
                        vFormat,
                        sExtDic,
                        sExtFormat,
                        sLibrary,
                        sTReq,
                        sTExe,
                        sTRes,
                        tTReq));
    }
}
