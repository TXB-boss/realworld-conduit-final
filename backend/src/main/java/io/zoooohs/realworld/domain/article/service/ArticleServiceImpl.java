package io.zoooohs.realworld.domain.article.service;

import io.zoooohs.realworld.domain.article.dto.ArticleDto;
import io.zoooohs.realworld.domain.article.dto.CommentDto;
import io.zoooohs.realworld.domain.article.entity.ArticleEntity;
import io.zoooohs.realworld.domain.article.entity.ArticleTagRelationEntity;
import io.zoooohs.realworld.domain.article.entity.CommentEntity;
import io.zoooohs.realworld.domain.article.entity.FavoriteEntity;
import io.zoooohs.realworld.domain.article.model.ArticleQueryParam;
import io.zoooohs.realworld.domain.article.model.FeedParams;
import io.zoooohs.realworld.domain.article.repository.ArticleRepository;
import io.zoooohs.realworld.domain.article.repository.CommentRepository;
import io.zoooohs.realworld.domain.article.repository.FavoriteRepository;
import io.zoooohs.realworld.domain.profile.repository.FollowRepository;
import io.zoooohs.realworld.domain.user.entity.UserEntity;
import io.zoooohs.realworld.domain.user.repository.UserRepository;
import io.zoooohs.realworld.exception.AppException;
import io.zoooohs.realworld.exception.ErrorMessages;
import io.zoooohs.realworld.security.AuthUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final CommentRepository commentRepository;
    private final FollowRepository followRepository;

    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]");

    @Override
    @Transactional
    public ArticleDto.SingleArticleResponse createArticle(ArticleDto.Create create, AuthUserDetails authUserDetails) {
        UserEntity author = userRepository.findById(authUserDetails.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        
        ArticleDto.Create.Article articleData = create.getArticle();
        String slug = generateSlug(articleData.getTitle());
        
        ArticleEntity article = ArticleEntity.builder()
                .slug(slug)
                .title(articleData.getTitle())
                .description(articleData.getDescription())
                .body(articleData.getBody())
                .author(author)
                .build();
        
        if (articleData.getTagList() != null) {
            for (String tag : articleData.getTagList()) {
                ArticleTagRelationEntity tagEntity = ArticleTagRelationEntity.builder()
                        .tag(tag)
                        .build();
                article.addTag(tagEntity);
            }
        }
        
        article = articleRepository.save(article);
        return toSingleArticleResponse(article, null);
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleDto.SingleArticleResponse getArticle(String slug, AuthUserDetails authUserDetails) {
        ArticleEntity article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.ARTICLE_NOT_FOUND, "not found"));
        
        UserEntity currentUser = authUserDetails != null ? 
                userRepository.findById(authUserDetails.getId()).orElse(null) : null;
        
        return toSingleArticleResponse(article, currentUser);
    }

    @Override
    @Transactional
    public ArticleDto.SingleArticleResponse updateArticle(String slug, ArticleDto.Update update, AuthUserDetails authUserDetails) {
        ArticleEntity article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.ARTICLE_NOT_FOUND, "not found"));
        
        if (!article.getAuthor().getId().equals(authUserDetails.getId())) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorMessages.FORBIDDEN, "forbidden");
        }
        
        ArticleDto.Update.Article articleData = update.getArticle();
        String newSlug = null;
        if (articleData.getTitle() != null && !articleData.getTitle().equals(article.getTitle())) {
            newSlug = generateSlug(articleData.getTitle());
        }
        
        article.update(articleData.getTitle(), articleData.getDescription(), articleData.getBody(), newSlug);
        
        if (articleData.getTagList() != null) {
            article.clearTags();
            for (String tag : articleData.getTagList()) {
                ArticleTagRelationEntity tagEntity = ArticleTagRelationEntity.builder()
                        .tag(tag)
                        .build();
                article.addTag(tagEntity);
            }
        }
        
        UserEntity currentUser = userRepository.findById(authUserDetails.getId()).orElse(null);
        return toSingleArticleResponse(article, currentUser);
    }

    @Override
    @Transactional
    public void deleteArticle(String slug, AuthUserDetails authUserDetails) {
        ArticleEntity article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.ARTICLE_NOT_FOUND, "not found"));
        
        if (!article.getAuthor().getId().equals(authUserDetails.getId())) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorMessages.FORBIDDEN, "forbidden");
        }
        
        articleRepository.delete(article);
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleDto.MultipleArticlesResponse listArticles(ArticleQueryParam queryParam, AuthUserDetails authUserDetails) {
        Pageable pageable = PageRequest.of(
                queryParam.getOffset() != null ? queryParam.getOffset() / (queryParam.getLimit() != null ? queryParam.getLimit() : 20) : 0,
                queryParam.getLimit() != null ? queryParam.getLimit() : 20
        );

        Page<ArticleEntity> articlePage;

        if (queryParam.getTags() != null && !queryParam.getTags().isEmpty()) {
            articlePage = articleRepository.findByTags(queryParam.getTags(), (long) queryParam.getTags().size(), pageable);
        } else if (queryParam.getAuthor() != null) {
            articlePage = articleRepository.findByAuthorUsername(queryParam.getAuthor(), pageable);
        } else if (queryParam.getFavorited() != null) {
            articlePage = articleRepository.findByFavoritedUsername(queryParam.getFavorited(), pageable);
        } else {
            articlePage = articleRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
        
        UserEntity currentUser = authUserDetails != null ? 
                userRepository.findById(authUserDetails.getId()).orElse(null) : null;
        
        List<ArticleDto.ArticleResponse> articles = articlePage.getContent().stream()
                .map(article -> toArticleResponse(article, currentUser))
                .collect(Collectors.toList());
        
        return ArticleDto.MultipleArticlesResponse.builder()
                .articles(articles)
                .articlesCount((int) articlePage.getTotalElements())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleDto.MultipleArticlesResponse feedArticles(FeedParams feedParams, AuthUserDetails authUserDetails) {
        Pageable pageable = PageRequest.of(
                feedParams.getOffset() != null ? feedParams.getOffset() / (feedParams.getLimit() != null ? feedParams.getLimit() : 20) : 0,
                feedParams.getLimit() != null ? feedParams.getLimit() : 20
        );
        
        Page<ArticleEntity> articlePage = articleRepository.findFeed(authUserDetails.getId(), pageable);
        
        UserEntity currentUser = userRepository.findById(authUserDetails.getId()).orElse(null);
        
        List<ArticleDto.ArticleResponse> articles = articlePage.getContent().stream()
                .map(article -> toArticleResponse(article, currentUser))
                .collect(Collectors.toList());
        
        return ArticleDto.MultipleArticlesResponse.builder()
                .articles(articles)
                .articlesCount((int) articlePage.getTotalElements())
                .build();
    }

    @Override
    @Transactional
    public ArticleDto.SingleArticleResponse favoriteArticle(String slug, AuthUserDetails authUserDetails) {
        ArticleEntity article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.ARTICLE_NOT_FOUND, "not found"));
        UserEntity user = userRepository.findById(authUserDetails.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        
        if (!favoriteRepository.existsByUserAndArticle(user, article)) {
            FavoriteEntity favorite = FavoriteEntity.builder()
                    .user(user)
                    .article(article)
                    .build();
            favoriteRepository.save(favorite);
        }
        
        return toSingleArticleResponse(article, user);
    }

    @Override
    @Transactional
    public ArticleDto.SingleArticleResponse unfavoriteArticle(String slug, AuthUserDetails authUserDetails) {
        ArticleEntity article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.ARTICLE_NOT_FOUND, "not found"));
        UserEntity user = userRepository.findById(authUserDetails.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        
        favoriteRepository.findByUserAndArticle(user, article).ifPresent(favoriteRepository::delete);
        
        return toSingleArticleResponse(article, user);
    }

    @Override
    @Transactional
    public CommentDto.SingleCommentResponse addComment(String slug, CommentDto.Create create, AuthUserDetails authUserDetails) {
        ArticleEntity article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.ARTICLE_NOT_FOUND, "not found"));
        UserEntity author = userRepository.findById(authUserDetails.getId())
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.USER_NOT_FOUND, "not found"));
        
        CommentEntity comment = CommentEntity.builder()
                .body(create.getComment().getBody())
                .author(author)
                .article(article)
                .build();
        
        comment = commentRepository.save(comment);
        return toSingleCommentResponse(comment, author);
    }

    @Override
    @Transactional(readOnly = true)
    public CommentDto.MultipleCommentsResponse getComments(String slug, AuthUserDetails authUserDetails) {
        ArticleEntity article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.ARTICLE_NOT_FOUND, "not found"));
        
        UserEntity currentUser = authUserDetails != null ? 
                userRepository.findById(authUserDetails.getId()).orElse(null) : null;
        
        List<CommentDto.CommentResponse> comments = commentRepository.findByArticleOrderByCreatedAtDesc(article).stream()
                .map(comment -> toCommentResponse(comment, currentUser))
                .collect(Collectors.toList());
        
        return CommentDto.MultipleCommentsResponse.builder()
                .comments(comments)
                .build();
    }

    @Override
    @Transactional
    public void deleteComment(String slug, Long id, AuthUserDetails authUserDetails) {
        CommentEntity comment = commentRepository.findById(id)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorMessages.COMMENT_NOT_FOUND, "not found"));
        
        if (!comment.getAuthor().getId().equals(authUserDetails.getId())) {
            throw new AppException(HttpStatus.FORBIDDEN, ErrorMessages.FORBIDDEN, "forbidden");
        }
        
        commentRepository.delete(comment);
    }

    private String generateSlug(String title) {
        String nowhitespace = WHITESPACE.matcher(title).replaceAll("-");
        String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
        String slug = NON_LATIN.matcher(normalized).replaceAll("");
        slug = slug.toLowerCase(Locale.ENGLISH);
        
        String finalSlug = slug;
        int count = 1;
        while (articleRepository.existsBySlug(finalSlug)) {
            finalSlug = slug + "-" + count;
            count++;
        }
        
        return finalSlug;
    }

    private ArticleDto.SingleArticleResponse toSingleArticleResponse(ArticleEntity article, UserEntity currentUser) {
        return ArticleDto.SingleArticleResponse.builder()
                .article(toArticleResponse(article, currentUser))
                .build();
    }

    private ArticleDto.ArticleResponse toArticleResponse(ArticleEntity article, UserEntity currentUser) {
        Set<String> tagList = article.getTagList().stream()
                .map(ArticleTagRelationEntity::getTag)
                .collect(Collectors.toSet());
        
        boolean favorited = false;
        if (currentUser != null) {
            favorited = favoriteRepository.existsByUserAndArticle(currentUser, article);
        }
        
        boolean following = false;
        if (currentUser != null) {
            following = followRepository.existsByFollowerAndFollowee(currentUser, article.getAuthor());
        }
        
        return ArticleDto.ArticleResponse.builder()
                .slug(article.getSlug())
                .title(article.getTitle())
                .description(article.getDescription())
                .body(article.getBody())
                .tagList(List.copyOf(tagList))
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .favorited(favorited)
                .favoritesCount((int) favoriteRepository.countByArticle(article))
                .author(ArticleDto.Author.builder()
                        .username(article.getAuthor().getUsername())
                        .bio(article.getAuthor().getBio())
                        .image(article.getAuthor().getImage() != null ? article.getAuthor().getImage() : "/default-avatar.svg")
                        .following(following)
                        .build())
                .build();
    }

    private CommentDto.SingleCommentResponse toSingleCommentResponse(CommentEntity comment, UserEntity currentUser) {
        return CommentDto.SingleCommentResponse.builder()
                .comment(toCommentResponse(comment, currentUser))
                .build();
    }

    private CommentDto.CommentResponse toCommentResponse(CommentEntity comment, UserEntity currentUser) {
        boolean following = false;
        if (currentUser != null) {
            following = followRepository.existsByFollowerAndFollowee(currentUser, comment.getAuthor());
        }
        
        return CommentDto.CommentResponse.builder()
                .id(comment.getId())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .body(comment.getBody())
                .author(ArticleDto.Author.builder()
                        .username(comment.getAuthor().getUsername())
                        .bio(comment.getAuthor().getBio())
                        .image(comment.getAuthor().getImage() != null ? comment.getAuthor().getImage() : "/default-avatar.svg")
                        .following(following)
                        .build())
                .build();
    }
}
