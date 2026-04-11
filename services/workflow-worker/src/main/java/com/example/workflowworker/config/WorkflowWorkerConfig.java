package com.example.workflowworker.config;

import org.camunda.bpm.client.ExternalTaskClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(WorkflowWorkerProperties.class)
public class WorkflowWorkerConfig {

    @Bean
    @ConditionalOnProperty(prefix = "workflow-worker", name = "client-enabled", havingValue = "true", matchIfMissing = true)
    public ExternalTaskClient externalTaskClient(WorkflowWorkerProperties properties) {
        return ExternalTaskClient.create()
                .baseUrl(properties.getCamundaBaseUrl())
                .workerId(properties.getWorkerId())
                .maxTasks(properties.getMaxTasks())
                .asyncResponseTimeout(properties.getAsyncResponseTimeoutMs())
                .build();
    }
}
