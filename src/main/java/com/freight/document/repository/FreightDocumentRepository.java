package com.freight.document.repository;

import com.freight.document.model.FreightDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface FreightDocumentRepository extends MongoRepository<FreightDocument, String> {
    List<FreightDocument> findByShipmentRef(String shipmentRef);
    List<FreightDocument> findByDocumentType(FreightDocument.DocumentType documentType);
}
