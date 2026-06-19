package com.narasimha.ai.orchestrator.model;

import com.narasimha.ai.dto.SearchFilters;
import java.util.List;
import java.util.Map;

/**
 * Unified response model returned by the central AI Orchestrator.
 */
public class OrchestratorResponse {

    private String intent;
    private String answer;
    private Object data;
    private Map<String, Object> charts;
    private List<String> highlights;
    private List<String> sources;
    private SearchFilters matchedFilters;
    private List<String> relatedQuestions;
    private Long executionTimeMs;
    private Double confidenceScore;
    private List<String> followUpSuggestions;

    // Constructors
    public OrchestratorResponse() {}

    public OrchestratorResponse(
            String intent,
            String answer,
            Object data,
            Map<String, Object> charts,
            List<String> highlights,
            List<String> sources,
            SearchFilters matchedFilters,
            List<String> relatedQuestions,
            Long executionTimeMs,
            Double confidenceScore,
            List<String> followUpSuggestions) {
        this.intent = intent;
        this.answer = answer;
        this.data = data;
        this.charts = charts;
        this.highlights = highlights;
        this.sources = sources;
        this.matchedFilters = matchedFilters;
        this.relatedQuestions = relatedQuestions;
        this.executionTimeMs = executionTimeMs;
        this.confidenceScore = confidenceScore;
        this.followUpSuggestions = followUpSuggestions;
    }

    // Getters and Setters
    public String getIntent() { return intent; }
    public void setIntent(String intent) { this.intent = intent; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }

    public Map<String, Object> getCharts() { return charts; }
    public void setCharts(Map<String, Object> charts) { this.charts = charts; }

    public List<String> getHighlights() { return highlights; }
    public void setHighlights(List<String> highlights) { this.highlights = highlights; }

    public List<String> getSources() { return sources; }
    public void setSources(List<String> sources) { this.sources = sources; }

    public SearchFilters getMatchedFilters() { return matchedFilters; }
    public void setMatchedFilters(SearchFilters matchedFilters) { this.matchedFilters = matchedFilters; }

    public List<String> getRelatedQuestions() { return relatedQuestions; }
    public void setRelatedQuestions(List<String> relatedQuestions) { this.relatedQuestions = relatedQuestions; }

    public Long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(Long executionTimeMs) { this.executionTimeMs = executionTimeMs; }

    public Double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; }

    public List<String> getFollowUpSuggestions() { return followUpSuggestions; }
    public void setFollowUpSuggestions(List<String> followUpSuggestions) { this.followUpSuggestions = followUpSuggestions; }

    // Builder method
    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .intent(this.intent)
                .answer(this.answer)
                .data(this.data)
                .charts(this.charts)
                .highlights(this.highlights)
                .sources(this.sources)
                .matchedFilters(this.matchedFilters)
                .relatedQuestions(this.relatedQuestions)
                .executionTimeMs(this.executionTimeMs)
                .confidenceScore(this.confidenceScore)
                .followUpSuggestions(this.followUpSuggestions);
    }

    public static class Builder {
        private String intent;
        private String answer;
        private Object data;
        private Map<String, Object> charts;
        private List<String> highlights;
        private List<String> sources;
        private SearchFilters matchedFilters;
        private List<String> relatedQuestions;
        private Long executionTimeMs;
        private Double confidenceScore;
        private List<String> followUpSuggestions;

        public Builder intent(String intent) { this.intent = intent; return this; }
        public Builder answer(String answer) { this.answer = answer; return this; }
        public Builder data(Object data) { this.data = data; return this; }
        public Builder charts(Map<String, Object> charts) { this.charts = charts; return this; }
        public Builder highlights(List<String> highlights) { this.highlights = highlights; return this; }
        public Builder sources(List<String> sources) { this.sources = sources; return this; }
        public Builder matchedFilters(SearchFilters matchedFilters) { this.matchedFilters = matchedFilters; return this; }
        public Builder relatedQuestions(List<String> relatedQuestions) { this.relatedQuestions = relatedQuestions; return this; }
        public Builder executionTimeMs(Long executionTimeMs) { this.executionTimeMs = executionTimeMs; return this; }
        public Builder confidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; return this; }
        public Builder followUpSuggestions(List<String> followUpSuggestions) { this.followUpSuggestions = followUpSuggestions; return this; }

        public OrchestratorResponse build() {
            return new OrchestratorResponse(
                    intent, answer, data, charts, highlights, sources,
                    matchedFilters, relatedQuestions, executionTimeMs, confidenceScore, followUpSuggestions
            );
        }
    }
}
