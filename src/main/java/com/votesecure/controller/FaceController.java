package com.votesecure.controller;

import com.votesecure.dto.Dtos.*;
import com.votesecure.service.FaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/face")
@RequiredArgsConstructor
public class FaceController {

    private final FaceService faceService;

    /**
     * POST /api/face/register-photo
     * Upload and save a face photo during registration.
     * Form-data: { photo: <image file> }
     */
    @PostMapping("/register-photo")
    public ResponseEntity<ApiResponse> registerPhoto(
            @RequestParam("photo") MultipartFile photo,
            @AuthenticationPrincipal UserDetails ud) throws IOException {

        if (photo.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("No photo uploaded."));
        }
        String path = faceService.saveRegistrationPhoto(photo, ud.getUsername());
        return ResponseEntity.ok(ApiResponse.ok("Registration photo saved.", Map.of("photo_path", path)));
    }

    /**
     * POST /api/face/verify
     * Compare live webcam photo with stored registration photo.
     * Form-data: { live_photo: <image file> }
     */
    @PostMapping("/verify")
    public ResponseEntity<FaceVerifyResponse> verify(
            @RequestParam("live_photo") MultipartFile livePhoto,
            @AuthenticationPrincipal UserDetails ud) {

        FaceVerifyResponse result = faceService.verifyFace(livePhoto, ud.getUsername());
        return ResponseEntity.ok(result);
    }
}
