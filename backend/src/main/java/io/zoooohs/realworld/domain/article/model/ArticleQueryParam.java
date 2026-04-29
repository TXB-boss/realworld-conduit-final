package io.zoooohs.realworld.domain.article.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleQueryParam {
    private String tag;
    private String author;
    private String favorited;
    private Integer offset;
    private Integer limit;
}
