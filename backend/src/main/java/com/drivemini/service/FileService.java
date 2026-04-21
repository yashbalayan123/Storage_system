package com.drivemini.service;

import com.drivemini.dto.FileResponse;
import com.drivemini.dto.ShareResponse;
import com.drivemini.entity.FileEntity;
import com.drivemini.entity.ShareToken;
import com.drivemini.entity.User;
import com.drivemini.repository.FileRepository;
import com.drivemini.repository.ShareTokenRepository;
import com.drivemini.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {

    private final FileRepository fileRepository;
    private final ShareTokenRepository shareTokenRepository;
    private final UserRepository userRepository;
    private final S3StorageService s3StorageService;
    private final EmailNotificationService emailNotificationService;

    @Value("${server.port:8080}")
    private String serverPort;

    // ── Upload ────────────────────────────────────────────────
    public FileResponse uploadFile(MultipartFile file, String folderId, String userEmail) throws IOException {
        User user = getUser(userEmail);
        String ext = getExtension(file.getOriginalFilename());
        String s3Key = "users/" + user.getId() + "/" + UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);

        s3StorageService.uploadFile(file, s3Key);

        FileEntity entity = FileEntity.builder()
                .name(file.getOriginalFilename())
                .s3Key(s3Key)
                .size(file.getSize())
                .contentType(file.getContentType())
                .folderId(folderId)
                .userId(user.getId())
                .build();

        FileResponse response = toResponse(fileRepository.save(entity));

        // Send async email notification
        emailNotificationService.sendUploadNotification(
                user.getEmail(),
                user.getUsername(),
                file.getOriginalFilename(),
                file.getSize()
        );

        return response;
    }

    // ── List ──────────────────────────────────────────────────
    public List<FileResponse> listFiles(String folderId, String userEmail) {
        User user = getUser(userEmail);
        List<FileEntity> files = (folderId == null || folderId.isBlank())
                ? fileRepository.findByUserIdAndFolderIdIsNull(user.getId())
                : fileRepository.findByUserIdAndFolderId(user.getId(), folderId);
        return files.stream().map(this::toResponse).toList();
    }

    // ── Download URL ──────────────────────────────────────────
    public String getDownloadUrl(String fileId, String userEmail) {
        FileEntity file = getFileForUser(fileId, userEmail);
        return s3StorageService.generatePresignedUrl(file.getS3Key());
    }

    // ── Delete ────────────────────────────────────────────────
    public void deleteFile(String fileId, String userEmail) {
        User user = getUser(userEmail);
        FileEntity file = getFileForUser(fileId, userEmail);
        String deletedFileName = file.getName(); // capture before deletion
        s3StorageService.deleteFile(file.getS3Key());
        fileRepository.delete(file);

        // Send async email notification
        emailNotificationService.sendDeleteNotification(
                user.getEmail(),
                user.getUsername(),
                deletedFileName
        );
    }

    // ── Rename ────────────────────────────────────────────────
    public FileResponse renameFile(String fileId, String newName, String userEmail) {
        FileEntity file = getFileForUser(fileId, userEmail);
        file.setName(newName);
        return toResponse(fileRepository.save(file));
    }

    // ── Share ─────────────────────────────────────────────────
    public ShareResponse shareFile(String fileId, String userEmail) {
        getFileForUser(fileId, userEmail); // ownership check
        ShareToken shareToken = ShareToken.builder().fileId(fileId).build();
        shareTokenRepository.save(shareToken);
        String shareUrl = "http://localhost:" + serverPort + "/api/files/share/" + shareToken.getToken();
        return new ShareResponse(shareToken.getToken(), shareUrl);
    }

    // ── Public Share Access ───────────────────────────────────
    public String getSharedFileUrl(String token) {
        ShareToken shareToken = shareTokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid share link"));
        if (shareToken.isExpired()) throw new IllegalArgumentException("This share link has expired");
        FileEntity file = fileRepository.findById(shareToken.getFileId())
                .orElseThrow(() -> new IllegalArgumentException("File not found"));
        return s3StorageService.generatePresignedUrl(file.getS3Key());
    }

    // ── Helpers ───────────────────────────────────────────────
    private FileEntity getFileForUser(String fileId, String userEmail) {
        User user = getUser(userEmail);
        FileEntity file = fileRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("File not found"));
        if (!file.getUserId().equals(user.getId()))
            throw new SecurityException("Access denied");
        return file;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    private FileResponse toResponse(FileEntity f) {
        return new FileResponse(f.getId(), f.getName(), f.getSize(), f.getContentType(),
                f.getFolderId(), f.getCreatedAt().toString(), f.getUpdatedAt().toString());
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}
