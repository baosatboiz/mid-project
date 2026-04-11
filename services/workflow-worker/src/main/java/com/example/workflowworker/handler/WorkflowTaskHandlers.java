package com.example.workflowworker.handler;

import com.example.workflowworker.client.InventoryServiceClient;
import com.example.workflowworker.client.OrderServiceClient;
import com.example.workflowworker.client.PaymentServiceClient;
import com.example.workflowworker.dto.PaymentInitiationResult;
import com.example.workflowworker.support.ProcessVariableReader;
import com.example.workflowworker.support.TaskFailureSupport;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskService;
import org.camunda.bpm.engine.variable.Variables;
import org.springframework.stereotype.Component;

@Component
public class WorkflowTaskHandlers {

    private final InventoryServiceClient inventoryServiceClient;
    private final OrderServiceClient orderServiceClient;
    private final PaymentServiceClient paymentServiceClient;
    private final ProcessVariableReader processVariableReader;
    private final TaskFailureSupport taskFailureSupport;

    public WorkflowTaskHandlers(
            InventoryServiceClient inventoryServiceClient,
            OrderServiceClient orderServiceClient,
            PaymentServiceClient paymentServiceClient,
            ProcessVariableReader processVariableReader,
            TaskFailureSupport taskFailureSupport
    ) {
        this.inventoryServiceClient = inventoryServiceClient;
        this.orderServiceClient = orderServiceClient;
        this.paymentServiceClient = paymentServiceClient;
        this.processVariableReader = processVariableReader;
        this.taskFailureSupport = taskFailureSupport;
    }

    public void reserveInventory(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        taskFailureSupport.execute("reserve-inventory", externalTask, externalTaskService, () -> {
            String orderId = processVariableReader.getRequiredString(externalTask, "orderId");
            inventoryServiceClient.reserve(orderId, processVariableReader.getOrderItems(externalTask));
            return Variables.createVariables();
        });
    }

    public void updateOrderStockReserved(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        taskFailureSupport.execute("update-order-stock-reserved", externalTask, externalTaskService, () -> {
            String orderId = processVariableReader.getRequiredString(externalTask, "orderId");
            orderServiceClient.updateStatus(orderId, "STOCK_RESERVED", "Inventory reserved successfully");
            return Variables.createVariables();
        });
    }

    public void initiatePayment(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        taskFailureSupport.execute("initiate-payment", externalTask, externalTaskService, () -> {
            String orderId = processVariableReader.getRequiredString(externalTask, "orderId");
            String userId = processVariableReader.getRequiredString(externalTask, "userId");

            PaymentInitiationResult result = paymentServiceClient.initiate(
                    orderId,
                    userId,
                    processVariableReader.getRequiredBigDecimal(externalTask, "totalAmount")
            );

            return Variables.createVariables()
                    .putValue("paymentId", result.paymentId())
                    .putValue("paymentStatus", result.status());
        });
    }

    public void updateOrderPaid(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        taskFailureSupport.execute("update-order-paid", externalTask, externalTaskService, () -> {
            String orderId = processVariableReader.getRequiredString(externalTask, "orderId");
            orderServiceClient.updateStatus(orderId, "PAID", "Payment completed successfully");
            return Variables.createVariables();
        });
    }

    public void confirmInventory(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        taskFailureSupport.execute("confirm-inventory", externalTask, externalTaskService, () -> {
            String orderId = processVariableReader.getRequiredString(externalTask, "orderId");
            inventoryServiceClient.confirm(orderId);
            return Variables.createVariables();
        });
    }

    public void updateOrderConfirmed(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        taskFailureSupport.execute("update-order-confirmed", externalTask, externalTaskService, () -> {
            String orderId = processVariableReader.getRequiredString(externalTask, "orderId");
            orderServiceClient.updateStatus(orderId, "CONFIRMED", "Inventory confirmed after payment");
            return Variables.createVariables();
        });
    }

    public void releaseInventory(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        taskFailureSupport.execute("release-inventory", externalTask, externalTaskService, () -> {
            String orderId = processVariableReader.getRequiredString(externalTask, "orderId");
            inventoryServiceClient.release(orderId, resolvePaymentReason(externalTask));
            return Variables.createVariables();
        });
    }

    public void updateOrderCancelledInventory(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        taskFailureSupport.execute("update-order-cancelled-inventory", externalTask, externalTaskService, () -> {
            String orderId = processVariableReader.getRequiredString(externalTask, "orderId");
            orderServiceClient.updateStatus(orderId, "CANCELLED_BY_INVENTORY", "Inventory reservation failed");
            return Variables.createVariables();
        });
    }

    public void updateOrderCancelledPayment(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        taskFailureSupport.execute("update-order-cancelled-payment", externalTask, externalTaskService, () -> {
            String orderId = processVariableReader.getRequiredString(externalTask, "orderId");
            orderServiceClient.updateStatus(orderId, "CANCELLED_BY_PAYMENT", resolvePaymentReason(externalTask));
            return Variables.createVariables();
        });
    }

    private String resolvePaymentReason(ExternalTask externalTask) {
        String paymentReason = processVariableReader.getOptionalString(externalTask, "paymentReason");
        if (paymentReason == null || paymentReason.isBlank()) {
            return "Payment failed or timed out";
        }
        return paymentReason;
    }
}
