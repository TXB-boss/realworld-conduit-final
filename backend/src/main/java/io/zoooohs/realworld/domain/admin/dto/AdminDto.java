package io.zoooohs.realworld.domain.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

public class AdminDto {
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BatchCreateRequest {
        private Integer userCount;
        private Integer articlesPerUser;
        private Integer tagsPerArticle;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BatchCreateResponse {
        private Integer createdUsers;
        private Integer createdArticles;
        private List<UserInfo> users;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String username;
        private String email;
        private String password;
        private String token;
        private Integer articleCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserListResponse {
        private List<UserInfo> users;
        private Integer total;
    }
}
