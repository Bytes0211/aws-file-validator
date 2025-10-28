package com.awsproject.validator;

import com.awsproject.model.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonValidatorTest {

    private JsonValidator validator;

    @BeforeEach
    void setUp() {
        validator = new JsonValidator();
    }

    @Test
    void testValidJsonObject() {
        // Arrange
        String jsonContent = "{\"name\":\"John\",\"age\":30,\"city\":\"NYC\"}";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
        assertTrue(result.getMessage().contains("OBJECT"));
        assertTrue(result.getMessage().contains("3 elements"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testValidJsonArray() {
        // Arrange
        String jsonContent = "[{\"name\":\"John\",\"age\":30},{\"name\":\"Jane\",\"age\":25}]";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
        assertTrue(result.getMessage().contains("ARRAY"));
        assertTrue(result.getMessage().contains("2 elements"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testValidJsonNestedObject() {
        // Arrange
        String jsonContent = "{\"person\":{\"name\":\"John\",\"age\":30},\"address\":{\"city\":\"NYC\",\"zip\":\"10001\"}}";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testValidJsonEmptyObject() {
        // Arrange
        String jsonContent = "{}";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
        assertTrue(result.getMessage().contains("0 elements"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testValidJsonEmptyArray() {
        // Arrange
        String jsonContent = "[]";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
        assertTrue(result.getMessage().contains("0 elements"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testInvalidJsonMalformed() {
        // Arrange
        String jsonContent = "{\"name\":\"John\",\"age\":30";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertTrue(result.getMessage().contains("Invalid JSON format"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testInvalidJsonMissingQuotes() {
        // Arrange
        String jsonContent = "{name:\"John\",age:30}";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertTrue(result.getMessage().contains("Invalid JSON format"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testInvalidJsonTrailingComma() {
        // Arrange
        String jsonContent = "{\"name\":\"John\",\"age\":30,}";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertTrue(result.getMessage().contains("Invalid JSON format"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testInvalidJsonUnclosedBracket() {
        // Arrange
        String jsonContent = "[{\"name\":\"John\"},{\"name\":\"Jane\"}";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertTrue(result.getMessage().contains("Invalid JSON format"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testInvalidJsonSingleQuotes() {
        // Arrange
        String jsonContent = "{'name':'John','age':30}";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertTrue(result.getMessage().contains("Invalid JSON format"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testEmptyJsonContent() {
        // Arrange
        String jsonContent = "";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertEquals("JSON content is empty", result.getMessage());
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testNullJsonContent() {
        // Arrange
        String jsonContent = null;

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertEquals("JSON content is empty", result.getMessage());
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testWhitespaceJsonContent() {
        // Arrange
        String jsonContent = "   \n  \n  ";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertEquals("JSON content is empty", result.getMessage());
    }

    @Test
    void testInvalidJsonPlainText() {
        // Arrange
        String jsonContent = "This is just plain text, not JSON";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertTrue(result.getMessage().contains("Invalid JSON format"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testValidJsonString() {
        // Arrange
        String jsonContent = "\"Hello World\"";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testValidJsonNumber() {
        // Arrange
        String jsonContent = "42";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testValidJsonBoolean() {
        // Arrange
        String jsonContent = "true";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testValidJsonNull() {
        // Arrange
        String jsonContent = "null";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
        assertEquals("JSON", result.getFileType());
    }

    @Test
    void testGetFileType() {
        // Act
        String fileType = validator.getFileType();

        // Assert
        assertEquals("JSON", fileType);
    }

    @Test
    void testInvalidJsonMismatchedBraces() {
        // Arrange
        String jsonContent = "{\"name\":\"John\",\"age\":30]";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertFalse(result.isValid());
        assertTrue(result.getMessage().contains("Invalid JSON format"));
    }

    @Test
    void testValidJsonWithSpecialCharacters() {
        // Arrange
        String jsonContent = "{\"message\":\"Hello\\nWorld\\t!\",\"emoji\":\"😀\"}";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
    }

    @Test
    void testValidJsonWithUnicodeEscape() {
        // Arrange
        String jsonContent = "{\"text\":\"\\u0048\\u0065\\u006C\\u006C\\u006F\"}";

        // Act
        ValidationResult result = validator.validate(jsonContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid JSON"));
    }
}
