package com.ingestion.service;

public interface DataIngestionService {

    void ingestTransactions();

    void recalculateMarketSnapshots();
}