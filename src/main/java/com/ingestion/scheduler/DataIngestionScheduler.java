package com.ingestion.scheduler;

import com.ingestion.service.DataIngestionService;
import com.embedding.service.EmbeddingService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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
                try {
                        ingestionService.ingestTransactions();
                        System.out.println("Mock Data Ingestion completed successfully.");
                } catch (Exception e) {
                        System.err.println("Error during data ingestion: " + e.getMessage());
                }
        }

        @Scheduled(fixedDelay = 300000) // Runs every 5 minutes to automatically catch any unembedded records
        public void syncMissingEmbeddings() {
                System.out
                                .println("Starting background check for missing transactional, property, and knowledge embeddings...");
                try {
                        embeddingService.generateMissingEmbeddings();
                        System.out.println("Background embedding sync completed successfully.");
                } catch (Exception e) {
                        System.err.println("Error during background embedding sync: " + e.getMessage());
                }
        }

        @Scheduled(cron = "0 0 6 * * *") // Daily at 6:00 AM
        public void recalculateMarketSnapshotsScheduler() {
                System.out.println("Starting daily market snapshot recalculation...");
                try {
                        ingestionService.recalculateMarketSnapshots();
                        System.out.println("Daily market snapshot recalculation completed successfully.");
                } catch (Exception e) {
                        System.err.println("Error during market snapshot recalculation: " + e.getMessage());
                }
        }
}
