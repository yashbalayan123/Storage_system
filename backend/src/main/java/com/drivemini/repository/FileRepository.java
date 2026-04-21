package com.drivemini.repository;

import com.drivemini.entity.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface FileRepository extends JpaRepository<FileEntity, String> {

    List<FileEntity> findByUserIdAndFolderIdIsNull(String userId);

    List<FileEntity> findByUserIdAndFolderId(String userId, String folderId);

    @Query("SELECT COALESCE(SUM(f.size), 0) FROM FileEntity f WHERE f.userId = :userId")
    Long sumSizeByUserId(@Param("userId") String userId);

    @Query("SELECT COUNT(f) FROM FileEntity f WHERE f.userId = :userId")
    Long countByUserId(@Param("userId") String userId);
}
