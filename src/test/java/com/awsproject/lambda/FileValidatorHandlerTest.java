package com.awsproject.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.awsproject.service.S3Service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileValidatorHandlerTest {

    @Mock
    private S3Service mockS3Service;

    @Mock
    private Context mockContext;

    @Mock
    private LambdaLogger mockLogger;

    private FileValidatorHandler handler;

    @BeforeEach
    void setUp() {
        when(mockContext.getLogger()).thenReturn(mockLogger);
        handler = new FileValidatorHandler(mockS3Service);
    }

    @Test
    void testValidCsvFileProcessingAndUpload() {
        // Arrange
        String csvContent = "name,age,city\nJohn,30,NYC\nJane,25,LA";
        String bucketName = "test-bucket";
        String fileName = "test.csv";
        String expectedS3Key = "validated/csv/123456789_test.csv";

        Map<String, String> input = new HashMap<>();
        input.put("fileName", fileName);
        input.put("content", csvContent);
        input.put("fileType", "CSV");
        input.put("bucketName", bucketName);

        when(mockS3Service.uploadValidatedFile(
            eq(bucketName), 
            eq(fileName), 
            eq(csvContent), 
            eq("CSV")
        )).thenReturn(expectedS3Key);

        // Act
        Map<String, Object> response = handler.handleRequest(input, mockContext);

        // Assert
        assertEquals(200, response.get("statusCode"));
        assertEquals(true, response.get("valid"));
        assertEquals("File validated and uploaded successfully", response.get("message"));
        assertEquals(expectedS3Key, response.get("s3Key"));
        assertTrue(((String) response.get("s3Uri")).contains(bucketName));
        assertTrue(((String) response.get("s3Uri")).contains(expectedS3Key));

        // Verify S3 upload was called
        verify(mockS3Service, times(1)).uploadValidatedFile(
            eq(bucketName), 
            eq(fileName), 
            eq(csvContent), 
            eq("CSV")
        );
    }

    @Test
    void testValidJsonFileProcessingAndUpload() {
        // Arrange
        String jsonContent = "{\"name\":\"John\",\"age\":30,\"city\":\"NYC\"}";
        String bucketName = "test-bucket";
        String fileName = "test.json";
        String expectedS3Key = "validated/json/123456789_test.json";

        Map<String, String> input = new HashMap<>();
        input.put("fileName", fileName);
        input.put("content", jsonContent);
        input.put("fileType", "JSON");
        input.put("bucketName", bucketName);

        when(mockS3Service.uploadValidatedFile(
            eq(bucketName), 
            eq(fileName), 
            eq(jsonContent), 
            eq("JSON")
        )).thenReturn(expectedS3Key);

        // Act
        Map<String, Object> response = handler.handleRequest(input, mockContext);

        // Assert
        assertEquals(200, response.get("statusCode"));
        assertEquals(true, response.get("valid"));
        assertEquals("File validated and uploaded successfully", response.get("message"));
        assertEquals(expectedS3Key, response.get("s3Key"));
        assertTrue(((String) response.get("s3Uri")).contains(bucketName));
        assertTrue(((String) response.get("s3Uri")).contains(expectedS3Key));

        // Verify S3 upload was called
        verify(mockS3Service, times(1)).uploadValidatedFile(
            eq(bucketName), 
            eq(fileName), 
            eq(jsonContent), 
            eq("JSON")
        );
    }

    @Test
    void testMissingFileNameParameter() {
        // Arrange
        Map<String, String> input = new HashMap<>();
        input.put("content", "some content");
        input.put("fileType", "CSV");
        input.put("bucketName", "test-bucket");

        // Act
        Map<String, Object> response = handler.handleRequest(input, mockContext);

        // Assert
        assertEquals(400, response.get("statusCode"));
        assertEquals(false, response.get("valid"));
        assertEquals("fileName is required", response.get("message"));

        // Verify S3 upload was never called
        verify(mockS3Service, never()).uploadValidatedFile(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testMissingContentParameter() {
        // Arrange
        Map<String, String> input = new HashMap<>();
        input.put("fileName", "test.csv");
        input.put("fileType", "CSV");
        input.put("bucketName", "test-bucket");

        // Act
        Map<String, Object> response = handler.handleRequest(input, mockContext);

        // Assert
        assertEquals(400, response.get("statusCode"));
        assertEquals(false, response.get("valid"));
        assertEquals("content is required", response.get("message"));

        // Verify S3 upload was never called
        verify(mockS3Service, never()).uploadValidatedFile(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testMissingBucketNameParameter() {
        // Arrange
        Map<String, String> input = new HashMap<>();
        input.put("fileName", "test.csv");
        input.put("content", "name,age\nJohn,30");
        input.put("fileType", "CSV");

        // Act
        Map<String, Object> response = handler.handleRequest(input, mockContext);

        // Assert
        assertEquals(400, response.get("statusCode"));
        assertEquals(false, response.get("valid"));
        assertEquals("bucketName is required", response.get("message"));

        // Verify S3 upload was never called
        verify(mockS3Service, never()).uploadValidatedFile(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testEmptyFileNameParameter() {
        // Arrange
        Map<String, String> input = new HashMap<>();
        input.put("fileName", "");
        input.put("content", "some content");
        input.put("fileType", "CSV");
        input.put("bucketName", "test-bucket");

        // Act
        Map<String, Object> response = handler.handleRequest(input, mockContext);

        // Assert
        assertEquals(400, response.get("statusCode"));
        assertEquals(false, response.get("valid"));
        assertEquals("fileName is required", response.get("message"));
    }

    @Test
    void testS3UploadFailure() {
        // Arrange
        String csvContent = "name,age\nJohn,30";
        Map<String, String> input = new HashMap<>();
        input.put("fileName", "test.csv");
        input.put("content", csvContent);
        input.put("fileType", "CSV");
        input.put("bucketName", "test-bucket");

        when(mockS3Service.uploadValidatedFile(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(null);

        // Act
        Map<String, Object> response = handler.handleRequest(input, mockContext);

        // Assert
        assertEquals(500, response.get("statusCode"));
        assertEquals(false, response.get("valid"));
        assertEquals("Failed to upload file to S3", response.get("message"));
    }

    @Test
    void testUnsupportedFileType() {
        // Arrange
        Map<String, String> input = new HashMap<>();
        input.put("fileName", "test.xml");
        input.put("content", "<root>content</root>");
        input.put("fileType", "XML");
        input.put("bucketName", "test-bucket");

        // Act
        Map<String, Object> response = handler.handleRequest(input, mockContext);

        // Assert
        assertEquals(400, response.get("statusCode"));
        assertEquals(false, response.get("valid"));
        assertTrue(((String) response.get("message")).contains("Unsupported file type"));
        assertTrue(((String) response.get("message")).contains("XML"));
    }

    @Test
    void testDefaultFileTypeIsJson() {
        // Arrange
        String jsonContent = "{\"key\":\"value\"}";
        String bucketName = "test-bucket";
        String fileName = "test.json";
        String expectedS3Key = "validated/json/123456789_test.json";

        Map<String, String> input = new HashMap<>();
        input.put("fileName", fileName);
        input.put("content", jsonContent);
        input.put("bucketName", bucketName);
        // Note: fileType is not specified

        when(mockS3Service.uploadValidatedFile(
            eq(bucketName), 
            eq(fileName), 
            eq(jsonContent), 
            eq("JSON")
        )).thenReturn(expectedS3Key);

        // Act
        Map<String, Object> response = handler.handleRequest(input, mockContext);

        // Assert
        assertEquals(200, response.get("statusCode"));
        assertEquals(true, response.get("valid"));
        
        // Verify S3 upload was called with JSON type
        verify(mockS3Service, times(1)).uploadValidatedFile(
            eq(bucketName), 
            eq(fileName), 
            eq(jsonContent), 
            eq("JSON")
        );
    }
}
