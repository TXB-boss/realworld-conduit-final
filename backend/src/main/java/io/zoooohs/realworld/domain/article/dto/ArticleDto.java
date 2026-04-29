package io.zoooohs.realworld.domain.article.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

public class ArticleDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Create {
        @JsonProperty("article")
        private Create.Article article;

        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Article {
            @NotBlank(message = "can't be blank")
            private String title;
            @NotBlank(message = "can't be blank")
            private String description;
            @NotBlank(message = "can't be blank")
            private String body;
            private List<String> tagList;
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Update {
        @JsonProperty("article")
        private Update.Article article;

        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Article {
            private String title;
            private String description;
            private String body;
            private List<String> tagList;
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SingleArticleResponse {
        @JsonProperty("article")
        private ArticleResponse article;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MultipleArticlesResponse {
        @JsonProperty("articles")
        private List<ArticleResponse> articles;
        @JsonProperty("articlesCount")
        private Integer articlesCount;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ArticleResponse {
        private String slug;
        private String title;
        private String description;
        private String body;
        private List<String> tagList;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Boolean favorited;
        private Integer favoritesCount;
        private Author author;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Author {
        private String username;
        private String bio;
        private String image;
        private Boolean following;
    }
}
