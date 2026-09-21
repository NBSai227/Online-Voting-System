package com.votesecure.service;

import com.votesecure.dto.Dtos.FaceVerifyResponse;
import com.votesecure.entity.User;
import com.votesecure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FaceService {

    private final UserRepository userRepository;

    @Value("${app.face.service.url:http://localhost:5001}")
    private String faceServiceUrl;

    @Value("${app.upload.dir:uploads/faces}")
    private String uploadDir;

    // ── Save Registration Photo ───────────────────────────────────────────────
    @Transactional
    public String saveRegistrationPhoto(MultipartFile file, String email) throws IOException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found."));

        // Ensure upload directory exists
        Path dir = Paths.get(uploadDir);
        Files.createDirectories(dir);

        // Save file with unique name
        String filename  = "user_" + user.getId() + "_" + UUID.randomUUID() + ".jpg";
        Path   filePath  = dir.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        String relativePath = uploadDir + "/" + filename;
        user.setFacePhoto(relativePath);
        userRepository.save(user);

        return relativePath;
    }

    // ── Verify Face ───────────────────────────────────────────────────────────
    public FaceVerifyResponse verifyFace(MultipartFile livePhoto, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found."));

        if (user.getFacePhoto() == null) {
            return FaceVerifyResponse.builder()
                    .success(false).match(false)
                    .message("No registration photo found. Please register with a face photo first.")
                    .build();
        }

        File storedFile = new File(user.getFacePhoto());
        if (!storedFile.exists()) {
            return FaceVerifyResponse.builder()
                    .success(false).match(false)
                    .message("Stored photo not found. Please re-register your photo.")
                    .build();
        }

        // Save live photo temporarily
        File liveFile = null;
        try {
            liveFile = File.createTempFile("live_", ".jpg");
            livePhoto.transferTo(liveFile);

            // Call Python Flask service
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("stored_image", new FileSystemResource(storedFile));
            body.add("live_image",   new FileSystemResource(liveFile));

            HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    faceServiceUrl + "/verify", request, Map.class);

            Map<?, ?> data = response.getBody();
            if (data == null) {
                return FaceVerifyResponse.builder().success(false).match(false)
                        .message("No response from face recognition service.").build();
            }

            boolean match      = Boolean.TRUE.equals(data.get("match"));
            double  confidence = data.get("confidence") instanceof Number n ? n.doubleValue() : 0.0;
            String  message    = (String) data.get("message");

            return FaceVerifyResponse.builder()
                    .success(true).match(match).confidence(confidence).message(message)
                    .build();

        } catch (ResourceAccessException e) {
            log.error("Face service unreachable: {}", e.getMessage());
            return FaceVerifyResponse.builder().success(false).match(false)
                    .message("Face recognition service is not running. Please start face_service/app.py")
                    .build();
        } catch (Exception e) {
            log.error("Face verification error: {}", e.getMessage());
            return FaceVerifyResponse.builder().success(false).match(false)
                    .message("Face verification failed: " + e.getMessage())
                    .build();
        } finally {
            if (liveFile != null) liveFile.delete();
        }
    }
}
