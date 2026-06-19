package com.narasimha.ai.orchestrator.service;

import java.util.List;

/**
 * Service to simulate RAG (Retrieval-Augmented Generation) document retrieval.
 */
public interface MockRAGService {

    /**
     * Retrieves relevant context chunks based on the natural language query.
     *
     * @param query search query
     * @return list of matching document context chunks
     */
    List<String> retrieveContext(String query);
}
