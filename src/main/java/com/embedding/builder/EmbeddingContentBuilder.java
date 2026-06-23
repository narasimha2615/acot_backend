package com.embedding.builder;

import com.domain.property.entity.Property;
import com.domain.search.entity.KnowledgeDocument;
import com.transaction.entity.TransactionEntity;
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

    public String buildContentForProperty(Property property) {
        return """
                Community: %s
                Project: %s
                Developer: %s
                Property Type: %s
                Bedrooms: %d
                Bathrooms: %d
                Size: %.2f sqft
                Furnished: %s
                Completion Status: %s
                """
                .formatted(
                        property.getCommunity() != null ? property.getCommunity().getName() : "Unknown",
                        property.getProject() != null ? property.getProject().getProjectName() : "Unknown",
                        property.getDeveloper() != null ? property.getDeveloper().getName() : "Unknown",
                        property.getPropertyType(),
                        property.getBedrooms(),
                        property.getBathrooms() != null ? property.getBathrooms() : property.getBedrooms() + 1,
                        property.getBuiltUpArea(),
                        property.getFurnished() != null && property.getFurnished() ? "Yes" : "No",
                        property.getCompletionStatus()
                );
    }

    public String buildContentForKnowledge(KnowledgeDocument document) {
        return """
                Title: %s
                Category: %s
                Content: %s
                """
                .formatted(
                        document.getTitle(),
                        document.getCategory(),
                        document.getContent()
                );
    }
}
