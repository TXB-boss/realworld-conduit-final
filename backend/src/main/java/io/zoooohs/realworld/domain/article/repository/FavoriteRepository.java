package io.zoooohs.realworld.domain.article.repository;

import io.zoooohs.realworld.domain.article.entity.ArticleEntity;
import io.zoooohs.realworld.domain.article.entity.FavoriteEntity;
import io.zoooohs.realworld.domain.user.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<FavoriteEntity, Long> {
    boolean existsByUserAndArticle(UserEntity user, ArticleEntity article);
    Optional<FavoriteEntity> findByUserAndArticle(UserEntity user, ArticleEntity article);
    long countByArticle(ArticleEntity article);
}
