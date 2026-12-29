package smart_pg_manager.controller;

import smart_pg_manager.model.Document;
import smart_pg_manager.service.DocumentService;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadDocument(

            @RequestParam("file")
            MultipartFile file,

            @RequestParam("documentName")
            String documentName,

            @RequestParam("documentType")
            String documentType,

            @RequestParam(value = "description", required = false)
            String description,

            @RequestParam(value = "documentDate", required = false)
            String documentDate,

            @RequestParam("ownerId")
            Long ownerId,

            @RequestParam("propertyId")
            Long propertyId,

            @RequestParam(value = "tenantId", required = false)
            Long tenantId
    ) {

        try {

            LocalDate date = null;

            if (documentDate != null &&
                    !documentDate.trim().isEmpty()) {

                date = LocalDate.parse(documentDate);
            }

            Document document =
                    documentService.uploadDocument(
                            file,
                            documentName,
                            documentType,
                            description,
                            date,
                            ownerId,
                            propertyId,
                            tenantId
                    );

            return ResponseEntity.ok(document);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(500)
                    .body(
                            "Failed to upload document: "
                                    + e.getMessage()
                    );
        }
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Document>> getDocumentsByOwner(
            @PathVariable Long ownerId) {

        return ResponseEntity.ok(
                documentService.getDocumentsByOwner(ownerId)
        );
    }

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<Document>> getDocumentsByProperty(
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                documentService.getDocumentsByProperty(propertyId)
        );
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<Document>> getDocumentsByTenant(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                documentService.getDocumentsByTenant(tenantId)
        );
    }

    @GetMapping("/owner/{ownerId}/property/{propertyId}")
    public ResponseEntity<List<Document>> getDocumentsByOwnerAndProperty(
            @PathVariable Long ownerId,
            @PathVariable Long propertyId) {

        return ResponseEntity.ok(
                documentService.getDocumentsByOwnerAndProperty(
                        ownerId,
                        propertyId
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocument(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                documentService.getDocumentById(id)
        );
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long id) {

        try {

            Document document =
                    documentService.getDocumentById(id);

            Path path =
                    Paths.get(document.getFilePath());

            Resource resource =
                    new UrlResource(path.toUri());

            if (!resource.exists() ||
                    !resource.isReadable()) {

                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" +
                                    path.getFileName() +
                                    "\""
                    )
                    .contentType(
                            MediaType.APPLICATION_OCTET_STREAM
                    )
                    .body(resource);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .notFound()
                    .build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDocument(
            @PathVariable Long id) {

        documentService.deleteDocument(id);

        return ResponseEntity.ok(
                "Document deleted successfully"
        );
    }
}