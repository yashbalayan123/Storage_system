package com.drivemini.repository;

import com.drivemini.entity.Folder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FolderRepository extends JpaRepository<Folder, String> {
    List<Folder> findByUserIdAndParentIdIsNull(String userId);
    List<Folder> findByUserIdAndParentId(String userId, String parentId);
}
