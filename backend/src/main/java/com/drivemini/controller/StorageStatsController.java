package com.drivemini.controller;

import com.drivemini.dto.StorageStatsResponse;
import com.drivemini.entity.User;
import com.drivemini.repository.FileRepository;
import com.drivemini.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/storage")
@RequiredArgsConstructor
public class StorageStatsController {

    private final FileRepository fileRepository;
    private final UserRepository userRepository;

    @GetMapping("/stats")
    public ResponseEntity<StorageStatsResponse> stats(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        Long usedBytes = fileRepository.sumSizeByUserId(user.getId());
        Long totalFiles = fileRepository.countByUserId(user.getId());
        return ResponseEntity.ok(new StorageStatsResponse(usedBytes, totalFiles));
    }
}
