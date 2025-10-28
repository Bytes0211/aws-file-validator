#!/bin/bash

# Test script for deployed Lambda function

set -e

if [ $# -lt 1 ]; then
    echo "Usage: ./test-lambda.sh <bucket-name>"
    echo "Example: ./test-lambda.sh my-file-validator-bucket"
    exit 1
fi

BUCKET_NAME=$1
FUNCTION_NAME="FileValidatorFunction"
REGION="us-east-1"

echo "=== Testing Lambda Function ==="
echo "Bucket: $BUCKET_NAME"
echo ""

# Test with CSV
echo "Testing CSV validation..."
cat > /tmp/test-csv-payload.json <<EOF
{
  "fileName": "test.csv",
  "content": "name,email,age\nJohn Doe,john@example.com,30\nJane Smith,jane@example.com,25",
  "fileType": "CSV",
  "bucketName": "$BUCKET_NAME"
}
EOF

aws lambda invoke \
    --function-name "$FUNCTION_NAME" \
    --payload file:///tmp/test-csv-payload.json \
    --region "$REGION" \
    /tmp/response-csv.json

echo "CSV Response:"
cat /tmp/response-csv.json | jq '.'
echo ""

# Test with JSON
echo "Testing JSON validation..."
cat > /tmp/test-json-payload.json <<EOF
{
  "fileName": "test.json",
  "content": "{\"users\": [{\"id\": 1, \"name\": \"John\"}], \"total\": 1}",
  "fileType": "JSON",
  "bucketName": "$BUCKET_NAME"
}
EOF

aws lambda invoke \
    --function-name "$FUNCTION_NAME" \
    --payload file:///tmp/test-json-payload.json \
    --region "$REGION" \
    /tmp/response-json.json

echo "JSON Response:"
cat /tmp/response-json.json | jq '.'
echo ""

echo "=== Testing Complete ==="
