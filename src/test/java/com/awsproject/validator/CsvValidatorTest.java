package com.awsproject.validator;

import com.awsproject.model.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CsvValidatorTest {

    private CsvValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CsvValidator();
    }

    @Test
    void testValidCsv() {
        // Arrange
        String csvContent = "name,age,city\nJohn,30,NYC\nJane,25,LA\nBob,35,Chicago";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid CSV"));
        assertTrue(result.getMessage().contains("3 records"));
        assertTrue(result.getMessage().contains("3 columns"));
        assertEquals("CSV", result.getFileType());
    }

    @Test
    void testValidCsvWithSingleRecord() {
        // Arrange
        String csvContent = "name,age,city\nJohn,30,NYC";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("1 records"));
        assertTrue(result.getMessage().contains("3 columns"));
    }

    @Test
    void testInvalidCsvWithInconsistentColumnCounts() {
        // Arrange
        String csvContent = "name,age,city\nJohn,30,NYC\nJane,25\nBob,35,Chicago,USA";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertFalse(result.isValid());
        // Should catch the first inconsistency (row 1 with 2 columns)
        assertTrue(result.getMessage().contains("has 2 columns, expected 3"));
        assertEquals("CSV", result.getFileType());
    }

    @Test
    void testInvalidCsvMissingColumn() {
        // Arrange
        String csvContent = "name,age,city\nJohn,30,NYC\nJane,25";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertFalse(result.isValid());
        assertTrue(result.getMessage().contains("has 2 columns, expected 3"));
        assertEquals("CSV", result.getFileType());
    }

    @Test
    void testInvalidCsvExtraColumn() {
        // Arrange
        String csvContent = "name,age,city\nJohn,30,NYC\nJane,25,LA,ExtraData";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertFalse(result.isValid());
        assertTrue(result.getMessage().contains("has 4 columns, expected 3"));
        assertEquals("CSV", result.getFileType());
    }

    @Test
    void testEmptyCsvContent() {
        // Arrange
        String csvContent = "";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertFalse(result.isValid());
        assertEquals("CSV content is empty", result.getMessage());
        assertEquals("CSV", result.getFileType());
    }

    @Test
    void testNullCsvContent() {
        // Arrange
        String csvContent = null;

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertFalse(result.isValid());
        assertEquals("CSV content is empty", result.getMessage());
        assertEquals("CSV", result.getFileType());
    }

    @Test
    void testWhitespaceCsvContent() {
        // Arrange
        String csvContent = "   \n  \n  ";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertFalse(result.isValid());
        assertEquals("CSV content is empty", result.getMessage());
    }

    @Test
    void testCsvHeaderOnlyNoData() {
        // Arrange
        String csvContent = "name,age,city";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertFalse(result.isValid());
        assertEquals("CSV file has no data records", result.getMessage());
        assertEquals("CSV", result.getFileType());
    }

    @Test
    void testValidCsvWithQuotedFields() {
        // Arrange
        String csvContent = "name,age,city\n\"John Doe\",30,\"New York, NY\"\n\"Jane Smith\",25,\"Los Angeles, CA\"";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid CSV"));
        assertTrue(result.getMessage().contains("2 records"));
    }

    @Test
    void testValidCsvWithDifferentDelimiters() {
        // Arrange - CSV with commas in data (properly quoted)
        String csvContent = "product,price,description\nLaptop,999.99,\"High-end device, excellent performance\"\nMouse,29.99,\"Wireless, ergonomic\"";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("Valid CSV"));
    }

    @Test
    void testGetFileType() {
        // Act
        String fileType = validator.getFileType();

        // Assert
        assertEquals("CSV", fileType);
    }

    @Test
    void testCsvWithEmptyLines() {
        // Arrange - withIgnoreEmptyLines() should handle this
        String csvContent = "name,age,city\nJohn,30,NYC\n\nJane,25,LA";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertTrue(result.isValid());
        assertTrue(result.getMessage().contains("2 records"));
    }

    @Test
    void testCsvWithMultipleInconsistencies() {
        // Arrange
        String csvContent = "col1,col2,col3\nval1,val2\nval1,val2,val3,val4\nval1,val2,val3";

        // Act
        ValidationResult result = validator.validate(csvContent);

        // Assert
        assertFalse(result.isValid());
        // Should catch the first inconsistency (row 1 with 2 columns)
        assertTrue(result.getMessage().contains("Row 1 has 2 columns, expected 3"));
    }
}
