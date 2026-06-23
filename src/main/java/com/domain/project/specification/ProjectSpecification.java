package com.domain.project.specification;

import com.domain.project.entity.Project;
import org.springframework.data.jpa.domain.Specification;

public class ProjectSpecification {
    public static Specification<Project> hasName(String projectName) {
        return (root, query, cb) -> {
            if (projectName == null || projectName.trim().isEmpty()) return null;
            return cb.like(cb.lower(root.get("projectName")), "%" + projectName.toLowerCase() + "%");
        };
    }
}
