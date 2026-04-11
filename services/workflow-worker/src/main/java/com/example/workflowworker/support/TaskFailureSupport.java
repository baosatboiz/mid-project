package com.example.workflowworker.support;

import com.example.workflowworker.config.WorkflowWorkerProperties;
import com.example.workflowworker.exception.BusinessTaskException;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskService;
import org.camunda.bpm.engine.variable.VariableMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TaskFailureSupport {

    private static final Logger log = LoggerFactory.getLogger(TaskFailureSupport.class);

    private final WorkflowWorkerProperties properties;

    public TaskFailureSupport(WorkflowWorkerProperties properties) {
        this.properties = properties;
    }

    public void execute(
            String topic,
            ExternalTask externalTask,
            ExternalTaskService externalTaskService,
            TaskOperation taskOperation
    ) {
        String orderId = externalTask.getVariable("orderId") == null
                ? "unknown"
                : externalTask.getVariable("orderId").toString();

        try {
            VariableMap variables = taskOperation.run();
            if (variables == null || variables.isEmpty()) {
                externalTaskService.complete(externalTask);
            } else {
                externalTaskService.complete(externalTask, variables);
            }
            log.info("Completed external task topic={} orderId={} taskId={}", topic, orderId, externalTask.getId());
        } catch (BusinessTaskException exception) {
            log.warn("BPMN business error topic={} orderId={} errorCode={} message={}",
                    topic, orderId, exception.getErrorCode(), exception.getMessage());
            externalTaskService.handleBpmnError(externalTask, exception.getErrorCode(), exception.getMessage());
        } catch (Exception exception) {
            int retries = nextRetries(externalTask.getRetries());
            log.error("External task failed topic={} orderId={} retriesRemaining={} message={}",
                    topic, orderId, retries, exception.getMessage());
            externalTaskService.handleFailure(
                    externalTask,
                    exception.getMessage(),
                    exception.getClass().getSimpleName() + ": " + exception.getMessage(),
                    retries,
                    properties.getRetryTimeoutMs()
            );
        }
    }

    private int nextRetries(Integer currentRetries) {
        if (currentRetries == null) {
            return Math.max(properties.getInitialRetries() - 1, 0);
        }
        return Math.max(currentRetries - 1, 0);
    }

    @FunctionalInterface
    public interface TaskOperation {
        VariableMap run();
    }
}
