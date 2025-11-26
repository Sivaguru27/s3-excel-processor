# S3 Excel Processor

This Spring Boot application processes Excel files uploaded to AWS S3:
1. S3 uploads a file.
2. S3 (via notification) calls the application's webhook `/webhook/s3` with JSON `{ bucket, key, notifyEmail? }`.
3. App downloads the file from S3, validates rows, writes a processed Excel with a `Status` column.
4. App emails the processed Excel to the specified recipient.

## Features
- Download file from S3 using AWS SDK v2
- Parse & validate Excel files using Apache POI
- Send processed Excel by email using Spring Mail

## How to run
1. Build: `mvn clean package`
2. Run: `java -jar target/s3-excel-processor-0.0.1-SNAPSHOT.jar`
3. Configure `application.properties`:
   - AWS credentials (or rely on instance/IAM role)
   - Mail settings (SMTP)

## Webhook
S3 cannot directly POST to an arbitrary HTTP endpoint by default. Typical setups:
- Create an S3 Event Notification -> SNS -> HTTP(S) subscriber (your app URL).
- Or use AWS Lambda triggered by S3 event to forward a POST to your app.
- Or configure EventBridge to deliver S3 events to HTTP targets.

Example payload to POST to `/webhook/s3`:
```json
{
  "bucket": "my-bucket",
  "key": "uploads/file.xlsx",
  "notifyEmail": "user@example.com"
}
```

## Validation rules (example)
- Column 0: Name (required)
- Column 1: Email (must be valid format)
Any invalid row will get a descriptive `Status` cell; valid rows get `OK`.

## Notes & Improvements
- Add authentication for webhook.
- Use async processing & durable queues (SQS) for production.
- Add more robust Excel schema validation.
- Add retries, DLQ, monitoring.

