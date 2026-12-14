
package de.medizininformatik_initiative.process.feasibility.service;

import dev.dsf.bpe.v1.ProcessPluginApi;
import dev.dsf.bpe.v1.activity.AbstractServiceDelegate;
import dev.dsf.bpe.v1.variables.Variables;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/*
 * @Author: Yuan Peng (yuan.peng@ukdd.de)
 * */
public class HandleSendError extends AbstractServiceDelegate {

    private static final Logger logger =
            LoggerFactory.getLogger(HandleSendError.class);

    public HandleSendError(ProcessPluginApi api) {
        super(api);
    }

    @Override
    protected void doExecute(
            DelegateExecution execution,
            Variables variables) {

        logger.error(
                "Failed to send cohort distribution request. "
                + "Business key: {}",
                execution.getProcessBusinessKey());
    }
}
