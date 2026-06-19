package com.narasimha.ai.transaction.search;

import com.narasimha.ai.transaction.dto.SearchFilters;
import com.narasimha.ai.transaction.entity.TransactionEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Specification builder for TransactionEntity relational filters.
 */
public class FilterSpecification {

    /**
     * Constructs a Specification from the given search filters.
     *
     * @param filters the structured filters
     * @return JPA Specification for database querying
     */
    public static Specification<TransactionEntity> fromFilters(SearchFilters filters) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filters == null) {
                return cb.conjunction();
            }

            // Property Type
            if (filters.propertyType() != null && !filters.propertyType().isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("propertyType")), 
                        filters.propertyType().toLowerCase().trim()));
            }

            // Bedrooms
            if (filters.bedrooms() != null) {
                predicates.add(cb.equal(root.get("bedrooms"), filters.bedrooms()));
            }

            // Community
            if (filters.community() != null && !filters.community().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("community")), 
                        "%" + filters.community().toLowerCase().trim() + "%"));
            }

            // Project
            if (filters.project() != null && !filters.project().isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("project")), 
                        "%" + filters.project().toLowerCase().trim() + "%"));
            }

            // Price bounds
            if (filters.minPrice() != null) {
                predicates.add(cb.ge(root.get("price"), filters.minPrice()));
            }
            if (filters.maxPrice() != null) {
                predicates.add(cb.le(root.get("price"), filters.maxPrice()));
            }

            // Size bounds
            if (filters.minArea() != null) {
                predicates.add(cb.ge(root.get("sizeSqft"), filters.minArea()));
            }
            if (filters.maxArea() != null) {
                predicates.add(cb.le(root.get("sizeSqft"), filters.maxArea()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
