package com.narasimha.ai.controller;

import com.narasimha.ai.dto.TransactionResponseDto;
import com.narasimha.ai.service.TransactionService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin("*")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(
            TransactionService transactionService) {

        this.transactionService = transactionService;
    }

    @GetMapping
    public Page<TransactionResponseDto> getTransactions(

            @RequestParam(required = false)
            String community,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size) {

        return transactionService.getTransactions(
                community,
                page,
                size
        );
    }

    @GetMapping("/{id}")
    public TransactionResponseDto getTransaction(
            @PathVariable Long id) {

        return transactionService.getTransaction(id);
    }
}