package com.freight.document.service;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobHttpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

@Service
public class StorageService {

    private final String provider; // AZURE_BLOB, S3, or LOCAL
    private final String azureContainerName;
    private final String s3BucketName;
    private final Path localDir;
    private final BlobContainerClient azureContainerClient;
    private final S3Client s3Client;

    public StorageService(
            @Value("${storage.provider:LOCAL}") String provider,
            @Value("${azure.storage.account-url:}") String azureAccountUrl,
            @Value("${azure.storage.connection-string:}") String azureConnectionString,
            @Value("${azure.storage.container:freight-documents}") String azureContainerName,
            @Value("${aws.s3.enabled:false}") boolean s3Enabled,
            @Value("${aws.s3.bucket:freight-documents-bucket}") String s3BucketName,
            @Value("${aws.s3.region:ap-southeast-1}") String awsRegion,
            @Value("${storage.local-dir:./uploads}") String localStorageDir) throws IOException {

        String resolved = provider != null ? provider.trim().toUpperCase(Locale.ROOT) : "LOCAL";
        if ("LOCAL".equals(resolved) && s3Enabled) {
            resolved = "S3";
        }
        this.provider = resolved;
        this.azureContainerName = azureContainerName;
        this.s3BucketName = s3BucketName;
        this.localDir = Paths.get(localStorageDir).toAbsolutePath().normalize();

        if ("AZURE_BLOB".equals(this.provider)) {
            BlobServiceClientBuilder builder = new BlobServiceClientBuilder();
            if (azureConnectionString != null && !azureConnectionString.isBlank()) {
                builder.connectionString(azureConnectionString);
            } else {
                // Uses Azure Managed Identity automatically on Azure VMs / VMSS (no hardcoded keys)
                builder.endpoint(azureAccountUrl)
                       .credential(new DefaultAzureCredentialBuilder().build());
            }
            BlobServiceClient serviceClient = builder.buildClient();
            this.azureContainerClient = serviceClient.getBlobContainerClient(azureContainerName);
            this.azureContainerClient.createIfNotExists();
            this.s3Client = null;
        } else if ("S3".equals(this.provider)) {
            this.s3Client = S3Client.builder().region(Region.of(awsRegion)).build();
            this.azureContainerClient = null;
        } else {
            this.azureContainerClient = null;
            this.s3Client = null;
            Files.createDirectories(this.localDir);
        }
    }

    public StoredFileResult store(MultipartFile file, String folder) throws IOException {
        String original = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document.pdf";
        String safeName = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String key = (folder != null && !folder.isBlank() ? folder + "/" : "general/")
                + UUID.randomUUID() + "_" + safeName;

        if ("AZURE_BLOB".equals(provider) && azureContainerClient != null) {
            BlobClient blob = azureContainerClient.getBlobClient(key);
            blob.upload(file.getInputStream(), file.getSize(), true);
            if (file.getContentType() != null) {
                blob.setHttpHeaders(new BlobHttpHeaders().setContentType(file.getContentType()));
            }
            return new StoredFileResult("AZURE_BLOB", azureContainerName, key);
        }

        if ("S3".equals(provider) && s3Client != null) {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(s3BucketName)
                    .key(key)
                    .contentType(file.getContentType())
                    .build();
            s3Client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
            return new StoredFileResult("S3", s3BucketName, key);
        }

        Path target = localDir.resolve(key).normalize();
        Files.createDirectories(target.getParent());
        file.transferTo(target);
        return new StoredFileResult("LOCAL", "local-disk", key);
    }

    public byte[] load(String storageBackend, String key) throws IOException {
        if ("AZURE_BLOB".equals(storageBackend) && azureContainerClient != null) {
            return azureContainerClient.getBlobClient(key).downloadContent().toBytes();
        }
        if ("S3".equals(storageBackend) && s3Client != null) {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(s3BucketName)
                    .key(key)
                    .build();
            return s3Client.getObjectAsBytes(request).asByteArray();
        }
        Path target = localDir.resolve(key).normalize();
        return Files.readAllBytes(target);
    }

    public void delete(String storageBackend, String key) throws IOException {
        if ("AZURE_BLOB".equals(storageBackend) && azureContainerClient != null) {
            azureContainerClient.getBlobClient(key).deleteIfExists();
            return;
        }
        if ("S3".equals(storageBackend) && s3Client != null) {
            DeleteObjectRequest request = DeleteObjectRequest.builder()
                    .bucket(s3BucketName)
                    .key(key)
                    .build();
            s3Client.deleteObject(request);
            return;
        }
        Path target = localDir.resolve(key).normalize();
        Files.deleteIfExists(target);
    }

    public record StoredFileResult(String backend, String bucketName, String key) {}
}
