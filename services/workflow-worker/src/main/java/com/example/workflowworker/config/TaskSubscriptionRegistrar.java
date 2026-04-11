package com.example.workflowworker.config;

import com.example.workflowworker.handler.WorkflowTaskHandlers;
import org.camunda.bpm.client.ExternalTaskClient;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "workflow-worker", name = "client-enabled", havingValue = "true", matchIfMissing = true)
public class TaskSubscriptionRegistrar implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TaskSubscriptionRegistrar.class);

    private final ExternalTaskClient externalTaskClient;
    private final WorkflowWorkerProperties properties;
    private final WorkflowTaskHandlers workflowTaskHandlers;

    public TaskSubscriptionRegistrar(
            ExternalTaskClient externalTaskClient,
            WorkflowWorkerProperties properties,
            WorkflowTaskHandlers workflowTaskHandlers
    ) {
        this.externalTaskClient = externalTaskClient;
        this.properties = properties;
        this.workflowTaskHandlers = workflowTaskHandlers;
    }

    @Override
    public void run(ApplicationArguments args) {
        subscribe("reserve-inventory", workflowTaskHandlers::reserveInventory);
        subscribe("update-order-stock-reserved", workflowTaskHandlers::updateOrderStockReserved);
        subscribe("initiate-payment", workflowTaskHandlers::initiatePayment);
        subscribe("update-order-paid", workflowTaskHandlers::updateOrderPaid);
        subscribe("confirm-inventory", workflowTaskHandlers::confirmInventory);
        subscribe("update-order-confirmed", workflowTaskHandlers::updateOrderConfirmed);
        subscribe("release-inventory", workflowTaskHandlers::releaseInventory);
        subscribe("update-order-cancelled-inventory", workflowTaskHandlers::updateOrderCancelledInventory);
        subscribe("update-order-cancelled-payment", workflowTaskHandlers::updateOrderCancelledPayment);
    }

    private void subscribe(String topic, ExternalTaskHandler handler) {
        externalTaskClient.subscribe(topic)
                .lockDuration(properties.getLockDurationMs())
                .handler(handler)
                .open();

        log.info("Subscribed workflow worker to topic {}", topic);
    }
}
