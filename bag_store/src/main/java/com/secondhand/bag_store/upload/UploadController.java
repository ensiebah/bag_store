package com.secondhand.bag_store.upload;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/uploads")
@PreAuthorize("hasRole('ADMIN')")
public class UploadController {

    private final FileStorageService fileStorageService;

    public UploadController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    /**
     * Multipart upload. Field name must be "file" (matches what the
     * frontend sends via FormData.append('file', ...)).
     * Response: { "url": "/uploads/<uuid>.jpg" } - pass that url
     * straight into ProductImageRequest.imageUrl.
     */
    @PostMapping("/image")
    public ResponseEntity<UploadResponse> uploadImage(
            @RequestParam("file") MultipartFile file
    ) {

        String url = fileStorageService.store(file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new UploadResponse(url));
    }
}
