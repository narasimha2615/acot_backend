package com.embedding.service.impl;

import com.embedding.builder.EmbeddingContentBuilder;
import com.embedding.client.GeminiEmbeddingClient;
import com.embedding.service.EmbeddingService;
import com.domain.property.entity.Property;
import com.domain.property.repository.PropertyRepository;
import com.domain.embedding.entity.PropertyEmbedding;
import com.domain.embedding.repository.PropertyEmbeddingRepository;
import com.domain.search.entity.KnowledgeDocument;
import com.domain.search.repository.KnowledgeDocumentRepository;
import com.domain.embedding.entity.KnowledgeEmbedding;
import com.domain.embedding.repository.KnowledgeEmbeddingRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.util.retry.Retry;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmbeddingServiceImpl implements EmbeddingService {

    private final GeminiEmbeddingClient embeddingClient;
    private final EmbeddingContentBuilder contentBuilder;
    private final PropertyRepository propertyRepository;
    private final PropertyEmbeddingRepository propertyEmbeddingRepository;
    private final KnowledgeDocumentRepository knowledgeDocumentRepository;
    private final KnowledgeEmbeddingRepository knowledgeEmbeddingRepository;

    public EmbeddingServiceImpl(
            GeminiEmbeddingClient embeddingClient,
            EmbeddingContentBuilder contentBuilder,
            PropertyRepository propertyRepository,
            PropertyEmbeddingRepository propertyEmbeddingRepository,
            KnowledgeDocumentRepository knowledgeDocumentRepository,
            KnowledgeEmbeddingRepository knowledgeEmbeddingRepository) {

        this.embeddingClient = embeddingClient;
        this.contentBuilder = contentBuilder;
        this.propertyRepository = propertyRepository;
        this.propertyEmbeddingRepository = propertyEmbeddingRepository;
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
        this.knowledgeEmbeddingRepository = knowledgeEmbeddingRepository;
    }

    @Override
    public void generatePropertyEmbedding(Property property) {
        if (!propertyEmbeddingRepository.findByProperty_Id(property.getId()).isEmpty()) {
            return;
        }

        String content = contentBuilder.buildContentForProperty(property);
        List<Double> embedding = getEmbeddingWithRetry(content);

        if (embedding == null || embedding.isEmpty()) {
            throw new RuntimeException("Failed to generate embedding for property " + property.getId());
        }

        PropertyEmbedding entity = PropertyEmbedding.builder()
                .property(property)
                .build();
        entity.setContent(content);
        entity.setModelName("gemini-embedding-001");
        entity.setEmbeddingVersion("1.0");

        float[] floatArray = new float[embedding.size()];
        for (int i = 0; i < embedding.size(); i++) {
            floatArray[i] = embedding.get(i).floatValue();
        }
        entity.setEmbedding(floatArray);

        propertyEmbeddingRepository.save(entity);
    }

    @Override
    public void generateKnowledgeEmbedding(KnowledgeDocument document) {
        if (knowledgeEmbeddingRepository.findByDocument_Id(document.getId()).isPresent()) {
            return;
        }

        String content = contentBuilder.buildContentForKnowledge(document);
        List<Double> embedding = getEmbeddingWithRetry(content);

        if (embedding == null || embedding.isEmpty()) {
            throw new RuntimeException("Failed to generate embedding for knowledge doc " + document.getId());
        }

        KnowledgeEmbedding entity = KnowledgeEmbedding.builder()
                .document(document)
                .metadata(document.getMetadata())
                .build();
        entity.setContent(content);
        entity.setModelName("gemini-embedding-001");
        entity.setEmbeddingVersion("1.0");

        float[] floatArray = new float[embedding.size()];
        for (int i = 0; i < embedding.size(); i++) {
            floatArray[i] = embedding.get(i).floatValue();
        }
        entity.setEmbedding(floatArray);

        knowledgeEmbeddingRepository.save(entity);
    }

    private List<Double> getEmbeddingWithRetry(String content) {
        return embeddingClient.generateEmbedding(content)
                .retryWhen(Retry.backoff(5, Duration.ofSeconds(2))
                        .filter(throwable -> {
                            if (throwable instanceof WebClientResponseException) {
                                int statusCode = ((WebClientResponseException) throwable).getStatusCode().value();
                                return statusCode == 429 || statusCode == 503 || statusCode >= 500;
                            }
                            return false;
                        })
                        .doBeforeRetry(retrySignal -> System.out
                                .println("Retrying embedding generation due to API rate limit/error (Attempt: "
                                        + (retrySignal.totalRetries() + 1) + "). Reason: "
                                        + retrySignal.failure().getMessage())))
                .block();
    }

    private boolean isRateLimitError(Exception e) {
        String errorMsg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
        if (errorMsg.contains("429") || errorMsg.contains("quota") || errorMsg.contains("exhausted")
                || errorMsg.contains("too many requests")) {
            System.err.println("Gemini API Rate Limit or Quota Exceeded. Aborting current embedding batch.");
            return true;
        }
        return false;
    }

    @Override
    public void generateMissingEmbeddings() {
        // 1. Property Embeddings Sync
        System.out.println("Scanning database for properties lacking embeddings...");
        List<Property> allProperties = propertyRepository.findAllWithRelations();
        for (Property prop : allProperties) {
            if (propertyEmbeddingRepository.findByProperty_Id(prop.getId()).isEmpty()) {
                try {
                    generatePropertyEmbedding(prop);
                    System.out.println("Embedding generated for property: " + prop.getId());
                    Thread.sleep(8000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("Failed to generate embedding for property " + prop.getId() + ": " + e.getMessage());
                    if (isRateLimitError(e)) break;
                }
            }
        }

        // 2. Knowledge Embeddings Sync
        System.out.println("Scanning database for knowledge documents lacking embeddings...");
        List<KnowledgeDocument> allDocs = knowledgeDocumentRepository.findAll();
        for (KnowledgeDocument doc : allDocs) {
            if (knowledgeEmbeddingRepository.findByDocument_Id(doc.getId()).isEmpty()) {
                try {
                    generateKnowledgeEmbedding(doc);
                    System.out.println("Embedding generated for knowledge document: " + doc.getId());
                    Thread.sleep(8000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("Failed to generate embedding for doc " + doc.getId() + ": " + e.getMessage());
                    if (isRateLimitError(e)) break;
                }
            }
        }
    }
}