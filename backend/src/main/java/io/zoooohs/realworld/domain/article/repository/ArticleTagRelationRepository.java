package io.zoooohs.realworld.domain.article.repository;

import io.zoooohs.realworld.domain.article.entity.ArticleTagRelationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleTagRelationRepository extends JpaRepository<ArticleTagRelationEntity, Long> {
    @Query("SELECT DISTINCT t.tag FROM ArticleTagRelationEntity t ORDER BY t.tag")
    List<String> findAllTags();
}
