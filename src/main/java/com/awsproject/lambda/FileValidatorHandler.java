package com.awsproject.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.awsproject.model.ValidationResult;
import com.awsproject.service.S3Service;
import com.awsproject.validator.CsvValidator;
import com.awsproject.validator.FileValidator;
import com.awsproject.validator.JsonValidator;

import java.util.HashMap;
import java.util.Map;

/**
 * Lambda handler that validates file content and uploads to S3
 * 
 * Input format:
 * {
 *   "fileName": "data.csv",
 *   "content": "header1,header2\nvalue1,value2",
 *   "fileType": "CSV",
 *   "bucketName": "my-bucket"
 * }
 * 
 * Output format:
 * {
 *   "statusCode": 200,
 *   "valid": true,
 *   "message": "File validated and uploaded successfully",
 *   "s3Key": "validated/csv/1234567890_data.csv"
 * }
 */
public class FileValidatorHandler implements RequestHandler<Map<String, String>, Map<String, Object>> {

    private final S3Service s3Service;
    private final Map<String, FileValidator> validators;

    public FileValidatorHandler() {
        this.s3Service = new S3Service();
        this.validators = new HashMap<>();
        this.validators.put("CSV", new CsvValidator());
        this.validators.put("JSON", new JsonValidator());
    }

    public FileValidatorHandler(S3Service s3Service) {
        this.s3Service = s3Service;
        this.validators = new HashMap<>();
        this.validators.put("CSV", new CsvValidator());
        this.validators.put("JSON", new JsonValidator());
    }

    @Override
    public Map<String, Object> handleRequest(Map<String, String> input, Context context) {
        LambdaLogger logger = context.getLogger();
        Map<String, Object> response = new HashMap<>();

        try {
            // Extract input parameters
            String fileName = input.get("fileName");
            String content = input.get("content");
            String fileType = input.getOrDefault("fileType", "JSON").toUpperCase();
            String bucketName = input.get("bucketName");

            // Validate input
            if (fileName == null || fileName.isEmpty()) {
                return createErrorResponse(400, "fileName is required");
            }
            if (content == null || content.isEmpty()) {
                return createErrorResponse(400, "content is required");
            }
            if (bucketName == null || bucketName.isEmpty()) {
                return createErrorResponse(400, "bucketName is required");
            }

            logger.log(String.format("Processing file: %s, type: %s, bucket: %s", 
                fileName, fileType, bucketName));

            // Get appropriate validator
            FileValidator validator = validators.get(fileType);
            if (validator == null) {
                return createErrorResponse(400, 
                    String.format("Unsupported file type: %s. Supported types: CSV, JSON", fileType));
            }

            // Validate file content
            ValidationResult validationResult = validator.validate(content);
            logger.log("Validation result: " + validationResult.toString());

            if (!validationResult.isValid()) {
                response.put("statusCode", 400);
                response.put("valid", false);
                response.put("message", validationResult.getMessage());
                return response;
            }

            // Upload to S3
            String s3Key = s3Service.uploadValidatedFile(bucketName, fileName, content, fileType);
            
            if (s3Key == null) {
                return createErrorResponse(500, "Failed to upload file to S3");
            }

            // Success response
            response.put("statusCode", 200);
            response.put("valid", true);
            response.put("message", "File validated and uploaded successfully");
            response.put("validationDetails", validationResult.getMessage());
            response.put("s3Key", s3Key);
            response.put("s3Uri", String.format("s3://%s/%s", bucketName, s3Key));

            logger.log("File processed successfully: " + s3Key);
            return response;

        } catch (Exception e) {
            logger.log("Error processing file: " + e.getMessage());
            return createErrorResponse(500, "Internal error: " + e.getMessage());
        }
    }

    private Map<String, Object> createErrorResponse(int statusCode, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("statusCode", statusCode);
        response.put("valid", false);
        response.put("message", message);
        return response;
    }
}
