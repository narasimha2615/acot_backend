package com.search.dto;

import java.util.List;

public record GeminiEmbeddingResponse(
        List<Double> embedding) {
}