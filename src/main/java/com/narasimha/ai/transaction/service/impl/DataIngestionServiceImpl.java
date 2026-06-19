package com.narasimha.ai.transaction.service.impl;

import com.narasimha.ai.transaction.entity.TransactionEntity;
import com.narasimha.ai.transaction.ingestion.provider.DataProvider;
import com.narasimha.ai.transaction.repository.TransactionRepository;
import com.narasimha.ai.transaction.service.DataIngestionService;
import com.narasimha.ai.transaction.service.EmbeddingService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DataIngestionServiceImpl
        implements DataIngestionService {

    private final DataProvider dataProvider;
    private final TransactionRepository repository;
    private final EmbeddingService embeddingService;

    public DataIngestionServiceImpl(
            DataProvider dataProvider,
            TransactionRepository repository,
            EmbeddingService embeddingService) {

        this.dataProvider = dataProvider;
        this.repository = repository;
        this.embeddingService = embeddingService;
    }

    @Override
    public void ingestTransactions() {

        List<TransactionEntity> transactions =
                dataProvider.fetchTransactions();

        List<TransactionEntity> savedTransactions = repository.saveAll(transactions);

        System.out.println(
                "Inserted Records: "
                        + savedTransactions.size()
        );

        embeddingService.generateEmbeddings(savedTransactions);
    }
}