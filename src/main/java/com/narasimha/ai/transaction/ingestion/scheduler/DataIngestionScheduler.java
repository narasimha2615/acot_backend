package com.narasimha.ai.transaction.ingestion.scheduler;

import com.narasimha.ai.transaction.service.DataIngestionService;
import com.narasimha.ai.transaction.service.EmbeddingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class DataIngestionScheduler {

    private final DataIngestionService ingestionService;
    private final EmbeddingService embeddingService;

    public DataIngestionScheduler(
            DataIngestionService ingestionService,
            EmbeddingService embeddingService) {

        this.ingestionService = ingestionService;
        this.embeddingService = embeddingService;
    }

    @Scheduled(cron = "0 0 5 * * *")
    public void ingestData() {

        System.out.println(
                "Starting Mock Data Ingestion...");

        Mono.fromRunnable(ingestionService::ingestTransactions)
                .subscribeOn(Schedulers.boundedElastic())
                .doOnSuccess(v -> System.out.println("Mock Data Ingestion completed successfully."))
                .doOnError(e -> System.err.println("Error during data ingestion: " + e.getMessage()))
                .subscribe();
    }

    @Scheduled(fixedDelay = 300000) // Runs every 5 minutes to automatically catch any unembedded records
    public void syncMissingEmbeddings() {
        System.out.println("Starting background check for missing transactional embeddings...");
        Mono.fromRunnable(embeddingService::generateMissingEmbeddings)
                .subscribeOn(Schedulers.boundedElastic())
                .doOnSuccess(v -> System.out.println("Background missing embedding sync completed successfully."))
                .doOnError(e -> System.err.println("Error during background embedding sync: " + e.getMessage()))
                .subscribe();
    }
}
