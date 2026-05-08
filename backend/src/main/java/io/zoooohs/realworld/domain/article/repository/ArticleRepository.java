package io.zoooohs.realworld.domain.article.repository;

import io.zoooohs.realworld.domain.article.entity.ArticleEntity;
import io.zoooohs.realworld.domain.user.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<ArticleEntity, Long> {
    @EntityGraph(value = "Article.withAuthorAndTags", type = EntityGraph.EntityGraphType.LOAD)
    Optional<ArticleEntity> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @EntityGraph(value = "Article.withAuthorAndTags", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT a FROM ArticleEntity a ORDER BY a.createdAt DESC")
    Page<ArticleEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(value = "Article.withAuthorAndTags", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT a FROM ArticleEntity a JOIN a.tagList t WHERE t.tag = :tag ORDER BY a.createdAt DESC")
    Page<ArticleEntity> findByTag(@Param("tag") String tag, Pageable pageable);

    @EntityGraph(value = "Article.withAuthorAndTags", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT a FROM ArticleEntity a WHERE " +
           "(SELECT COUNT(DISTINCT t.tag) FROM a.tagList t WHERE t.tag IN :tags) = :tagCount " +
           "ORDER BY a.createdAt DESC")
    Page<ArticleEntity> findByTags(@Param("tags") List<String> tags, @Param("tagCount") Long tagCount, Pageable pageable);

    @EntityGraph(value = "Article.withAuthorAndTags", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT a FROM ArticleEntity a WHERE a.author.username = :author ORDER BY a.createdAt DESC")
    Page<ArticleEntity> findByAuthorUsername(@Param("author") String author, Pageable pageable);

    @EntityGraph(value = "Article.withAuthorAndTags", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT a FROM ArticleEntity a JOIN a.favorites f WHERE f.user.username = :favorited ORDER BY a.createdAt DESC")
    Page<ArticleEntity> findByFavoritedUsername(@Param("favorited") String favorited, Pageable pageable);

    @EntityGraph(value = "Article.withAuthorAndTags", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT a FROM ArticleEntity a, FollowEntity f WHERE f.followee.id = a.author.id AND f.follower.id = :userId ORDER BY a.createdAt DESC")
    Page<ArticleEntity> findFeed(@Param("userId") Long userId, Pageable pageable);

    int countByAuthorId(Long authorId);
    List<ArticleEntity> findByAuthorId(Long authorId);
    
    @Modifying
    @Query("DELETE FROM ArticleEntity a WHERE a.author.id = :authorId")
    void deleteByAuthorId(@Param("authorId") Long authorId);
    
    <S extends ArticleEntity> List<S> saveAll(Iterable<S> entities);
}
