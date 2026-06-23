package com.domain.property.specification;

import com.domain.property.entity.Property;
import org.springframework.data.jpa.domain.Specification;

public class PropertySpecification {
    public static Specification<Property> hasType(String type) {
        return (root, query, cb) -> {
            if (type == null || type.trim().isEmpty()) return null;
            return cb.equal(cb.lower(root.get("propertyType")), type.toLowerCase());
        };
    }
}
