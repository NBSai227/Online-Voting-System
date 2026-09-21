package com.votesecure.dto;

import com.votesecure.entity.User;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

public class Dtos {

    @Data
    public static class RegisterRequest {
        @NotBlank(message = "Name is required")
        private String name;
        @NotBlank @Email(message = "Valid email is required")
        private String email;
        @NotBlank @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
    }

    @Data
    public static class LoginRequest {
        @NotBlank @Email private String email;
        @NotBlank private String password;
    }

    @Data @Builder
    public static class AuthResponse {
        private boolean success;
        private String message;
        private String token;
        private UserDto user;
    }

    @Data @Builder
    public static class UserDto {
        private Long id;
        private String name;
        private String email;
        private User.Role role;
        private String facePhoto;
        private LocalDateTime createdAt;
        private Long votesCast;
    }

    @Data
    public static class ElectionRequest {
        @NotBlank(message = "Title is required")
        private String title;
        private String description;
        @NotNull(message = "Start time is required")
        private LocalDateTime startTime;
        @NotNull(message = "End time is required")
        private LocalDateTime endTime;
    }

    @Data @Builder
    public static class ElectionDto {
        private Long id;
        private String title;
        private String description;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private String status;
        private LocalDateTime createdAt;
        private Long candidateCount;
        private Long voteCount;
    }

    @Data
    public static class CandidateRequest {
        @NotBlank(message = "Candidate name is required")
        private String name;
        private String party;
        private String bio;
        @NotNull(message = "Election ID is required")
        private Long electionId;
    }

    @Data @Builder
    public static class CandidateDto {
        private Long id;
        private String name;
        private String party;
        private String bio;
        private Long electionId;
        private String electionTitle;
        private LocalDateTime createdAt;
    }

    @Data
    public static class VoteRequest {
        @NotNull(message = "Candidate ID is required")
        private Long candidateId;
        @NotNull(message = "Election ID is required")
        private Long electionId;
    }

    @Data @Builder
    public static class VoteStatusDto {
        private boolean hasVoted;
        private VoteInfoDto voteInfo;
    }

    @Data @Builder
    public static class VoteInfoDto {
        private String candidateName;
        private String party;
        private LocalDateTime votedAt;
    }

    @Data @Builder
    public static class ResultDto {
        private Long id;
        private String name;
        private String party;
        private long voteCount;
        private String percentage;
    }

    @Data @Builder
    public static class ResultsResponse {
        private ElectionDto election;
        private List<ResultDto> results;
        private long totalVotes;
    }

    @Data @Builder
    public static class DashboardStats {
        private long totalVoters;
        private long totalElections;
        private long activeElections;
        private long totalVotes;
        private long totalCandidates;
    }

    @Data @Builder
    public static class RecentVoteDto {
        private String voterName;
        private String electionTitle;
        private String candidateName;
        private LocalDateTime votedAt;
    }

    @Data @Builder
    public static class FaceVerifyResponse {
        private boolean success;
        private boolean match;
        private double confidence;
        private String message;
    }

    @Data @Builder
    public static class ApiResponse {
        private boolean success;
        private String message;
        private Object data;

        public static ApiResponse ok(String msg) {
            return ApiResponse.builder().success(true).message(msg).build();
        }
        public static ApiResponse ok(String msg, Object data) {
            return ApiResponse.builder().success(true).message(msg).data(data).build();
        }
        public static ApiResponse error(String msg) {
            return ApiResponse.builder().success(false).message(msg).build();
        }
    }
}
