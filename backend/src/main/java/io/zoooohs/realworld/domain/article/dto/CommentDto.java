package io.zoooohs.realworld.domain.article.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

public class CommentDto {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Create {
        @JsonProperty("comment")
        private Create.Comment comment;

        @Getter
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Comment {
            @NotBlank(message = "can't be blank")
            private String body;
        }
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SingleCommentResponse {
        @JsonProperty("comment")
        private CommentResponse comment;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MultipleCommentsResponse {
        @JsonProperty("comments")
        private List<CommentResponse> comments;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommentResponse {
        private Long id;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private String body;
        private ArticleDto.Author author;
    }
}
