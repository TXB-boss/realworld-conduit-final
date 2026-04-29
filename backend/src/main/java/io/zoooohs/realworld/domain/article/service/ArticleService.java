package io.zoooohs.realworld.domain.article.service;

import io.zoooohs.realworld.domain.article.dto.ArticleDto;
import io.zoooohs.realworld.domain.article.dto.CommentDto;
import io.zoooohs.realworld.domain.article.model.ArticleQueryParam;
import io.zoooohs.realworld.domain.article.model.FeedParams;
import io.zoooohs.realworld.security.AuthUserDetails;

public interface ArticleService {
    ArticleDto.SingleArticleResponse createArticle(ArticleDto.Create create, AuthUserDetails authUserDetails);
    ArticleDto.SingleArticleResponse getArticle(String slug, AuthUserDetails authUserDetails);
    ArticleDto.SingleArticleResponse updateArticle(String slug, ArticleDto.Update update, AuthUserDetails authUserDetails);
    void deleteArticle(String slug, AuthUserDetails authUserDetails);
    ArticleDto.MultipleArticlesResponse listArticles(ArticleQueryParam queryParam, AuthUserDetails authUserDetails);
    ArticleDto.MultipleArticlesResponse feedArticles(FeedParams feedParams, AuthUserDetails authUserDetails);
    ArticleDto.SingleArticleResponse favoriteArticle(String slug, AuthUserDetails authUserDetails);
    ArticleDto.SingleArticleResponse unfavoriteArticle(String slug, AuthUserDetails authUserDetails);
    CommentDto.SingleCommentResponse addComment(String slug, CommentDto.Create create, AuthUserDetails authUserDetails);
    CommentDto.MultipleCommentsResponse getComments(String slug, AuthUserDetails authUserDetails);
    void deleteComment(String slug, Long id, AuthUserDetails authUserDetails);
}
