package com.freight.document.controller;

import com.freight.document.model.FreightDocument;
import com.freight.document.repository.FreightDocumentRepository;
import com.freight.document.service.StorageService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final FreightDocumentRepository repository;
    private final StorageService storageService;

    public DocumentController(FreightDocumentRepository repository, StorageService storageService) {
        this.repository = repository;
        this.storageService = storageService;
    }

    @GetMapping
    public List<FreightDocument> getAll(
            @RequestParam(required = false) String shipmentRef,
            @RequestParam(required = false) FreightDocument.DocumentType type) {
        if (shipmentRef != null && !shipmentRef.isBlank()) {
            return repository.findByShipmentRef(shipmentRef);
        }
        if (type != null) {
            return repository.findByDocumentType(type);
        }
        return repository.findAll();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FreightDocument> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "documentType", defaultValue = "OTHER") FreightDocument.DocumentType documentType,
            @RequestParam(value = "shipmentRef", required = false) String shipmentRef,
            @RequestParam(value = "bookingRef", required = false) String bookingRef,
            @RequestParam(value = "uploadedBy", defaultValue = "system") String uploadedBy) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Uploaded file cannot be empty");
        }
        String folder = documentType.name().toLowerCase();
        StorageService.StoredFileResult stored = storageService.store(file, folder);

        FreightDocument doc = new FreightDocument();
        doc.setTitle(title);
        doc.setDocumentType(documentType);
        doc.setShipmentRef(shipmentRef);
        doc.setBookingRef(bookingRef);
        doc.setFileName(file.getOriginalFilename());
        doc.setContentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        doc.setFileSizeBytes(file.getSize());
        doc.setStorageBackend(stored.backend());
        doc.setBucketName(stored.bucketName());
        doc.setStorageKey(stored.key());
        doc.setUploadedBy(uploadedBy);

        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(doc));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable String id) throws IOException {
        FreightDocument doc = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
        byte[] content = storageService.load(doc.getStorageBackend(), doc.getStorageKey());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(doc.getContentType()))
                .body(content);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) throws IOException {
        FreightDocument doc = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
        storageService.delete(doc.getStorageBackend(), doc.getStorageKey());
        repository.delete(doc);
    }
}
