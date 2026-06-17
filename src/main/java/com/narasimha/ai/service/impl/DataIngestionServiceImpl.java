package com.narasimha.ai.service.impl;

import com.narasimha.ai.entity.TransactionEntity;
import com.narasimha.ai.ingestion.provider.DataProvider;
import com.narasimha.ai.repository.TransactionRepository;
import com.narasimha.ai.service.DataIngestionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DataIngestionServiceImpl
        implements DataIngestionService {

    private final DataProvider dataProvider;
    private final TransactionRepository repository;

    public DataIngestionServiceImpl(
            DataProvider dataProvider,
            TransactionRepository repository) {

        this.dataProvider = dataProvider;
        this.repository = repository;
    }

    @Override
    public void ingestTransactions() {

        List<TransactionEntity> transactions =
                dataProvider.fetchTransactions();

        repository.saveAll(transactions);

        System.out.println(
                "Inserted Records: "
                        + transactions.size()
        );
    }
}