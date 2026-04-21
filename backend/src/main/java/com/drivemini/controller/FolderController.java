package com.drivemini.controller;

import com.drivemini.dto.CreateFolderRequest;
import com.drivemini.dto.FolderResponse;
import com.drivemini.dto.RenameRequest;
import com.drivemini.service.FolderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/folders")
@RequiredArgsConstructor
public class FolderController {

    private final FolderService folderService;

    @GetMapping
    public ResponseEntity<List<FolderResponse>> list(
            @RequestParam(required = false) String parentId,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(folderService.listFolders(parentId, user.getUsername()));
    }

    @PostMapping
    public ResponseEntity<FolderResponse> create(
            @Valid @RequestBody CreateFolderRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(folderService.createFolder(req, user.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails user) {
        folderService.deleteFolder(id, user.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/rename")
    public ResponseEntity<FolderResponse> rename(
            @PathVariable String id,
            @Valid @RequestBody RenameRequest req,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(folderService.renameFolder(id, req.name(), user.getUsername()));
    }
}
