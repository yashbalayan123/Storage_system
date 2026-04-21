package com.drivemini.service;

import com.drivemini.dto.CreateFolderRequest;
import com.drivemini.dto.FolderResponse;
import com.drivemini.entity.Folder;
import com.drivemini.entity.User;
import com.drivemini.repository.FolderRepository;
import com.drivemini.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FolderService {

    private final FolderRepository folderRepository;
    private final UserRepository userRepository;

    public List<FolderResponse> listFolders(String parentId, String userEmail) {
        User user = getUser(userEmail);
        List<Folder> folders = (parentId == null || parentId.isBlank())
                ? folderRepository.findByUserIdAndParentIdIsNull(user.getId())
                : folderRepository.findByUserIdAndParentId(user.getId(), parentId);
        return folders.stream().map(this::toResponse).toList();
    }

    public FolderResponse createFolder(CreateFolderRequest req, String userEmail) {
        User user = getUser(userEmail);
        Folder folder = Folder.builder()
                .name(req.name())
                .parentId(req.parentId())
                .userId(user.getId())
                .build();
        return toResponse(folderRepository.save(folder));
    }

    public void deleteFolder(String folderId, String userEmail) {
        User user = getUser(userEmail);
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
        if (!folder.getUserId().equals(user.getId())) throw new SecurityException("Access denied");
        folderRepository.delete(folder);
    }

    public FolderResponse renameFolder(String folderId, String newName, String userEmail) {
        User user = getUser(userEmail);
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found"));
        if (!folder.getUserId().equals(user.getId())) throw new SecurityException("Access denied");
        folder.setName(newName);
        return toResponse(folderRepository.save(folder));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    private FolderResponse toResponse(Folder f) {
        return new FolderResponse(f.getId(), f.getName(), f.getParentId(), f.getCreatedAt().toString());
    }
}
