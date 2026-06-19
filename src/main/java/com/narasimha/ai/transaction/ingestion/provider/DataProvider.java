package com.narasimha.ai.transaction.ingestion.provider;

import com.narasimha.ai.transaction.entity.TransactionEntity;

import java.util.List;

public interface DataProvider {

    List<TransactionEntity> fetchTransactions();

}