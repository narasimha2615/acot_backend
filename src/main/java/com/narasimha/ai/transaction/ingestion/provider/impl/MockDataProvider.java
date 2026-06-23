package com.narasimha.ai.transaction.ingestion.provider.impl;

import com.narasimha.ai.transaction.entity.TransactionEntity;
import com.narasimha.ai.transaction.ingestion.provider.DataProvider;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Component
public class MockDataProvider implements DataProvider {

        private final Random random = new Random();

        private static final List<String> COMMUNITIES = List.of(
                        "Dubai Marina",
                        "Downtown Dubai",
                        "Business Bay",
                        "Palm Jumeirah",
                        "JVC");

        private static final List<String> PROJECTS = List.of(
                        "Marina Heights",
                        "Downtown Views",
                        "Palm Residences",
                        "Bay Tower",
                        "JVC Central");

        @Override
        public List<TransactionEntity> fetchTransactions() {

                List<TransactionEntity> transactions = new ArrayList<>();

                for (int i = 0; i < 1000; i++) {

                        LocalDate transactionDate = LocalDate.now()
                                        .minusDays(
                                                        random.nextInt(3650));

                        int year = transactionDate.getYear();

                        double size = 500 + random.nextInt(3000);

                        double appreciationMultiplier = 1 + ((year - 2016) * 0.08);

                        double basePrice = 500000 + random.nextInt(2500000);

                        BigDecimal price = BigDecimal.valueOf(
                                        basePrice * appreciationMultiplier);

                        TransactionEntity transaction = new TransactionEntity();

                        transaction.setTransactionId(
                                        UUID.randomUUID().toString());

                        transaction.setSource("MOCK_DLD");

                        transaction.setCommunity(
                                        COMMUNITIES.get(
                                                        random.nextInt(COMMUNITIES.size())));

                        transaction.setProject(
                                        PROJECTS.get(
                                                        random.nextInt(PROJECTS.size())));

                        transaction.setPropertyType(
                                        "Apartment");

                        transaction.setBedrooms(
                                        1 + random.nextInt(5));

                        transaction.setSizeSqft(size);

                        transaction.setPrice(price);

                        transaction.setPricePerSqft(
                                        price.doubleValue() / size);

                        transaction.setTransactionDate(
                                        transactionDate);

                        transaction.setCreatedAt(
                                        LocalDateTime.now());

                        transactions.add(transaction);
                }

                return transactions;
        }
}