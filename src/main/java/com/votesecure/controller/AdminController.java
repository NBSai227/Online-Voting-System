package com.votesecure.controller;

import com.votesecure.dto.Dtos.ApiResponse;
import com.votesecure.entity.User;
import com.votesecure.repository.UserRepository;
import com.votesecure.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService   adminService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        Map<String, Object> data = adminService.getDashboard();
        data.put("success", true);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/voters")
    public ResponseEntity<Map<String, Object>> getVoters() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "voters", adminService.getVotersDetailed()));
    }

    @DeleteMapping("/voters/{id}")
    public ResponseEntity<ApiResponse> deleteVoter(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails ud) {
        User requester = userRepository.findByEmail(ud.getUsername())
                .orElseThrow(() -> new RuntimeException("Requester not found."));
        adminService.deleteVoter(id, requester.getId());
        return ResponseEntity.ok(ApiResponse.ok("Voter removed successfully."));
    }
}
