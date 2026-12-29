package com.freight.document.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;

@Document(collection = "freight_documents")
public class FreightDocument {

    @Id
    private String id;

    private String title;
    private DocumentType documentType; // BILL_OF_LADING, COMMERCIAL_INVOICE, PACKING_LIST, CERTIFICATE_OF_ORIGIN, OTHER
    private String shipmentRef;
    private String bookingRef;
    private String fileName;
    private String contentType;
    private long fileSizeBytes;
    private String storageBackend; // S3 or LOCAL
    private String storageKey;     // S3 object key or local filename
    private String bucketName;
    private String uploadedBy;
    private Instant uploadedAt = Instant.now();

    public enum DocumentType {
        BILL_OF_LADING,
        COMMERCIAL_INVOICE,
        PACKING_LIST,
        CERTIFICATE_OF_ORIGIN,
        CUSTOMS_DECLARATION,
        OTHER
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }
    public String getShipmentRef() { return shipmentRef; }
    public void setShipmentRef(String shipmentRef) { this.shipmentRef = shipmentRef; }
    public String getBookingRef() { return bookingRef; }
    public void setBookingRef(String bookingRef) { this.bookingRef = bookingRef; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }
    public String getStorageBackend() { return storageBackend; }
    public void setStorageBackend(String storageBackend) { this.storageBackend = storageBackend; }
    public String getStorageKey() { return storageKey; }
    public void setStorageKey(String storageKey) { this.storageKey = storageKey; }
    public String getBucketName() { return bucketName; }
    public void setBucketName(String bucketName) { this.bucketName = bucketName; }
    public String getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(String uploadedBy) { this.uploadedBy = uploadedBy; }
    public Instant getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(Instant uploadedAt) { this.uploadedAt = uploadedAt; }
}
