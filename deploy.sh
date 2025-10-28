#!/bin/bash

# AWS Lambda Deployment Script
# This script builds and deploys the Lambda function to AWS

set -e

# Configuration
FUNCTION_NAME="FileValidatorFunction"
HANDLER="com.awsproject.lambda.FileValidatorHandler::handleRequest"
RUNTIME="java11"
ROLE_NAME="lambda-file-validator-role"
REGION="us-east-1"
MEMORY_SIZE=512
TIMEOUT=60

echo "=== Building Lambda Function ==="
mvn clean package

JAR_FILE="target/aws-file-validator-1.0.0.jar"

if [ ! -f "$JAR_FILE" ]; then
    echo "Error: JAR file not found at $JAR_FILE"
    exit 1
fi

echo ""
echo "=== Checking IAM Role ==="
ROLE_ARN=$(aws iam get-role --role-name "$ROLE_NAME" --query 'Role.Arn' --output text 2>/dev/null || echo "")

if [ -z "$ROLE_ARN" ]; then
    echo "Creating IAM role..."
    
    # Create trust policy
    cat > /tmp/trust-policy.json <<EOF
{
  "Version": "2012-10-17",
  "Statement": [
    {
      "Effect": "Allow",
      "Principal": {
        "Service": "lambda.amazonaws.com"
      },
      "Action": "sts:AssumeRole"
    }
  ]
}
EOF

    aws iam create-role \
        --role-name "$ROLE_NAME" \
        --assume-role-policy-document file:///tmp/trust-policy.json

    # Attach policies
    aws iam attach-role-policy \
        --role-name "$ROLE_NAME" \
        --policy-arn "arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole"

    aws iam attach-role-policy \
        --role-name "$ROLE_NAME" \
        --policy-arn "arn:aws:iam::aws:policy/AmazonS3FullAccess"

    ROLE_ARN=$(aws iam get-role --role-name "$ROLE_NAME" --query 'Role.Arn' --output text)
    
    echo "Waiting for role to be available..."
    sleep 10
fi

echo "Using role: $ROLE_ARN"

echo ""
echo "=== Deploying Lambda Function ==="

# Check if function exists
FUNCTION_EXISTS=$(aws lambda get-function --function-name "$FUNCTION_NAME" --region "$REGION" 2>/dev/null || echo "")

if [ -z "$FUNCTION_EXISTS" ]; then
    echo "Creating new Lambda function..."
    aws lambda create-function \
        --function-name "$FUNCTION_NAME" \
        --runtime "$RUNTIME" \
        --role "$ROLE_ARN" \
        --handler "$HANDLER" \
        --zip-file "fileb://$JAR_FILE" \
        --timeout "$TIMEOUT" \
        --memory-size "$MEMORY_SIZE" \
        --region "$REGION"
else
    echo "Updating existing Lambda function..."
    aws lambda update-function-code \
        --function-name "$FUNCTION_NAME" \
        --zip-file "fileb://$JAR_FILE" \
        --region "$REGION"
fi

echo ""
echo "=== Deployment Complete ==="
echo "Function Name: $FUNCTION_NAME"
echo "Region: $REGION"
echo ""
echo "To test the function, run:"
echo "  ./test-lambda.sh <bucket-name>"
