package com.narasimha.ai.transaction.dto;

import java.util.List;

public record GeminiEmbeddingResponse(
        List<Double> embedding) {
}