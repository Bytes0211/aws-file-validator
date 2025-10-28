package com.awsproject.validator;

import com.awsproject.model.ValidationResult;

public interface FileValidator {
    ValidationResult validate(String content);
    String getFileType();
}
