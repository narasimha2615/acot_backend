package com.narasimha.ai.ingestion.provider;

import com.narasimha.ai.entity.TransactionEntity;

import java.util.List;

public interface DataProvider {

    List<TransactionEntity> fetchTransactions();

}