package com.transaction.service;

import org.springframework.data.domain.Page;
import com.search.dto.TransactionResponseDto;

public interface TransactionService {

    Page<TransactionResponseDto> getTransactions(
            String community,
            int page,
            int size);

    TransactionResponseDto getTransaction(Long id);
}