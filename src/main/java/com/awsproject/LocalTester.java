package com.awsproject;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.awsproject.lambda.FileValidatorHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Local testing utility for the Lambda handler
 * Run this to test the Lambda function locally before deploying
 */
public class LocalTester {

    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Usage: java LocalTester <bucket-name> <file-path> <file-type>");
            System.out.println("Example: java LocalTester my-bucket sample-files/sample.csv CSV");
            System.exit(1);
        }

        String bucketName = args[0];
        String filePath = args[1];
        String fileType = args[2];

        try {
            // Read file content
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            String fileName = Paths.get(filePath).getFileName().toString();

            // Prepare input
            Map<String, String> input = new HashMap<>();
            input.put("fileName", fileName);
            input.put("content", content);
            input.put("fileType", fileType);
            input.put("bucketName", bucketName);

            // Create mock context
            Context context = new Context() {
                @Override
                public String getAwsRequestId() { return "local-test-request"; }
                @Override
                public String getLogGroupName() { return "/aws/lambda/file-validator"; }
                @Override
                public String getLogStreamName() { return "local-test"; }
                @Override
                public String getFunctionName() { return "FileValidatorHandler"; }
                @Override
                public String getFunctionVersion() { return "1.0"; }
                @Override
                public String getInvokedFunctionArn() { return "arn:aws:lambda:us-east-1:123456789012:function:FileValidator"; }
                @Override
                public com.amazonaws.services.lambda.runtime.CognitoIdentity getIdentity() { return null; }
                @Override
                public com.amazonaws.services.lambda.runtime.ClientContext getClientContext() { return null; }
                @Override
                public int getRemainingTimeInMillis() { return 300000; }
                @Override
                public int getMemoryLimitInMB() { return 512; }
                @Override
                public LambdaLogger getLogger() {
                    return new LambdaLogger() {
                        @Override
                        public void log(String message) {
                            System.out.println("[LAMBDA] " + message);
                        }
                        @Override
                        public void log(byte[] message) {
                            System.out.println("[LAMBDA] " + new String(message));
                        }
                    };
                }
            };

            // Execute handler
            FileValidatorHandler handler = new FileValidatorHandler();
            Map<String, Object> response = handler.handleRequest(input, context);

            // Print response
            System.out.println("\n=== Response ===");
            response.forEach((key, value) -> System.out.println(key + ": " + value));

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
