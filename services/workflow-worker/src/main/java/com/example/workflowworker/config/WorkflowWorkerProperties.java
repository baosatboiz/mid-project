package com.example.workflowworker.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "workflow-worker")
public class WorkflowWorkerProperties {

    private boolean clientEnabled = true;
    private String camundaBaseUrl = "http://orchestration-service:8086/engine-rest";
    private String workerId = "workflow-worker";
    private int maxTasks = 10;
    private long lockDurationMs = 10_000L;
    private long asyncResponseTimeoutMs = 20_000L;
    private int initialRetries = 3;
    private long retryTimeoutMs = 30_000L;
    private String orderServiceBaseUrl = "http://order-service:8083";
    private String inventoryServiceBaseUrl = "http://inventory-service:8082";
    private String paymentServiceBaseUrl = "http://payment-service:8085";
    private Duration connectTimeout = Duration.ofSeconds(5);
    private Duration readTimeout = Duration.ofSeconds(20);

    public boolean isClientEnabled() {
        return clientEnabled;
    }

    public void setClientEnabled(boolean clientEnabled) {
        this.clientEnabled = clientEnabled;
    }

    public String getCamundaBaseUrl() {
        return camundaBaseUrl;
    }

    public void setCamundaBaseUrl(String camundaBaseUrl) {
        this.camundaBaseUrl = camundaBaseUrl;
    }

    public String getWorkerId() {
        return workerId;
    }

    public void setWorkerId(String workerId) {
        this.workerId = workerId;
    }

    public int getMaxTasks() {
        return maxTasks;
    }

    public void setMaxTasks(int maxTasks) {
        this.maxTasks = maxTasks;
    }

    public long getLockDurationMs() {
        return lockDurationMs;
    }

    public void setLockDurationMs(long lockDurationMs) {
        this.lockDurationMs = lockDurationMs;
    }

    public long getAsyncResponseTimeoutMs() {
        return asyncResponseTimeoutMs;
    }

    public void setAsyncResponseTimeoutMs(long asyncResponseTimeoutMs) {
        this.asyncResponseTimeoutMs = asyncResponseTimeoutMs;
    }

    public int getInitialRetries() {
        return initialRetries;
    }

    public void setInitialRetries(int initialRetries) {
        this.initialRetries = initialRetries;
    }

    public long getRetryTimeoutMs() {
        return retryTimeoutMs;
    }

    public void setRetryTimeoutMs(long retryTimeoutMs) {
        this.retryTimeoutMs = retryTimeoutMs;
    }

    public String getOrderServiceBaseUrl() {
        return orderServiceBaseUrl;
    }

    public void setOrderServiceBaseUrl(String orderServiceBaseUrl) {
        this.orderServiceBaseUrl = orderServiceBaseUrl;
    }

    public String getInventoryServiceBaseUrl() {
        return inventoryServiceBaseUrl;
    }

    public void setInventoryServiceBaseUrl(String inventoryServiceBaseUrl) {
        this.inventoryServiceBaseUrl = inventoryServiceBaseUrl;
    }

    public String getPaymentServiceBaseUrl() {
        return paymentServiceBaseUrl;
    }

    public void setPaymentServiceBaseUrl(String paymentServiceBaseUrl) {
        this.paymentServiceBaseUrl = paymentServiceBaseUrl;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Duration getReadTimeout() {
        return readTimeout;
    }

    public void setReadTimeout(Duration readTimeout) {
        this.readTimeout = readTimeout;
    }
}
