package com.example.s3processor.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Paths;

@Service
public class S3ServiceImpl implements S3Service {

    private final S3Client s3;

    public S3ServiceImpl(@Value("${aws.region:us-east-1}") String region,
                         @Value("${aws.accessKeyId:}") String accessKeyId,
                         @Value("${aws.secretAccessKey:}") String secretAccessKey) {
        Region r = Region.of(region);
        if (accessKeyId != null && !accessKeyId.isBlank()) {
            AwsBasicCredentials creds = AwsBasicCredentials.create(accessKeyId, secretAccessKey);
            this.s3 = S3Client.builder()
                    .region(r)
                    .credentialsProvider(StaticCredentialsProvider.create(creds))
                    .build();
        } else {
            this.s3 = S3Client.builder().region(r).build();
        }
    }

    @Override
    public File downloadFile(String bucket, String key) throws Exception {
        GetObjectRequest req = GetObjectRequest.builder().bucket(bucket).key(key).build();
        ResponseInputStream<?> resp = s3.getObject(req);
        String filename = Paths.get(key).getFileName().toString();
        File tmp = File.createTempFile("s3file-", "-" + filename);
        try (FileOutputStream fos = new FileOutputStream(tmp)) {
            resp.transferTo(fos);
        }
        return tmp;
    }
}
