package com.narasimha.ai.sheduler;

import com.narasimha.ai.service.DataIngestionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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

        ingestionService.ingestTransactions();
    }
}
