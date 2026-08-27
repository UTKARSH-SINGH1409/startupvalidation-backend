package com.utkarsh.startupvalidation.controller;

import com.utkarsh.startupvalidation.service.CloudinaryService;
import com.utkarsh.startupvalidation.service.rag.DocumentIngestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final CloudinaryService cloudinaryService;
    private final DocumentIngestionService documentIngestionService;

    @Autowired
    public DocumentController(CloudinaryService cloudinaryService, DocumentIngestionService documentIngestionService) {
        this.cloudinaryService = cloudinaryService;
        this.documentIngestionService = documentIngestionService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadDocument(@RequestParam("file") MultipartFile file) {
        try {
            // 1. Upload to Cloudinary
            String pdfUrl = cloudinaryService.uploadFile(file);

            // 2. Ingest into Vector DB via LangChain4j
            documentIngestionService.ingestPdf(new java.io.ByteArrayInputStream(file.getBytes()));

            return ResponseEntity.ok(Map.of(
                    "message", "Document successfully uploaded and ingested into knowledge base.",
                    "url", pdfUrl
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of("message", "Failed to upload document: " + e.getMessage()));
        }
    }
}
