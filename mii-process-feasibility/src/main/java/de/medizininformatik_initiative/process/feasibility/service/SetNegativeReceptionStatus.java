
package de.medizininformatik_initiative.process.feasibility.service;

import dev.dsf.bpe.v1.ProcessPluginApi;
import dev.dsf.bpe.v1.activity.AbstractServiceDelegate;
import dev.dsf.bpe.v1.variables.Variables;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static de.medizininformatik_initiative.process.feasibility.variables.ConstantsCohortDistribution.*;

/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class SetNegativeReceptionStatus
        extends AbstractServiceDelegate {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    SetNegativeReceptionStatus.class);

    public SetNegativeReceptionStatus(ProcessPluginApi api) {
        super(api);
    }

    @Override
    protected void doExecute(
            DelegateExecution execution,
            Variables variables) {

        variables.setBoolean(
                VARIABLE_RECEPTION_STATUS, false);

        logger.warn(
                "Cohort definition reception failed. "
                + "Negative reception status has been set.");
    }
}
