package com.narasimha.ai.transaction.embedding;

import com.narasimha.ai.transaction.entity.TransactionEntity;
import org.springframework.stereotype.Component;

@Component
public class EmbeddingContentBuilder {

    public String buildContent(
            TransactionEntity transaction) {

        return """
                Community: %s
                Project: %s
                Property Type: %s
                Bedrooms: %d
                Size: %.2f sqft
                Price: %s AED
                Price Per Sqft: %.2f AED
                Transaction Date: %s
                """
                .formatted(
                        transaction.getCommunity(),
                        transaction.getProject(),
                        transaction.getPropertyType(),
                        transaction.getBedrooms(),
                        transaction.getSizeSqft(),
                        transaction.getPrice(),
                        transaction.getPricePerSqft(),
                        transaction.getTransactionDate()
                );
    }
}
