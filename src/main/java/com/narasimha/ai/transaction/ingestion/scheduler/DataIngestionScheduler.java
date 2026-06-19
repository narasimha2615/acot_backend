package com.narasimha.ai.transaction.ingestion.scheduler;

import com.narasimha.ai.transaction.service.DataIngestionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class DataIngestionScheduler {

    private final DataIngestionService ingestionService;

    public DataIngestionScheduler(
            DataIngestionService ingestionService) {

        this.ingestionService = ingestionService;
    }

    @Scheduled(cron = "0 0 5 * * *")
    public void ingestData() {

        System.out.println(
                "Starting Mock Data Ingestion..."
        );

        Mono.fromRunnable(ingestionService::ingestTransactions)
                .subscribeOn(Schedulers.boundedElastic())
                .doOnSuccess(v -> System.out.println("Mock Data Ingestion completed successfully."))
                .doOnError(e -> System.err.println("Error during data ingestion: " + e.getMessage()))
                .subscribe();
    }
}
