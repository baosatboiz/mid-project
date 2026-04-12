package com.example.orderservice.interfaces.rest.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderCreateRequest {

    @NotEmpty
    private List<@Valid OrderItemRequest> items;

    @JsonIgnore
    private final Map<String, Object> unsupportedFields = new LinkedHashMap<>();

    @JsonAnySetter
    void addUnsupportedField(String fieldName, Object value) {
        unsupportedFields.put(fieldName, value);
    }

    @AssertTrue(message = "Unsupported fields are not allowed")
    @JsonIgnore
    public boolean hasNoUnsupportedFields() {
        return unsupportedFields.isEmpty();
    }
}
