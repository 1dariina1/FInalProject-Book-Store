package com.epam.rd.autocode.spring.project.exception;

import java.util.List;
import java.util.Map;

public class EmployeeHasDependenciesException extends RuntimeException {

    private final List<Map<String, Object>> dependencies;

    public EmployeeHasDependenciesException(String message, List<Map<String, Object>> dependencies) {
        super(message);
        this.dependencies = dependencies;
    }

    public List<Map<String, Object>> getDependencies() {
        return dependencies;
    }
}
