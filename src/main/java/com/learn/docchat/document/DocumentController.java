package com.learn.docchat.document;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UploadResult upload(@RequestParam MultipartFile file) {
        return new UploadResult(file.getOriginalFilename(),
                documentService.ingest(file.getOriginalFilename(), file.getResource()));
    }

    @GetMapping
    public List<DocumentService.StoredFile> list() {
        return documentService.list();
    }

    // The name goes in ?file= rather than the path, so names with dots or slashes need no special handling
    @DeleteMapping
    public ResponseEntity<Void> delete(@RequestParam String file) {
        return documentService.delete(file)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    public record UploadResult(String file, int chunks) {
    }
}
