package com.narasimha.ai.service;

import org.springframework.data.domain.Page;
import com.narasimha.ai.dto.TransactionResponseDto;

public interface TransactionService {

    Page<TransactionResponseDto> getTransactions(
            String community,
            int page,
            int size);

    TransactionResponseDto getTransaction(Long id);
}