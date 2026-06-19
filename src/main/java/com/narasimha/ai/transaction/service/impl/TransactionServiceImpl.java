package com.narasimha.ai.transaction.service.impl;

import com.narasimha.ai.transaction.dto.TransactionResponseDto;
import com.narasimha.ai.transaction.entity.TransactionEntity;
import com.narasimha.ai.transaction.repository.TransactionRepository;
import com.narasimha.ai.transaction.service.TransactionService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionServiceImpl
        implements TransactionService {

    private final TransactionRepository repository;

    public TransactionServiceImpl(
            TransactionRepository repository) {

        this.repository = repository;
    }

    @Override
    public Page<TransactionResponseDto> getTransactions(
            String community,
            int page,
            int size) {

        PageRequest pageable =
                PageRequest.of(page, size);

        Page<TransactionEntity> entityPage;

        System.out.println(
                "Community Filter = [" + community + "]"
        );

        if (community != null &&
                !community.trim().isEmpty()) {

            entityPage =
                    repository
                            .findByCommunityContainingIgnoreCase(
                                    community,
                                    pageable
                            );

        } else {

            entityPage =
                    repository.findAll(pageable);
        }

        List<TransactionResponseDto> dtoList =
                entityPage.getContent()
                        .stream()
                        .map(this::mapToDto)
                        .toList();

        return new PageImpl<>(
                dtoList,
                pageable,
                entityPage.getTotalElements()
        );
    }

    @Override
    public TransactionResponseDto getTransaction(
            Long id) {

        TransactionEntity entity =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Transaction not found: " + id
                                ));

        return mapToDto(entity);
    }

    private TransactionResponseDto mapToDto(
            TransactionEntity entity) {

        TransactionResponseDto dto =
                new TransactionResponseDto();

        dto.setId(entity.getId());
        dto.setCommunity(entity.getCommunity());
        dto.setProject(entity.getProject());
        dto.setPropertyType(entity.getPropertyType());
        dto.setBedrooms(entity.getBedrooms());
        dto.setSizeSqft(entity.getSizeSqft());
        dto.setPrice(entity.getPrice());
        dto.setPricePerSqft(entity.getPricePerSqft());
        dto.setTransactionDate(entity.getTransactionDate());

        return dto;
    }
}