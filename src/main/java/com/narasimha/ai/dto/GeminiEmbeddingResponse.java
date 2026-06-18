package com.narasimha.ai.dto;

import java.util.List;

public record GeminiEmbeddingResponse(
        List<Double> embedding) {
}