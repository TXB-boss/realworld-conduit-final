package io.zoooohs.realworld.domain.article.entity;

import io.zoooohs.realworld.domain.common.entity.BaseEntity;
import io.zoooohs.realworld.domain.user.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "articles")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@NamedEntityGraph(name = "Article.withAuthorAndTags", attributeNodes = {
        @NamedAttributeNode("author"),
        @NamedAttributeNode("tagList")
})
public class ArticleEntity extends BaseEntity {
    @Column(nullable = false)
    private String slug;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String body;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private UserEntity author;

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<ArticleTagRelationEntity> tagList = new HashSet<>();

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<FavoriteEntity> favorites = new HashSet<>();

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<CommentEntity> comments = new HashSet<>();

    public void update(String title, String description, String body, String slug) {
        if (title != null) this.title = title;
        if (description != null) this.description = description;
        if (body != null) this.body = body;
        if (slug != null) this.slug = slug;
    }

    public void addTag(ArticleTagRelationEntity tag) {
        this.tagList.add(tag);
        tag.setArticle(this);
    }

    public void clearTags() {
        this.tagList.clear();
    }
}
