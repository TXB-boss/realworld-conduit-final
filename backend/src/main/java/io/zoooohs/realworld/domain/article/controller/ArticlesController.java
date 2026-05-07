package io.zoooohs.realworld.domain.article.controller;

import io.zoooohs.realworld.domain.article.dto.ArticleDto;
import io.zoooohs.realworld.domain.article.dto.CommentDto;
import io.zoooohs.realworld.domain.article.model.ArticleQueryParam;
import io.zoooohs.realworld.domain.article.model.FeedParams;
import io.zoooohs.realworld.domain.article.service.ArticleService;
import io.zoooohs.realworld.security.AuthUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class ArticlesController {
    private final ArticleService articleService;

    @GetMapping("/articles")
    public ResponseEntity<ArticleDto.MultipleArticlesResponse> listArticles(
            @RequestParam(required = false) List<String> tags,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String favorited,
            @RequestParam(required = false, defaultValue = "0") Integer offset,
            @RequestParam(required = false, defaultValue = "20") Integer limit,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        ArticleQueryParam queryParam = ArticleQueryParam.builder()
                .tags(tags)
                .author(author)
                .favorited(favorited)
                .offset(offset)
                .limit(limit)
                .build();
        return ResponseEntity.ok(articleService.listArticles(queryParam, authUserDetails));
    }

    @GetMapping("/articles/feed")
    public ResponseEntity<ArticleDto.MultipleArticlesResponse> feedArticles(
            @RequestParam(required = false, defaultValue = "0") Integer offset,
            @RequestParam(required = false, defaultValue = "20") Integer limit,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        FeedParams feedParams = FeedParams.builder()
                .offset(offset)
                .limit(limit)
                .build();
        return ResponseEntity.ok(articleService.feedArticles(feedParams, authUserDetails));
    }

    @GetMapping("/articles/{slug}")
    public ResponseEntity<ArticleDto.SingleArticleResponse> getArticle(
            @PathVariable String slug,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.ok(articleService.getArticle(slug, authUserDetails));
    }

    @PostMapping("/articles")
    public ResponseEntity<ArticleDto.SingleArticleResponse> createArticle(
            @Valid @RequestBody ArticleDto.Create create,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.status(HttpStatus.CREATED).body(articleService.createArticle(create, authUserDetails));
    }

    @PutMapping("/articles/{slug}")
    public ResponseEntity<ArticleDto.SingleArticleResponse> updateArticle(
            @PathVariable String slug,
            @Valid @RequestBody ArticleDto.Update update,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.ok(articleService.updateArticle(slug, update, authUserDetails));
    }

    @DeleteMapping("/articles/{slug}")
    public ResponseEntity<Void> deleteArticle(
            @PathVariable String slug,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        articleService.deleteArticle(slug, authUserDetails);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/articles/{slug}/favorite")
    public ResponseEntity<ArticleDto.SingleArticleResponse> favoriteArticle(
            @PathVariable String slug,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.ok(articleService.favoriteArticle(slug, authUserDetails));
    }

    @DeleteMapping("/articles/{slug}/favorite")
    public ResponseEntity<ArticleDto.SingleArticleResponse> unfavoriteArticle(
            @PathVariable String slug,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.ok(articleService.unfavoriteArticle(slug, authUserDetails));
    }

    @GetMapping("/articles/{slug}/comments")
    public ResponseEntity<CommentDto.MultipleCommentsResponse> getComments(
            @PathVariable String slug,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.ok(articleService.getComments(slug, authUserDetails));
    }

    @PostMapping("/articles/{slug}/comments")
    public ResponseEntity<CommentDto.SingleCommentResponse> addComment(
            @PathVariable String slug,
            @Valid @RequestBody CommentDto.Create create,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        return ResponseEntity.status(HttpStatus.CREATED).body(articleService.addComment(slug, create, authUserDetails));
    }

    @DeleteMapping("/articles/{slug}/comments/{id}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable String slug,
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUserDetails authUserDetails) {
        articleService.deleteComment(slug, id, authUserDetails);
        return ResponseEntity.noContent().build();
    }
}
