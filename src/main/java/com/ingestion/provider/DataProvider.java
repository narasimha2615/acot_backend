package com.ingestion.provider;

import com.transaction.entity.TransactionEntity;

import java.util.List;

public interface DataProvider {

    List<TransactionEntity> fetchTransactions();

}