package com.awsproject.validator;

import com.awsproject.model.ValidationResult;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;

public class CsvValidator implements FileValidator {

    @Override
    public ValidationResult validate(String content) {
        if (content == null || content.trim().isEmpty()) {
            return new ValidationResult(false, "CSV content is empty", "CSV");
        }

        try (CSVParser parser = CSVFormat.DEFAULT
                .withFirstRecordAsHeader()
                .withIgnoreEmptyLines()
                .parse(new StringReader(content))) {

            List<CSVRecord> records = parser.getRecords();
            
            if (records.isEmpty()) {
                return new ValidationResult(false, "CSV file has no data records", "CSV");
            }

            // Check that all records have the same number of columns
            int expectedColumns = parser.getHeaderMap().size();
            for (int i = 0; i < records.size(); i++) {
                CSVRecord record = records.get(i);
                if (record.size() != expectedColumns) {
                    return new ValidationResult(false, 
                        String.format("Row %d has %d columns, expected %d", 
                            i + 1, record.size(), expectedColumns), 
                        "CSV");
                }
            }

            return new ValidationResult(true, 
                String.format("Valid CSV with %d records and %d columns", 
                    records.size(), expectedColumns), 
                "CSV");

        } catch (IOException e) {
            return new ValidationResult(false, 
                "Invalid CSV format: " + e.getMessage(), 
                "CSV");
        }
    }

    @Override
    public String getFileType() {
        return "CSV";
    }
}
