package smart_pg_manager.service;

import smart_pg_manager.model.Document;
import smart_pg_manager.repository.DocumentRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;

    private final Path uploadDirectory =
            Paths.get("uploads", "documents");

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;

        try {
            Files.createDirectories(uploadDirectory);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to create document upload directory.",
                    e
            );
        }
    }

    public Document uploadDocument(
            MultipartFile file,
            String documentName,
            String documentType,
            String description,
            LocalDate documentDate,
            Long ownerId,
            Long propertyId,
            Long tenantId
    ) {

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a file.");
        }

        if (ownerId == null) {
            throw new RuntimeException("Owner ID is required.");
        }

        if (propertyId == null) {
            throw new RuntimeException("Property ID is required.");
        }

        if (documentName == null || documentName.trim().isEmpty()) {
            throw new RuntimeException("Document name is required.");
        }

        if (documentType == null || documentType.trim().isEmpty()) {
            throw new RuntimeException("Document type is required.");
        }

        try {

            String originalFileName = file.getOriginalFilename();

            if (originalFileName == null ||
                    originalFileName.trim().isEmpty()) {

                throw new RuntimeException("Invalid file name.");
            }

            String cleanFileName =
                    Paths.get(originalFileName)
                            .getFileName()
                            .toString();

            String uniqueFileName =
                    UUID.randomUUID()
                            + "_"
                            + cleanFileName;

            Path filePath =
                    uploadDirectory.resolve(uniqueFileName);

            Files.copy(
                    file.getInputStream(),
                    filePath
            );

            Document document = new Document();

            document.setDocumentName(documentName.trim());
            document.setDocumentType(documentType.trim());
            document.setDescription(description);
            document.setDocumentDate(documentDate);

            document.setUploadDate(LocalDate.now());

            document.setOwnerId(ownerId);
            document.setPropertyId(propertyId);
            document.setTenantId(tenantId);

            document.setFilePath(
                    filePath.toAbsolutePath().toString()
            );

            return documentRepository.save(document);

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to save uploaded file: "
                            + e.getMessage(),
                    e
            );
        }
    }

    public List<Document> getDocumentsByOwner(Long ownerId) {
        return documentRepository.findByOwnerId(ownerId);
    }

    public List<Document> getDocumentsByProperty(Long propertyId) {
        return documentRepository.findByPropertyId(propertyId);
    }

    public List<Document> getDocumentsByTenant(Long tenantId) {
        return documentRepository.findByTenantId(tenantId);
    }

    public List<Document> getDocumentsByOwnerAndProperty(
            Long ownerId,
            Long propertyId) {

        return documentRepository.findByOwnerIdAndPropertyId(
                ownerId,
                propertyId
        );
    }

    public List<Document> getDocumentsByOwnerAndTenant(
            Long ownerId,
            Long tenantId) {

        return documentRepository.findByOwnerIdAndTenantId(
                ownerId,
                tenantId
        );
    }

    public Document getDocumentById(Long id) {

        return documentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Document not found with id: " + id
                        )
                );
    }

    public void deleteDocument(Long id) {

        Document document = getDocumentById(id);

        try {

            if (document.getFilePath() != null &&
                    !document.getFilePath().trim().isEmpty()) {

                Path filePath =
                        Paths.get(document.getFilePath());

                Files.deleteIfExists(filePath);
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to delete document file.",
                    e
            );
        }

        documentRepository.delete(document);
    }
}