package com.drivemini.controller;

import com.drivemini.dto.FileResponse;
import com.drivemini.dto.RenameRequest;
import com.drivemini.dto.ShareResponse;
import com.drivemini.service.FileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @GetMapping
    public ResponseEntity<List<FileResponse>> listFiles(
            @RequestParam(required = false) String folderId,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(fileService.listFiles(folderId, user.getUsername()));
    }

    @PostMapping("/upload")
    public ResponseEntity<FileResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folderId", required = false) String folderId,
            @AuthenticationPrincipal UserDetails user) throws IOException {
        return ResponseEntity.ok(fileService.uploadFile(file, folderId, user.getUsername()));
    }

    @GetMapping("/{id}/download-url")
    public ResponseEntity<Map<String, String>> downloadUrl(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user) {
        String url = fileService.getDownloadUrl(id, user.getUsername());
        return ResponseEntity.ok(Map.of("url", url));
    }

    @GetMapping("/{id}/preview-url")
    public ResponseEntity<Map<String, String>> previewUrl(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user) {
        String url = fileService.getDownloadUrl(id, user.getUsername());
        return ResponseEntity.ok(Map.of("url", url));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user) {
        fileService.deleteFile(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/rename")
    public ResponseEntity<FileResponse> rename(
            @PathVariable String id,
            @Valid @RequestBody RenameRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(fileService.renameFile(id, req.name(), user.getUsername()));
    }

    @PostMapping("/{id}/share")
    public ResponseEntity<ShareResponse> share(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(fileService.shareFile(id, user.getUsername()));
    }

    /** Public endpoint — redirects to pre-signed S3 URL */
    @GetMapping("/share/{token}")
    public ResponseEntity<Void> publicShare(@PathVariable String token) {
        String presignedUrl = fileService.getSharedFileUrl(token);
        return ResponseEntity.status(302).location(URI.create(presignedUrl)).build();
    }
}
