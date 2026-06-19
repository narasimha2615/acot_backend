package com.narasimha.ai.orchestrator.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrchestratorRequest {

    @NotBlank(message = "Query cannot be blank")
    private String query;

    private UUID conversationId;
}
