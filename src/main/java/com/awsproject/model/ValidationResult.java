package com.awsproject.model;

public class ValidationResult {
    private boolean valid;
    private String message;
    private String fileType;

    public ValidationResult(boolean valid, String message, String fileType) {
        this.valid = valid;
        this.message = message;
        this.fileType = fileType;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    @Override
    public String toString() {
        return "ValidationResult{" +
                "valid=" + valid +
                ", message='" + message + '\'' +
                ", fileType='" + fileType + '\'' +
                '}';
    }
}
