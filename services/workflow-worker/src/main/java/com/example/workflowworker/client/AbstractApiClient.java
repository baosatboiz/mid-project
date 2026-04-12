package com.example.workflowworker.client;

import com.example.workflowworker.config.WorkflowWorkerProperties;
import com.example.workflowworker.dto.ApiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.http.HttpClient;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

abstract class AbstractApiClient {

    protected final ObjectMapper objectMapper;
    protected final RestTemplate restTemplate;

    protected AbstractApiClient(
            RestTemplateBuilder restTemplateBuilder,
            WorkflowWorkerProperties properties,
            ObjectMapper objectMapper
    ) {
        this.objectMapper = objectMapper;

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.getConnectTimeout())
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.getReadTimeout());

        this.restTemplate = restTemplateBuilder
                .requestFactory(() -> requestFactory)
                .build();
    }

    protected HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    protected ApiResponse<Object> parseErrorBody(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(
                    body,
                    objectMapper.getTypeFactory().constructParametricType(ApiResponse.class, Object.class)
            );
        } catch (JsonProcessingException exception) {
            return null;
        }
    }

    protected String resolveErrorMessage(ApiResponse<?> response, String fallback) {
        if (response == null || response.message() == null || response.message().isBlank()) {
            return fallback;
        }
        return response.message();
    }
}
