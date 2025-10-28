package com.awsproject.validator;

import com.awsproject.model.ValidationResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonValidator implements FileValidator {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public ValidationResult validate(String content) {
        if (content == null || content.trim().isEmpty()) {
            return new ValidationResult(false, "JSON content is empty", "JSON");
        }

        try {
            JsonNode rootNode = objectMapper.readTree(content);
            
            String nodeType = rootNode.getNodeType().toString();
            int size = rootNode.isArray() ? rootNode.size() : 
                      rootNode.isObject() ? rootNode.size() : 0;

            return new ValidationResult(true, 
                String.format("Valid JSON (%s with %d elements)", nodeType, size), 
                "JSON");

        } catch (Exception e) {
            return new ValidationResult(false, 
                "Invalid JSON format: " + e.getMessage(), 
                "JSON");
        }
    }

    @Override
    public String getFileType() {
        return "JSON";
    }
}
