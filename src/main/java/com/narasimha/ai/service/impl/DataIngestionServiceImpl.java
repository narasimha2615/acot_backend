package com.narasimha.ai.service.impl;

import com.narasimha.ai.entity.TransactionEntity;
import com.narasimha.ai.ingestion.provider.DataProvider;
import com.narasimha.ai.repository.TransactionRepository;
import com.narasimha.ai.service.DataIngestionService;
import com.narasimha.ai.service.EmbeddingService;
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