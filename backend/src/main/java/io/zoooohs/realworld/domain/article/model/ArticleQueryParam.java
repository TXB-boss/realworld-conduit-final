package io.zoooohs.realworld.domain.article.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleQueryParam {
    private List<String> tags;
    private String author;
    private String favorited;
    private Integer offset;
    private Integer limit;
}
